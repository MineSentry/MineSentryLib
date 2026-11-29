package com.minesentry.lib.model

import kotlinx.serialization.Serializable

/** 公開 BAN チェック（GBAN のみ） */
@Serializable
data class CheckResponse(
    val banned: Boolean,
    val player: CheckPlayer? = null,
    val activeGbans: List<PunishmentSummary> = emptyList(),
)

/**
 * コミュニティ BAN/WARN チェック（GBAN + WARN）
 *
 * 各処罰は API キーのコミュニティのタグ設定で activeGbans / activeWarns に振り分けられ、
 * 無視する設定のものは含まれない。元の種別は [PunishmentSummary.type] で分かる。
 */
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

/**
 * @param type 発行時の種別（古いサーバーでは null）。コミュニティ check では振り分け先のリストと異なることがある
 * @param tags 処罰に付いたタグ
 */
@Serializable
data class PunishmentSummary(
    val id: Long,
    val reason: String,
    val communityId: Int,
    val communityName: String,
    val issuedAt: String,
    val type: PunishmentType? = null,
    val tags: List<PunishmentTag> = emptyList(),
)
