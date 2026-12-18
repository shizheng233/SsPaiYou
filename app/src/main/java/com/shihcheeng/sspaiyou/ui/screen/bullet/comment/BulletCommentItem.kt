package com.shihcheeng.sspaiyou.ui.screen.bullet.comment

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.shihcheeng.sspaiyou.R
import com.shihcheeng.sspaiyou.api.data.bullet.BulletUser
import com.shihcheeng.sspaiyou.api.data.bullet.comment.BulletComment
import com.shihcheeng.sspaiyou.ui.compoents.ReaderImage
import com.shihcheeng.sspaiyou.ui.theme.AppTheme
import com.shihcheeng.sspaiyou.utils.imageUrlForNullable
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** 单条讨论评论，仅在作者标识有效时通过 [onUserClick] 打开主页。 */
@Composable
fun BulletCommentItem(
    comment: BulletComment,
    modifier: Modifier = Modifier,
    likePending: Boolean = false,
    onLikeClick: (() -> Unit)? = null,
    onRepliesClick: (() -> Unit)? = null,
    onUserClick: (String) -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(space = 8.dp),
        ) {
            BulletCommentContent(
                comment = comment,
                onUserClick = onUserClick,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                verticalArrangement = Arrangement.spacedBy(space = 4.dp),
            ) {
                FilledTonalToggleButton(
                    checked = comment.liked,
                    onCheckedChange = { onLikeClick?.invoke() },
                    enabled = onLikeClick != null && comment.idHash.isNotBlank() &&
                        !comment.blocked && !likePending,
                    contentPadding = PaddingValues(
                        horizontal = 12.dp,
                        vertical = 2.dp,
                    ),
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (comment.liked) R.drawable.thumb_up_filled else R.drawable.thumb_up,
                        ),
                        contentDescription = stringResource(
                            id = if (comment.liked) R.string.bullet_unlike else R.string.bullet_like,
                        ),
                        modifier = Modifier.size(size = 18.dp),
                    )
                    Spacer(modifier = Modifier.width(width = 6.dp))
                    Text(text = stringResource(R.string.bullet_comment_likes, comment.likesCount))
                }
                FilledTonalButton(
                    onClick = { onRepliesClick?.invoke() },
                    enabled = onRepliesClick != null && comment.idHash.isNotBlank(),
                    contentPadding = PaddingValues(
                        horizontal = 12.dp,
                        vertical = 2.dp,
                    ),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.outline_message_24),
                        contentDescription = stringResource(id = R.string.bullet_view_replies),
                        modifier = Modifier.size(size = 18.dp),
                    )
                    Spacer(modifier = Modifier.width(width = 6.dp))
                    Text(text = stringResource(R.string.bullet_comment_replies, comment.commentsCount))
                }
            }
        }
    }
}

@Composable
internal fun BulletCommentContent(
    comment: BulletComment,
    onUserClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = if (compact) 6.dp else 12.dp),
    ) {
        CommentHeader(
            comment = comment,
            onUserClick = onUserClick,
            compact = compact,
        )
        if (comment.blocked) {
            Text(
                text = stringResource(id = R.string.bullet_comment_hidden),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            comment.replyToUser?.nickname?.takeIf { it.isNotBlank() }?.let { nickname ->
                Text(
                    text = stringResource(R.string.bullet_reply_to, nickname),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (comment.body.isNotBlank()) {
                SelectionContainer {
                    Text(
                        text = comment.body,
                        style = if (compact) MaterialTheme.typography.bodyMedium
                        else MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            comment.files.forEachIndexed { index, file ->
                if (file.filePath.isNotBlank()) {
                    ReaderImage(
                        url = file.filePath,
                        contentDescription = stringResource(
                            R.string.bullet_comment_attachment,
                            index + 1,
                        ),
                    )
                }
            }
        }
        if (compact && comment.likesCount > 0) {
            Text(
                text = stringResource(R.string.bullet_comment_likes, comment.likesCount),
                style = MaterialTheme.typography.labelMedium,
                color = if (comment.liked) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CommentHeader(
    comment: BulletComment,
    onUserClick: (String) -> Unit,
    compact: Boolean,
) {
    val author = comment.author
    val authorName = author.nickname.ifBlank {
        stringResource(id = R.string.bullet_comment_unknown_author)
    }
    val authorClick = if (author.slug.isNotBlank()) {
        Modifier.clickable(
            role = Role.Button,
            onClickLabel = stringResource(R.string.bullet_comment_view_author, authorName),
            onClick = { onUserClick(author.slug) },
        )
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape = MaterialTheme.shapes.medium)
            .then(authorClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
    ) {
        CommentAvatar(
            author = author,
            chosen = comment.chosen,
            compact = compact,
        )
        Column(
            modifier = Modifier.weight(weight = 1f),
            verticalArrangement = Arrangement.spacedBy(space = 2.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(space = 6.dp),
                verticalArrangement = Arrangement.spacedBy(space = 4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = authorName,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
                if (comment.top || comment.chosen) {
                    CommentBadges(
                        top = comment.top,
                        chosen = comment.chosen,
                    )
                }
            }
            Text(
                text = commentDate(createdAt = comment.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CommentBadges(
    top: Boolean,
    chosen: Boolean,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(space = 6.dp),
        verticalArrangement = Arrangement.spacedBy(space = 4.dp),
    ) {
        if (top) {
            Badge(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Text(
                    text = stringResource(id = R.string.bullet_comment_top),
                    modifier = Modifier.padding(all = 2.dp),
                )
            }
        }
        if (chosen) {
            Badge(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ) {
                Text(
                    text = stringResource(id = R.string.bullet_comment_chosen),
                    modifier = Modifier.padding(all = 2.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CommentAvatar(
    author: BulletUser,
    chosen: Boolean,
    compact: Boolean,
) {
    val shape = if (chosen) MaterialShapes.Cookie12Sided.toShape() else CircleShape
    var avatarLoaded by remember(author.avatar) { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(size = if (compact) 36.dp else 48.dp)
            .clip(shape = shape)
            .background(color = MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (!avatarLoaded) {
            Icon(
                painter = painterResource(id = R.drawable.baseline_person_24),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        if (author.avatar.isNotBlank()) {
            AsyncImage(
                model = imageUrlForNullable(path = author.avatar),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                onSuccess = { avatarLoaded = true },
                onError = { avatarLoaded = false },
            )
        }
    }
}

@Composable
private fun commentDate(createdAt: Long): String {
    val locale = LocalConfiguration.current.locales[0]
    val zone = ZoneId.systemDefault()
    val date = remember(createdAt, locale, zone) {
        if (createdAt > 0L) {
            runCatching {
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", locale)
                    .withZone(zone)
                    .format(Instant.ofEpochSecond(createdAt))
            }.getOrNull()
        } else null
    }
    return date ?: stringResource(id = R.string.bullet_comment_unknown_date)
}

@Preview(name = "浅色", widthDp = 360)
@Preview(name = "深色", widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "窄屏大字", widthDp = 320, fontScale = 1.5f)
@Composable
private fun BulletCommentItemPreview() {
    val comment = BulletComment(
        idHash = "sample-thread",
        author = BulletUser(
            slug = "sample-author",
            nickname = "山间来信",
        ),
        body = "出发前先下载离线地图，进山没信号也能找到路。沿途的观景台值得多留一点时间。",
        createdAt = 1_783_065_600L,
        top = true,
        chosen = true,
        likesCount = 24,
        commentsCount = 3,
    )
    AppTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .systemBarsPadding()
                    .padding(all = 16.dp),
                verticalArrangement = Arrangement.spacedBy(space = 16.dp),
            ) {
                BulletCommentItem(
                    comment = comment,
                    onLikeClick = {},
                    onRepliesClick = {},
                    onUserClick = {},
                )
                BulletCommentItem(
                    comment = BulletComment(blocked = true),
                    onUserClick = {},
                )
            }
        }
    }
}
