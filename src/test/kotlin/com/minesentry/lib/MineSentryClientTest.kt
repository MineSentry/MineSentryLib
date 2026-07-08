package com.minesentry.lib

import com.minesentry.lib.model.CheckResponse
import com.minesentry.lib.model.ErrorResponse
import com.minesentry.lib.model.Platform
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class MineSentryClientTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `CheckResponse をデシリアライズできる`() {
        val body = """{"banned":false,"activeGbans":[],"activeWarns":[]}"""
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
              "activeGbans": [{"id":1,"reason":"チート","serverId":1,"serverName":"Test","issuedAt":"2026-01-01T00:00:00Z"}],
              "activeWarns": []
            }
        """.trimIndent()
        val result = json.decodeFromString(CheckResponse.serializer(), body)
        assertEquals(true, result.banned)
        assertEquals(Platform.JAVA, result.player?.platform)
        assertEquals(1, result.activeGbans.size)
    }

    @Test
    fun `ErrorResponse をデシリアライズできる`() {
        val body = """{"error":"not_found","message":"Punishment not found"}"""
        val result = json.decodeFromString(ErrorResponse.serializer(), body)
        assertEquals("not_found", result.error)
    }
}
