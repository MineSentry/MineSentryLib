package com.minesentry.lib.model

import kotlinx.serialization.Serializable

@Serializable
data class CheckResponse(
    val banned: Boolean,
    val player: CheckPlayer? = null,
    val activeGbans: List<ActivePunishmentSummary> = emptyList(),
    val activeWarns: List<ActivePunishmentSummary> = emptyList(),
)

@Serializable
data class CheckPlayer(
    val uuid: String,
    val platform: Platform,
    val mcid: String,
)

@Serializable
data class ActivePunishmentSummary(
    val id: Long,
    val reason: String,
    val serverId: Int,
    val serverName: String,
    val issuedAt: String,
)
