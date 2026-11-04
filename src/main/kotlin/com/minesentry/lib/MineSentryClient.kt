package com.minesentry.lib

import com.minesentry.lib.model.CheckResponse
import com.minesentry.lib.model.CommunityCheckResponse
import com.minesentry.lib.model.CommunityStatusResponse
import com.minesentry.lib.model.ErrorResponse
import com.minesentry.lib.model.Punishment
import com.minesentry.lib.model.PunishmentListResponse
import com.minesentry.lib.model.PunishmentType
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
 *
 * @param baseUrl API のベース URL（例: `https://api.minesentry.com`）
 * @param communityApiKey コミュニティ API キー（`mst_com_*`）。コミュニティ向けエンドポイントで使用する
 */
class MineSentryClient(
    private val baseUrl: String,
    private val communityApiKey: String? = null,
    private val httpClient: HttpClient = HttpClient.newHttpClient(),
) {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * BAN チェック（公開・GBAN のみ）。`uuid` または `name` のいずれか一方以上を指定する。
     */
    fun check(uuid: String? = null, name: String? = null): CheckResponse {
        require(!uuid.isNullOrBlank() || !name.isNullOrBlank()) {
            "uuid または name のいずれかを指定してください"
        }
        return get("/v1/check?${playerQuery(uuid, name)}", CheckResponse.serializer())
    }

    /**
     * BAN/WARN チェック（コミュニティ・GBAN + WARN）。`uuid` または `name` のいずれか一方以上を指定する。
     */
    fun communityCheck(uuid: String? = null, name: String? = null): CommunityCheckResponse {
        require(!uuid.isNullOrBlank() || !name.isNullOrBlank()) {
            "uuid または name のいずれかを指定してください"
        }
        return get(
            "/v1/community/check?${playerQuery(uuid, name)}",
            CommunityCheckResponse.serializer(),
            authenticated = true,
        )
    }

    /**
     * 公開ペナルティの詳細を取得する。存在しない場合は [MineSentryNotFoundException]。
     */
    fun getPunishment(id: Long): Punishment =
        get("/v1/punishments/$id", Punishment.serializer())

    /**
     * コミュニティ向けペナルティ一覧（GBAN + WARN）を取得する。
     */
    fun listCommunityPunishments(
        type: PunishmentType? = null,
        q: String? = null,
        limit: Int? = null,
        offset: Int? = null,
    ): PunishmentListResponse {
        val query = listQuery(type, q, limit, offset)
        val path = if (query.isEmpty()) "/v1/community/punishments" else "/v1/community/punishments?$query"
        return get(path, PunishmentListResponse.serializer(), authenticated = true)
    }

    /**
     * コミュニティ向けペナルティの詳細を取得する。存在しない場合は [MineSentryNotFoundException]。
     */
    fun getCommunityPunishment(id: Long): Punishment =
        get("/v1/community/punishments/$id", Punishment.serializer(), authenticated = true)

    /** コミュニティ API キーが config に設定されているか */
    fun isCommunityConfigured(): Boolean = !communityApiKey.isNullOrBlank()

    /**
     * コミュニティ API キーの有効性と紐づくコミュニティ情報を取得する。
     * キー未設定時は [IllegalStateException]。
     */
    fun getCommunityStatus(): CommunityStatusResponse =
        get("/v1/community/status", CommunityStatusResponse.serializer(), authenticated = true)

    private val probeUuid = "00000000-0000-0000-0000-000000000000"

    /** API 接続とコミュニティ機能の利用可否を確認する */
    fun probeStatus(): PluginStatus {
        val (apiReachable, apiError) = runCatching { check(uuid = probeUuid) }.fold(
            onSuccess = { true to null },
            onFailure = { false to (it.message ?: it.javaClass.simpleName) },
        )
        if (!isCommunityConfigured()) {
            return PluginStatus(
                apiReachable = apiReachable,
                apiError = apiError,
                communityConfigured = false,
                communityAvailable = false,
            )
        }
        val (community, communityError) = runCatching { getCommunityStatus() }.fold(
            onSuccess = { it to null },
            onFailure = { null to (it.message ?: it.javaClass.simpleName) },
        )
        return PluginStatus(
            apiReachable = apiReachable,
            apiError = apiError,
            communityConfigured = true,
            communityAvailable = community != null,
            community = community,
            communityError = communityError,
        )
    }

    private fun playerQuery(uuid: String?, name: String?): String =
        buildList {
            if (!uuid.isNullOrBlank()) add("uuid=${encode(uuid)}")
            if (!name.isNullOrBlank()) add("name=${encode(name)}")
        }.joinToString("&")

    private fun listQuery(
        type: PunishmentType?,
        q: String?,
        limit: Int?,
        offset: Int?,
    ): String =
        buildList {
            type?.let { add("type=${encode(it.name)}") }
            if (!q.isNullOrBlank()) add("q=${encode(q)}")
            limit?.let { add("limit=$it") }
            offset?.let { add("offset=$it") }
        }.joinToString("&")

    private fun <T> get(
        path: String,
        serializer: KSerializer<T>,
        authenticated: Boolean = false,
    ): T {
        val uri = URI.create(baseUrl.trimEnd('/') + path)
        val requestBuilder = HttpRequest.newBuilder()
            .uri(uri)
            .GET()
            .header("Accept", "application/json")
        if (authenticated) {
            val key = communityApiKey?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("communityApiKey が設定されていません")
            requestBuilder.header("Authorization", "Bearer $key")
        }
        val request = requestBuilder.build()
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
