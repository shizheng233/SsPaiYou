package com.shihcheeng.sspaiyou.utils

import com.shihcheeng.sspaiyou.api.data.actrcle.ArticleDataModel

object SSPaiSlugResolver {
    private const val SLUG_REQUIRED = 3001

    /** 按 ID 请求时，服务端可能只返回占位 ID 和实际可用的 slug。 */
    fun resolve(response: ArticleDataModel): String? {
        if (response.error != SLUG_REQUIRED) return null
        return response.data.slug?.trim()?.takeIf { it.isNotEmpty() }
    }
}
