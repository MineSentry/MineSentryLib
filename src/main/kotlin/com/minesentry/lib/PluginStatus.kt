package com.minesentry.lib

import com.minesentry.lib.model.CommunityStatusResponse

/** プラグイン向けの API / コミュニティ機能の稼働状況 */
data class PluginStatus(
    val apiReachable: Boolean,
    val apiError: String? = null,
    val communityConfigured: Boolean,
    val communityAvailable: Boolean,
    val community: CommunityStatusResponse? = null,
    val communityError: String? = null,
) {
    /** コミュニティ機能（WARN 通知・check コマンド等）が利用可能か */
    val communityFeaturesAvailable: Boolean get() = communityConfigured && communityAvailable

    fun formatMiniMessage(apiUrl: String): String {
        val gban = if (apiReachable) "<green>利用可能</green>" else "<red>利用不可</red>"
        val gbanDetail = apiError?.let { "<br><gray>  └ $it</gray>" }.orEmpty()
        val community = when {
            !communityConfigured ->
                "<yellow>未設定</yellow> <gray>(config.yml の api-key が必要)</gray>"
            communityAvailable -> {
                val c = community!!
                "<green>利用可能</green><br><gray>  └ ${c.communityName} (ID: ${c.communityId})</gray>"
            }
            else -> {
                val detail = communityError?.let { "<br><gray>  └ $it</gray>" }.orEmpty()
                "<red>利用不可</red>$detail"
            }
        }
        return "<gold><b>[MineSentry] ステータス</b></gold>" +
            "<br><gray>API:</gray> <white>$apiUrl</white>" +
            "<br><gray>グローバルBAN:</gray> $gban$gbanDetail" +
            "<br><gray>コミュニティ機能:</gray> $community"
    }
}
