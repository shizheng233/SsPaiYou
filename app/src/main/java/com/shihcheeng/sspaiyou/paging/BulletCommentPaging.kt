package com.shihcheeng.sspaiyou.paging

import com.shihcheeng.sspaiyou.api.data.bullet.comment.BulletComment
import com.shihcheeng.sspaiyou.api.service.BulletService
import com.shihcheeng.sspaiyou.paging.base.BaseMatrixPaging

class BulletCommentPaging(
    private val service: BulletService,
    private val bulletCreatedAt: Long,
    private val sortWay: String = "new",
) : BaseMatrixPaging<BulletComment>() {
    override suspend fun loadPage(
        limit: Int,
        offset: Int,
        createdAt: Long,
    ): PageData<BulletComment> {
        val response = service.getBulletComments(
            limit = limit,
            offset = offset,
            bulletCreatedAt = bulletCreatedAt,
            sortWay = sortWay,
            createdAt = createdAt,
        )
        check(response.error == 0) {
            response.msg.ifBlank { "讨论加载失败，错误码 ${response.error}" }
        }
        return PageData(
            data = response.data,
            total = response.total,
        )
    }
}

class BulletReplyPaging(
    private val service: BulletService,
    private val threadIdHash: String,
) : BaseMatrixPaging<BulletComment>() {
    override suspend fun loadPage(
        limit: Int,
        offset: Int,
        createdAt: Long,
    ): PageData<BulletComment> {
        val response = service.getBulletCommentsInComment(
            limit = limit,
            offset = offset,
            threadIdHash = threadIdHash,
            createdAt = createdAt,
        )
        check(response.error == 0) {
            response.msg.ifBlank { "回复加载失败，错误码 ${response.error}" }
        }
        // 偏移量只统计外层评论，内嵌的 reply 不占分页条数。
        return PageData(
            data = response.data,
            total = response.total,
        )
    }
}
