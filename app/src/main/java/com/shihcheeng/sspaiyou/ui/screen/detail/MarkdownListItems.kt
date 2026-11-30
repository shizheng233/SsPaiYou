package com.shihcheeng.sspaiyou.ui.screen.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.mikepenz.markdown.compose.LocalBulletListHandler
import com.mikepenz.markdown.compose.LocalMarkdownComponents
import com.mikepenz.markdown.compose.LocalMarkdownPadding
import com.mikepenz.markdown.compose.LocalMarkdownTypography
import com.mikepenz.markdown.compose.LocalOrderedListHandler
import com.mikepenz.markdown.compose.MarkdownElement
import com.mikepenz.markdown.compose.components.MarkdownComponentModel
import com.mikepenz.markdown.compose.elements.material.MarkdownBasicText
import com.mikepenz.markdown.utils.getUnescapedTextInNode
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.ast.findChildOfType
import org.intellij.markdown.flavours.gfm.GFMTokenTypes.CHECK_BOX

internal val LocalDetailListDepth = compositionLocalOf { 0 }

@Composable
internal fun MarkdownListItems(
    content: String,
    node: ASTNode,
    modifier: Modifier = Modifier,
) {
    val depth = LocalDetailListDepth.current
    val padding = LocalMarkdownPadding.current
    val components = LocalMarkdownComponents.current
    val typography = LocalMarkdownTypography.current
    val isOrdered = node.type == MarkdownElementTypes.ORDERED_LIST
    val markerType = if (isOrdered) MarkdownTokenTypes.LIST_NUMBER else MarkdownTokenTypes.LIST_BULLET
    val markerStyle = if (isOrdered) typography.ordered else typography.bullet
    val markerHandler = if (isOrdered) LocalOrderedListHandler.current else LocalBulletListHandler.current
    val items = node.children.filter { it.type == MarkdownElementTypes.LIST_ITEM }
    val startNumber = items.firstOrNull()?.findChildOfType(type = MarkdownTokenTypes.LIST_NUMBER)
        ?.getUnescapedTextInNode(allFileText = content)
        ?.takeWhile(Char::isDigit)
        ?.toIntOrNull()
        ?: 1

    CompositionLocalProvider(LocalDetailListDepth provides depth + 1) {
        Column(
            modifier = modifier.padding(
                start = if (depth > 0) padding.listIndent else 0.dp,
                top = padding.list,
                bottom = padding.list,
            ),
        ) {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = padding.listItemTop,
                            bottom = padding.listItemBottom,
                        )
                        .semantics { isTraversalGroup = true },
                    horizontalArrangement = Arrangement.spacedBy(space = 4.dp),
                ) {
                    Box(modifier = Modifier.alignByBaseline()) {
                        val checkbox = item.findChildOfType(type = CHECK_BOX)
                        if (checkbox != null) {
                            components.checkbox(
                                MarkdownComponentModel(
                                    content = content,
                                    node = checkbox,
                                    typography = typography,
                                ),
                            )
                        } else {
                            val sourceMarker = item.findChildOfType(type = markerType)
                                ?.getUnescapedTextInNode(allFileText = content)
                            val marker = markerHandler.transform(
                                type = markerType,
                                bullet = sourceMarker,
                                index = index,
                                listNumber = startNumber,
                                depth = depth,
                            )
                            MarkdownBasicText(
                                text = AnnotatedString(text = marker),
                                style = markerStyle,
                                softWrap = false,
                                maxLines = 1,
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .weight(weight = 1f)
                            .alignByBaseline(),
                    ) {
                        item.children.forEach { child ->
                            if (child.type != markerType && child.type != CHECK_BOX) {
                                MarkdownElement(
                                    node = child,
                                    components = components,
                                    content = content,
                                    includeSpacer = false,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
