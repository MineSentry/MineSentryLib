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
 * @param serverId 処罰が発行されたサーバーの ID
 * @param serverName 処罰が発行されたサーバーの名前
 * @param reason 処罰の理由
 * @param details 処罰の詳細（任意）
 * @param issuedAt 処罰が発行された日時（ISO 8601 形式）
 * @param issuedByAdminId 処罰を発行した管理者の ID（任意）
 */
@Serializable
data class Punishment(
    val id: Long,
    val playerUuid: String,
    val mcid: String,
    val platform: Platform,
    val type: PunishmentType,
    val serverId: Int,
    val serverName: String,
    val reason: String,
    val details: String? = null,
    val issuedAt: String,
    val issuedByAdminId: Long? = null,
)
