package com.minesentry.lib

import com.minesentry.lib.model.CheckResponse
import com.minesentry.lib.model.ErrorResponse
import com.minesentry.lib.model.Punishment
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.channels.UnresolvedAddressException
import java.nio.charset.StandardCharsets

/**
 * MineSentry API クライアント
 */
class MineSentryClient(
    private val baseUrl: String,
    private val httpClient: HttpClient = HttpClient.newHttpClient(),
) {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * BAN チェック。`uuid` または `name` のいずれか一方以上を指定する。
     */
    fun check(uuid: String? = null, name: String? = null): CheckResponse {
        require(!uuid.isNullOrBlank() || !name.isNullOrBlank()) {
            "uuid または name のいずれかを指定してください"
        }
        val query = buildList {
            if (!uuid.isNullOrBlank()) add("uuid=${encode(uuid)}")
            if (!name.isNullOrBlank()) add("name=${encode(name)}")
        }.joinToString("&")
        return get("/v1/check?$query", CheckResponse.serializer())
    }

    /**
     * 処罰の詳細を取得する。存在しない場合は [MineSentryNotFoundException]。
     */
    fun getPunishment(id: Long): Punishment =
        get("/v1/punishments/$id", Punishment.serializer())

    private fun <T> get(path: String, serializer: KSerializer<T>): T {
        val uri = URI.create(baseUrl.trimEnd('/') + path)
        val request = HttpRequest.newBuilder()
            .uri(uri)
            .GET()
            .header("Accept", "application/json")
            .build()
        val response = try {
            httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            throw MineSentryException("API リクエストが中断されました", 0, cause = e)
        } catch (e: IOException) {
            throw MineSentryException(connectionErrorMessage(uri, e), 0, cause = e)
        }
        if (response.statusCode() == 404) {
            val error = runCatching { json.decodeFromString(ErrorResponse.serializer(), response.body()) }.getOrNull()
            throw MineSentryNotFoundException(error?.message ?: "Not found", error)
        }
        if (response.statusCode() !in 200..299) {
            val error = runCatching { json.decodeFromString(ErrorResponse.serializer(), response.body()) }.getOrNull()
            throw MineSentryException(
                error?.message ?: "HTTP ${response.statusCode()}",
                response.statusCode(),
                error,
            )
        }
        return json.decodeFromString(serializer, response.body())
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8)

    private fun connectionErrorMessage(uri: URI, error: IOException): String {
        val target = uri.host?.takeIf { it.isNotBlank() } ?: baseUrl
        val hint = when {
            error is UnresolvedAddressException || error.cause is UnresolvedAddressException ->
                "ホスト名を解決できません。config.yml の api-url を確認してください"
            error is java.net.ConnectException ->
                "API サーバーに接続できません。サーバーが起動しているか確認してください"
            else -> error.message ?: error.javaClass.simpleName
        }
        return "API 接続エラー ($target): $hint"
    }
}
