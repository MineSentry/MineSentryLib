package com.minesentry.lib.model

import kotlinx.serialization.Serializable

@Serializable
enum class PunishmentType {
    /** グローバルBAN */
    GBAN,

    /** 警告 */
    WARN,
}
