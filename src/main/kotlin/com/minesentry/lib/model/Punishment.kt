package com.minesentry.lib.model

import kotlinx.serialization.Serializable

/**
 * MineSentry の処罰情報
 *
 * @param id 処罰 ID
 * @param playerUuid プレイヤーの UUID
 * @param mcid プレイヤーの Minecraft ID
 * @param platform プレイヤーのプラットフォーム
 * @param type 処罰の種類
 * @param communityId 処罰が発行されたコミュニティの ID
 * @param communityName 処罰が発行されたコミュニティの名前
 * @param reason 処罰の理由
 * @param details 処罰の詳細（任意）
 * @param issuedAt 処罰が発行された日時（ISO 8601 形式）
 * @param issuedByAdminId 処罰を発行した管理者の ID（任意）
 * @param tags 処罰に付いたタグ
 */
@Serializable
data class Punishment(
    val id: Long,
    val playerUuid: String,
    val mcid: String,
    val platform: Platform,
    val type: PunishmentType,
    val communityId: Int,
    val communityName: String,
    val reason: String,
    val details: String? = null,
    val issuedAt: String,
    val issuedByAdminId: Long? = null,
    val tags: List<PunishmentTag> = emptyList(),
)

@Serializable
data class PunishmentListResponse(
    val items: List<Punishment>,
    val total: Long,
)
