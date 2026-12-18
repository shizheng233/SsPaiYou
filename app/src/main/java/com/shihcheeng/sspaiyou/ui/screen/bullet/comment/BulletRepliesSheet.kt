package com.shihcheeng.sspaiyou.ui.screen.bullet.comment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.shihcheeng.sspaiyou.R
import com.shihcheeng.sspaiyou.api.data.bullet.comment.BulletComment
import com.shihcheeng.sspaiyou.ui.compoents.ErrorItem
import com.shihcheeng.sspaiyou.ui.compoents.LoadingItem
import com.shihcheeng.sspaiyou.ui.compoents.tristate.pagingTriState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BulletRepliesSheet(
    thread: BulletComment,
    replies: LazyPagingItems<BulletComment>,
    onUserClick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.fillMaxHeight(fraction = 0.85f)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.bullet_replies_title),
                    modifier = Modifier.weight(weight = 1f),
                    style = MaterialTheme.typography.titleLarge,
                )
                IconButton(
                    onClick = replies::refresh,
                    enabled = replies.loadState.refresh !is LoadState.Loading,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.column_refresh_24),
                        contentDescription = stringResource(id = R.string.bullet_replies_refresh),
                    )
                }
                IconButton(
                    onClick = {
                        scope.launch {
                            sheetState.hide()
                            if (!sheetState.isVisible) onDismiss()
                        }
                    },
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.column_close_24),
                        contentDescription = stringResource(id = R.string.bullet_replies_close),
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(space = 12.dp),
            ) {
                item(key = "thread") {
                    BulletCommentContent(
                        comment = thread,
                        onUserClick = onUserClick,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
                item(key = "sort") {
                    Text(
                        text = stringResource(id = R.string.bullet_replies_hot),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                pagingTriState(
                    paging = replies.loadState.refresh,
                    onLoading = { LoadingItem() },
                    onError = { ReplyError(onRetry = replies::retry) },
                ) {
                    if (replies.itemCount == 0) {
                        item {
                            Text(
                                text = stringResource(id = R.string.bullet_replies_empty),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                items(
                    count = replies.itemCount,
                    key = replies.itemKey { "reply_${it.idHash}" },
                    contentType = { "reply" },
                ) { index ->
                    replies[index]?.let { comment ->
                        ReplyGroup(
                            comment = comment,
                            onUserClick = onUserClick,
                        )
                    }
                }
                pagingTriState(
                    paging = replies.loadState.append,
                    onLoading = { LoadingItem() },
                    onError = { ReplyError(onRetry = replies::retry) },
                ) {}
            }
        }
    }
}

@Composable
private fun ReplyError(onRetry: () -> Unit) {
    ErrorItem(
        error = stringResource(id = R.string.bullet_replies_error),
        onClick = onRetry,
    )
}

@Composable
private fun ReplyGroup(
    comment: BulletComment,
    onUserClick: (String) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(all = 12.dp),
            verticalArrangement = Arrangement.spacedBy(space = 12.dp),
        ) {
            BulletCommentContent(
                comment = comment,
                onUserClick = onUserClick,
                compact = true,
            )
            if (!comment.reply.isNullOrEmpty()) {
                Surface(
                    modifier = Modifier.padding(start = 16.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Column(
                        modifier = Modifier.padding(all = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(space = 8.dp),
                    ) {
                        comment.reply.forEachIndexed { index, child ->
                            key(child.idHash) {
                                if (index > 0) HorizontalDivider()
                                BulletCommentContent(
                                    comment = child,
                                    onUserClick = onUserClick,
                                    compact = true,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
