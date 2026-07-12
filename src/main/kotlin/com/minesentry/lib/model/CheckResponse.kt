package com.minesentry.lib.model

import kotlinx.serialization.Serializable

/** 公開 BAN チェック（GBAN のみ） */
@Serializable
data class CheckResponse(
    val banned: Boolean,
    val player: CheckPlayer? = null,
    val activeGbans: List<PunishmentSummary> = emptyList(),
)

/** コミュニティ BAN/WARN チェック（GBAN + WARN） */
@Serializable
data class CommunityCheckResponse(
    val banned: Boolean,
    val player: CheckPlayer? = null,
    val activeGbans: List<PunishmentSummary> = emptyList(),
    val activeWarns: List<PunishmentSummary> = emptyList(),
)

@Serializable
data class CheckPlayer(
    val uuid: String,
    val platform: Platform,
    val mcid: String,
)

@Serializable
data class PunishmentSummary(
    val id: Long,
    val reason: String,
    val communityId: Int,
    val communityName: String,
    val issuedAt: String,
)
