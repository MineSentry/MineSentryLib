package com.minesentry.lib.model

import kotlinx.serialization.Serializable

/**
 * 処罰に付いたタグ（違反の種類。例: GRIEFING / SPAM）
 *
 * @param id タグ ID
 * @param key 安定した識別子（大文字英数字と _）
 * @param name 表示名
 */
@Serializable
data class PunishmentTag(
    val id: Long,
    val key: String,
    val name: String,
)
