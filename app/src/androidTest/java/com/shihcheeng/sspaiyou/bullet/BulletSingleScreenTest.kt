package com.shihcheeng.sspaiyou.bullet

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.test.platform.app.InstrumentationRegistry
import com.shihcheeng.sspaiyou.R
import com.shihcheeng.sspaiyou.api.data.bullet.BulletData
import com.shihcheeng.sspaiyou.api.data.bullet.BulletUser
import com.shihcheeng.sspaiyou.api.data.bullet.comment.BulletComment
import com.shihcheeng.sspaiyou.api.data.bullet.comment.BulletCommentDataModel
import com.shihcheeng.sspaiyou.api.data.bullet.single.BulletSingleDataModel
import com.shihcheeng.sspaiyou.api.data.bullet.single.BulletThumbUpBody
import com.shihcheeng.sspaiyou.api.data.bullet.single.BulletThumbUpResponse
import com.shihcheeng.sspaiyou.api.service.BulletService
import com.shihcheeng.sspaiyou.repository.BulletRepository
import com.shihcheeng.sspaiyou.ui.screen.bullet.single.BulletSingleScreen
import com.shihcheeng.sspaiyou.ui.screen.bullet.single.BulletSingleViewModel
import com.shihcheeng.sspaiyou.ui.screen.detail.DetailMarkDownParser
import com.shihcheeng.sspaiyou.ui.theme.AppTheme
import com.shihcheeng.sspaiyou.utils.LocalComposeSetting
import dev.expressive.settings.DataStoreSettingsRepository
import dev.expressive.settings.expressiveSettingsDataStore
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BulletSingleScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val service = FakeBulletService()
    private lateinit var viewModel: BulletSingleViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun likeAndOpenDifferentThreadsWithoutReusingReplies() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val settings = DataStoreSettingsRepository(context.expressiveSettingsDataStore)
        var selectedSlug: String? = null
        compose.runOnUiThread {
            viewModel = BulletSingleViewModel(
                savedStateHandle = SavedStateHandle(mapOf("createdAt" to "1793254303")),
                repository = BulletRepository(service = service),
                parser = DetailMarkDownParser(),
                readToken = { "test" },
            )
        }
        compose.setContent {
            CompositionLocalProvider(LocalComposeSetting provides settings) {
                AppTheme(dynamicColor = false) {
                    BulletSingleScreen(
                        viewModel = viewModel,
                        onUserClick = { selectedSlug = it },
                        onNavUp = {},
                    )
                }
            }
        }
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("先下载离线地图。").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(context.getString(R.string.bullet_comment_likes, 4))
            .assertIsOff()
            .performClick()
        compose.onNodeWithText(context.getString(R.string.bullet_comment_likes, 5)).assertIsOn()
        compose.runOnIdle {
            assertEquals("first", service.likes.single().idHash)
            assertEquals(2, service.likes.single().status)
            assertEquals(emptyList<String>(), service.threads)
            service.failRefresh = true
        }

        compose.onNodeWithText(context.getString(R.string.bullet_refresh_comments)).performClick()
        compose.onNodeWithText(context.getString(R.string.bullet_comment_likes, 5)).assertIsOn()
        compose.runOnIdle { service.failRefresh = false }
        compose.onNodeWithText(context.getString(R.string.retry)).performClick()
        compose.onNodeWithText(context.getString(R.string.bullet_comment_likes, 6)).assertIsOn()

        compose.onNodeWithText(context.getString(R.string.bullet_comment_replies, 2)).performClick()
        compose.onNodeWithText(context.getString(R.string.bullet_replies_title)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.bullet_reply_to, "松风")).assertIsDisplayed()
        compose.onNodeWithText("谢谢提醒。").assertIsDisplayed()
        compose.onNodeWithContentDescription(context.getString(R.string.bullet_replies_close))
            .performClick()
        compose.onNodeWithText(context.getString(R.string.bullet_replies_title)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.bullet_comment_replies, 1))
            .performScrollTo()
            .performClick()
        compose.onNodeWithText("谢谢提醒。").assertDoesNotExist()
        compose.onNodeWithText("新回复").performClick()
        compose.runOnIdle {
            assertEquals(listOf("first", "second"), service.threads)
            assertEquals("new-author", selectedSlug)
        }
    }

    private class FakeBulletService : BulletService {
        val likes = mutableListOf<BulletThumbUpBody>()
        val threads = mutableListOf<String>()
        var failRefresh = false

        override suspend fun getBulletInfo(
            createdAt: Long,
            view: String,
            supportWebp: Boolean,
        ) = BulletSingleDataModel(
            data = BulletData(
                title = "徒步出行，你会提前准备什么？",
                createdAt = createdAt,
                threadsCount = 2,
            ),
            error = 0,
        )

        override suspend fun getBulletComments(
            limit: Int,
            offset: Int,
            bulletCreatedAt: Long,
            flagModel: Int,
            sortWay: String,
            createdAt: Long,
        ) = if (failRefresh) {
            BulletCommentDataModel(error = 503)
        } else BulletCommentDataModel(
            data = listOf(
                BulletComment(
                    idHash = "first",
                    body = "先下载离线地图。",
                    author = BulletUser(nickname = "山间来信"),
                    commentsCount = 2,
                    likesCount = if (likes.isEmpty()) 4 else 6,
                    likeStatus = likes.lastOrNull()?.status ?: 0,
                    createdAt = 1793254303L,
                ),
                BulletComment(
                    idHash = "second",
                    body = "看天气预报。",
                    author = BulletUser(nickname = "行舟"),
                    commentsCount = 1,
                ),
            ),
            error = 0,
            total = 2,
        )

        override suspend fun likeBulletPostComment(updateBody: BulletThumbUpBody): BulletThumbUpResponse {
            likes += updateBody
            return BulletThumbUpResponse(error = 0)
        }

        override suspend fun getBulletCommentsInComment(
            limit: Int,
            offset: Int,
            threadIdHash: String,
            createdAt: Long,
            sortWay: String,
        ): BulletCommentDataModel {
            threads += threadIdHash
            val author = BulletUser(nickname = "松风")
            val reply = if (threadIdHash == "first") {
                BulletComment(
                    idHash = "a",
                    author = author,
                    body = "也可以提前把轨迹导入手表。",
                    createdAt = 1793254703L,
                    likesCount = 1,
                    reply = listOf(
                        BulletComment(
                            idHash = "b",
                            author = BulletUser(nickname = "山间来信"),
                            replyToUser = author,
                            body = "谢谢提醒。",
                            createdAt = 1793254903L,
                        ),
                    ),
                )
            } else {
                BulletComment(
                    idHash = "c",
                    author = BulletUser(slug = "new-author", nickname = "新回复"),
                )
            }
            return BulletCommentDataModel(
                data = listOf(reply),
                error = 0,
                total = 1,
            )
        }
    }
}
