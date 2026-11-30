package com.shihcheeng.sspaiyou.ui.screen.detail

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.model.MarkdownTypography
import com.shihcheeng.sspaiyou.ui.theme.sspaiReaderTypo
import com.shihcheeng.sspaiyou.ui.theme.toMarkDownColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DetailMarkdownListTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun articlePaddingAppliesOnceToListsAndNestedContent() {
        val articlePadding = mutableStateOf(value = 0.dp)
        val articleParagraph = "正文段落"
        val listParagraphs = listOf("无序列表段落", "列表引用段落", "嵌套有序列表段落", "顶层有序列表段落")

        compose.setContent {
            MaterialTheme {
                Markdown(
                    content = """
                        $articleParagraph

                        - 无序列表段落

                          > 列表引用段落

                          1. 嵌套有序列表段落

                        1. 顶层有序列表段落
                    """.trimIndent(),
                    colors = MaterialTheme.colorScheme.toMarkDownColors(),
                    typography = sspaiReaderTypo(),
                    components = DetailMarkComponents(
                        padding = PaddingValues(horizontal = articlePadding.value),
                    ),
                    immediate = true,
                )
            }
        }

        val articleStart = paragraphStart(text = articleParagraph)
        val listStarts = listParagraphs.associateWith { paragraphStart(text = it) }

        compose.runOnIdle { articlePadding.value = 16.dp }

        val paddingDelta = paragraphStart(text = articleParagraph) - articleStart
        assertTrue(paddingDelta > 0f)
        listStarts.forEach { (text, start) ->
            assertEquals(text, start + paddingDelta, paragraphStart(text = text), 0.5f)
        }
    }

    @Test
    fun listMarkersShareTheFirstTextBaseline() {
        val wrappedText = "这条列表正文包含足够多的中文字，可以在测试宽度下换到第二行，用于验证列表标记和正文的首行基线。"
        val readerTypography = sspaiReaderTypo(fontScale = 1.3f)
        val typography = object : MarkdownTypography by readerTypography {
            override val ordered = readerTypography.ordered.copy(fontSize = 11.sp, lineHeight = 16.sp)
            override val bullet = readerTypography.bullet.copy(fontSize = 11.sp, lineHeight = 16.sp)
        }

        compose.setContent {
            MaterialTheme {
                Markdown(
                    content = """
                        正文段落

                        9. $wrappedText
                        10. 第二个有序列表项

                        - 普通无序列表项
                        - [x] 已完成任务
                    """.trimIndent(),
                    modifier = Modifier.width(width = 240.dp),
                    colors = MaterialTheme.colorScheme.toMarkDownColors(),
                    typography = typography,
                    components = DetailMarkComponents(
                        padding = PaddingValues(horizontal = 16.dp),
                    ),
                    immediate = true,
                )
            }
        }

        assertTrue(textLayout(text = wrappedText).lineCount > 1)
        assertEquals(paragraphStart(text = "正文段落"), paragraphStart(text = "9. "), 0.5f)
        assertEquals(firstBaseline(text = wrappedText), firstBaseline(text = "9. "), 1f)
        assertEquals(firstBaseline(text = "第二个有序列表项"), firstBaseline(text = "10. "), 1f)
        assertEquals(firstBaseline(text = "普通无序列表项"), firstBaseline(text = "• "), 1f)
        assertEquals(firstBaseline(text = "已完成任务"), firstBaseline(text = "[x] "), 1f)
    }

    private fun paragraphStart(text: String): Float =
        compose.onNodeWithText(text = text).fetchSemanticsNode().positionInRoot.x

    private fun firstBaseline(text: String): Float =
        compose.onNodeWithText(text = text).fetchSemanticsNode().positionInRoot.y +
            textLayout(text = text).firstBaseline

    private fun textLayout(text: String): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(text = text)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        return layouts.single()
    }
}
