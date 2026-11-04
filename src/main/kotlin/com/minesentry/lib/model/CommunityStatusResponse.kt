package com.minesentry.lib.model

import kotlinx.serialization.Serializable

/** コミュニティ API キーの認証結果 */
@Serializable
data class CommunityStatusResponse(
    val communityId: Int,
    val communityName: String,
)
