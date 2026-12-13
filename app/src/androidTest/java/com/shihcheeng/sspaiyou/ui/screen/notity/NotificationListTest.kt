package com.shihcheeng.sspaiyou.ui.screen.notity

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.shihcheeng.sspaiyou.api.data.notification.OnlineNotification
import com.shihcheeng.sspaiyou.repository.NotificationEntry
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test

class NotificationListTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsBothNotificationsForTheSameComment() {
        val first = OnlineNotification(
            title = "第一条互动",
            isRead = false,
            type = 13,
            createdAt = 1L,
            articleId = 119867,
            commentId = 435020,
        )
        val second = first.copy(
            title = "第二条互动",
            createdAt = 2L,
        )
        val entries = listOf(
            NotificationEntry(
                messageId = "first",
                notification = first,
            ),
            NotificationEntry(
                messageId = "second",
                notification = second,
            ),
        )
        val pages = flowOf(PagingData.from(data = entries))

        compose.setContent {
            NotificationList(
                items = pages.collectAsLazyPagingItems(),
                topPadding = 0.dp,
                bottomPadding = 0.dp,
            ) { notification ->
                Text(text = notification.title)
            }
        }

        compose.onNodeWithText(first.title).assertIsDisplayed()
        compose.onNodeWithText(second.title).assertIsDisplayed()
    }
}
