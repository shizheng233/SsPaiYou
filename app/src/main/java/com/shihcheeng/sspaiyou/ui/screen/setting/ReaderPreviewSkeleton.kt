package com.shihcheeng.sspaiyou.ui.screen.setting

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shihcheeng.sspaiyou.R
import com.shihcheeng.sspaiyou.ui.screen.detail.DetailReadingProgressIndicator

@Composable
internal fun ReaderPreviewSkeleton(
    showBanner: Boolean,
    readerNewFace: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shapes = MaterialTheme.shapes
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(id = R.string.reader_preview),
            style = MaterialTheme.typography.titleSmall,
        )
        Surface(
            modifier = Modifier
                .widthIn(max = 240.dp)
                .fillMaxWidth()
                .clearAndSetSemantics {},
            shape = shapes.extraLarge,
            color = colors.surface,
            border = BorderStroke(
                width = 1.dp,
                color = colors.outlineVariant,
            ),
        ) {
            Column(modifier = Modifier.height(304.dp)) {
                Box {
                    if (showBanner && readerNewFace) {
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp)
                                .background(
                                    color = colors.secondaryContainer,
                                    shape = RoundedCornerShape(
                                        bottomStart = 18.dp,
                                        bottomEnd = 18.dp,
                                    ),
                                ),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.baseline_arrow_back_24),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = colors.onSurfaceVariant,
                        )
                        if (!readerNewFace) {
                            ReaderPreviewLine(widthFraction = 0.58f)
                        }
                    }
                }
                if (!readerNewFace) {
                    ReaderPreviewProgressBar()
                    if (showBanner) {
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .background(color = colors.secondaryContainer),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 6.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReaderPreviewLine(widthFraction = 0.8f, height = 10.dp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Spacer(
                                modifier = Modifier
                                    .size(14.dp)
                                    .background(color = colors.surfaceVariant, shape = CircleShape),
                            )
                            ReaderPreviewLine(widthFraction = 0.32f)
                        }
                        ReaderPreviewLine(widthFraction = 1f)
                        ReaderPreviewLine(widthFraction = 0.82f)
                    }
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (readerNewFace) 0.dp else 14.dp)
                            .height(46.dp)
                            .background(
                                color = colors.surfaceContainerHighest,
                                shape = if (readerNewFace) RectangleShape else shapes.small,
                            ),
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReaderPreviewLine(widthFraction = 1f)
                        ReaderPreviewLine(widthFraction = 0.68f)
                    }
                }

                if (readerNewFace) {
                    ReaderPreviewProgressBar()
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = colors.surfaceContainer)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .background(color = colors.surfaceVariant, shape = CircleShape),
                    )
                    repeat(5) {
                        Spacer(
                            modifier = Modifier
                                .size(10.dp)
                                .background(color = colors.outlineVariant, shape = CircleShape),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderPreviewLine(
    widthFraction: Float,
    height: Dp = 5.dp,
) {
    Spacer(
        modifier = Modifier
            .fillMaxWidth(fraction = widthFraction)
            .height(height = height)
            .background(
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            ),
    )
}

@Composable
private fun ReaderPreviewProgressBar() {
    DetailReadingProgressIndicator(
        progress = { 0.38f },
        modifier = Modifier.height(3.dp),
    )
}
