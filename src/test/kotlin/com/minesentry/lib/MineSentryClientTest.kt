package com.minesentry.lib

import com.minesentry.lib.model.CheckResponse
import com.minesentry.lib.model.CommunityCheckResponse
import com.minesentry.lib.model.CommunityStatusResponse
import com.minesentry.lib.model.ErrorResponse
import com.minesentry.lib.model.Platform
import com.minesentry.lib.model.PunishmentListResponse
import com.minesentry.lib.model.PunishmentType
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MineSentryClientTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `CheckResponse をデシリアライズできる`() {
        val body = """{"banned":false,"activeGbans":[]}"""
        val result = json.decodeFromString(CheckResponse.serializer(), body)
        assertFalse(result.banned)
        assertNull(result.player)
    }

    @Test
    fun `CheckResponse with player をデシリアライズできる`() {
        val body = """
            {
              "banned": true,
              "player": {"uuid":"550e8400-e29b-41d4-a716-446655440000","platform":"JAVA","mcid":"Steve"},
              "activeGbans": [{"id":1,"reason":"チート","communityId":1,"communityName":"Test","issuedAt":"2026-01-01T00:00:00Z"}]
            }
        """.trimIndent()
        val result = json.decodeFromString(CheckResponse.serializer(), body)
        assertEquals(true, result.banned)
        assertEquals(Platform.JAVA, result.player?.platform)
        assertEquals(1, result.activeGbans.size)
        assertEquals("Test", result.activeGbans[0].communityName)
    }

    @Test
    fun `CommunityCheckResponse をデシリアライズできる`() {
        val body = """
            {
              "banned": false,
              "activeGbans": [],
              "activeWarns": [{"id":2,"reason":"迷惑行為","communityId":1,"communityName":"Test","issuedAt":"2026-01-01T00:00:00Z"}]
            }
        """.trimIndent()
        val result = json.decodeFromString(CommunityCheckResponse.serializer(), body)
        assertFalse(result.banned)
        assertEquals(1, result.activeWarns.size)
        assertEquals("迷惑行為", result.activeWarns[0].reason)
    }

    @Test
    fun `タグ付きの CommunityCheckResponse をデシリアライズできる`() {
        val body = """
            {
              "banned": true,
              "activeGbans": [{
                "id": 3, "type": "WARN", "reason": "荒らし", "communityId": 1, "communityName": "Test",
                "issuedAt": "2026-01-01T00:00:00Z",
                "tags": [{"id": 1, "key": "GRIEFING", "name": "荒らし"}]
              }],
              "activeWarns": []
            }
        """.trimIndent()
        val result = json.decodeFromString(CommunityCheckResponse.serializer(), body)
        val gban = result.activeGbans.single()
        assertEquals(PunishmentType.WARN, gban.type)
        assertEquals("GRIEFING", gban.tags.single().key)
    }

    @Test
    fun `タグなしの旧レスポンスでも PunishmentSummary を読める`() {
        val body = """{"banned":false,"activeGbans":[{"id":1,"reason":"r","communityId":1,"communityName":"c","issuedAt":"t"}]}"""
        val summary = json.decodeFromString(CheckResponse.serializer(), body).activeGbans.single()
        assertNull(summary.type)
        assertTrue(summary.tags.isEmpty())
    }

    @Test
    fun `PunishmentListResponse をデシリアライズできる`() {
        val body = """
            {
              "items": [{
                "id": 1,
                "playerUuid": "550e8400-e29b-41d4-a716-446655440000",
                "mcid": "Steve",
                "platform": "JAVA",
                "type": "WARN",
                "communityId": 1,
                "communityName": "Test",
                "reason": "迷惑行為",
                "issuedAt": "2026-01-01T00:00:00Z"
              }],
              "total": 1
            }
        """.trimIndent()
        val result = json.decodeFromString(PunishmentListResponse.serializer(), body)
        assertEquals(1, result.total)
        assertEquals(PunishmentType.WARN, result.items[0].type)
    }

    @Test
    fun `ErrorResponse をデシリアライズできる`() {
        val body = """{"error":"not_found","message":"Punishment not found"}"""
        val result = json.decodeFromString(ErrorResponse.serializer(), body)
        assertEquals("not_found", result.error)
    }

    @Test
    fun `CommunityStatusResponse をデシリアライズできる`() {
        val body = """{"communityId":1,"communityName":"Test Community"}"""
        val result = json.decodeFromString(CommunityStatusResponse.serializer(), body)
        assertEquals(1, result.communityId)
        assertEquals("Test Community", result.communityName)
    }

    @Test
    fun `probeStatus は API キー未設定で communityConfigured が false`() {
        val client = MineSentryClient("http://localhost:8081")
        // ponytail: 接続は失敗するが community 未設定の判定だけ見る
        assertFalse(client.probeStatus().communityConfigured)
    }

    @Test
    fun `communityCheck は API キー未設定で例外`() {
        val client = MineSentryClient("http://localhost:8081")
        val error = runCatching { client.communityCheck(uuid = "550e8400-e29b-41d4-a716-446655440000") }
            .exceptionOrNull()
        assertTrue(error is IllegalStateException)
    }
}
