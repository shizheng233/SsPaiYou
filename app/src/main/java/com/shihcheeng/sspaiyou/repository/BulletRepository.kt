package com.shihcheeng.sspaiyou.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.shihcheeng.sspaiyou.api.data.bullet.BulletData
import com.shihcheeng.sspaiyou.api.data.bullet.comment.BulletComment
import com.shihcheeng.sspaiyou.api.data.bullet.single.BulletThumbUpBody
import com.shihcheeng.sspaiyou.api.service.BulletService
import com.shihcheeng.sspaiyou.paging.BulletCommentPaging
import com.shihcheeng.sspaiyou.paging.BulletReplyPaging
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BulletRepository @Inject constructor(
    private val service: BulletService
) {
    suspend fun getBullet(createdAt: Long): BulletData {
        val response = service.getBulletInfo(createdAt = createdAt)
        check(response.error == 0) { "Bullet API error: ${response.error}" }
        return checkNotNull(response.data) { "Bullet API returned no data" }
    }

    private val commentConfig = PagingConfig(
        pageSize = 10,
        initialLoadSize = 10,
        enablePlaceholders = false,
    )

    fun comments(
        createdAt: Long,
        sortWay: String = "new",
    ): Flow<PagingData<BulletComment>> = Pager(config = commentConfig) {
        BulletCommentPaging(
            service = service,
            bulletCreatedAt = createdAt,
            sortWay = sortWay,
        )
    }.flow

    fun replies(threadIdHash: String): Flow<PagingData<BulletComment>> {
        require(threadIdHash.isNotBlank())
        return Pager(config = commentConfig) {
            BulletReplyPaging(
                service = service,
                threadIdHash = threadIdHash,
            )
        }.flow
    }

    suspend fun setCommentLiked(
        idHash: String,
        liked: Boolean,
    ) {
        require(idHash.isNotBlank())
        val response = service.likeBulletPostComment(
            updateBody = BulletThumbUpBody(
                idHash = idHash,
                status = if (liked) BulletComment.LIKED else BulletComment.NOT_LIKED,
            ),
        )
        check(response.error == 0) {
            response.msg.ifBlank { "点赞操作失败，错误码 ${response.error}" }
        }
    }
}
