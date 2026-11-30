package com.shihcheeng.sspaiyou.ui.screen.detail

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mikepenz.markdown.compose.components.CurrentComponentsBridge
import com.mikepenz.markdown.compose.components.CustomMarkdownComponent
import com.mikepenz.markdown.compose.components.MarkdownComponent
import com.mikepenz.markdown.compose.components.MarkdownComponents
import com.mikepenz.markdown.compose.elements.MarkdownCodeBlock
import com.mikepenz.markdown.compose.elements.MarkdownCodeFence
import com.shihcheeng.sspaiyou.ui.compoents.ReaderMarkdownImage
import org.intellij.markdown.MarkdownTokenTypes

class DetailMarkComponents(
    padding: PaddingValues,
    onImageClick: ((String) -> Unit)? = null,
) : MarkdownComponents {
    private val textModifier = Modifier.padding(paddingValues = padding)

    @Composable
    private fun Modifier.blockTextModifier() = if (LocalDetailListDepth.current == 0) {
        this.then(textModifier)
    } else {
        this.then(Modifier)
    }

    private val listComponent: MarkdownComponent = {
        MarkdownListItems(
            content = it.content,
            node = it.node,
            modifier = Modifier.blockTextModifier(),
        )
    }

    override val alert: MarkdownComponent = CurrentComponentsBridge.alert
    override val blockQuote: MarkdownComponent = CurrentComponentsBridge.blockQuote
    override val checkbox: MarkdownComponent = CurrentComponentsBridge.checkbox
    override val codeBlock: MarkdownComponent = {
        MarkdownCodeBlock(
            content = it.content,
            node = it.node,
            style = it.typography.code
        ) { code, lang, style ->
            DetailMarkdownCode(
                code = code,
                language = lang,
                style = style
            )
        }
    }

    override val codeFence: MarkdownComponent = {
        MarkdownCodeFence(
            content = it.content,
            node = it.node,
            style = it.typography.code
        ) { code, language, style ->
            DetailMarkdownCode(code = code, language = language, style = style)
        }
    }
    override val custom: CustomMarkdownComponent? = CurrentComponentsBridge.custom
    override val eol: MarkdownComponent = CurrentComponentsBridge.eol
    override val heading4: MarkdownComponent = {
        DetailMarkdownHeader(
            modifier = Modifier.blockTextModifier(),
            content = it.content,
            node = it.node,
            style = it.typography.h4,
        )
    }
    override val heading5: MarkdownComponent = {
        DetailMarkdownHeader(
            modifier = Modifier.blockTextModifier(),
            content = it.content,
            node = it.node,
            style = it.typography.h5,
        )
    }
    override val heading6: MarkdownComponent = {
        DetailMarkdownHeader(
            modifier = Modifier.blockTextModifier(),
            content = it.content,
            node = it.node,
            style = it.typography.h6,
        )
    }
    override val horizontalRule: MarkdownComponent = CurrentComponentsBridge.horizontalRule
    override val inlineImage: MarkdownComponent = CurrentComponentsBridge.inlineImage
    override val orderedList: MarkdownComponent = listComponent
    override val setextHeading1: MarkdownComponent = {
        DetailMarkdownHeader(
            modifier = Modifier.blockTextModifier(),
            content = it.content,
            node = it.node,
            style = it.typography.h1,
            contentChildType = MarkdownTokenTypes.SETEXT_CONTENT
        )
    }

    override val setextHeading2: MarkdownComponent = {
        DetailMarkdownHeader(
            modifier = Modifier.blockTextModifier(),
            content = it.content,
            node = it.node,
            style = it.typography.h2,
            contentChildType = MarkdownTokenTypes.SETEXT_CONTENT
        )
    }

    override val text: MarkdownComponent = CurrentComponentsBridge.text
    override val unorderedList: MarkdownComponent = listComponent

    override val heading1: MarkdownComponent = {
        DetailMarkdownHeader(
            modifier = Modifier.blockTextModifier(),
            content = it.content,
            node = it.node,
            style = it.typography.h1,
        )
    }

    override val heading2: MarkdownComponent = {
        DetailMarkdownHeader(
            modifier = Modifier.blockTextModifier(),
            content = it.content,
            node = it.node,
            style = it.typography.h2,
        )
    }

    override val heading3: MarkdownComponent = {
        DetailMarkdownHeader(
            modifier = Modifier.blockTextModifier(),
            content = it.content,
            node = it.node,
            style = it.typography.h3,
        )
    }

    override val image: MarkdownComponent = {
        ReaderMarkdownImage(
            content = it.content,
            node = it.node,
            onImageClick = onImageClick,
        )
    }

    override val paragraph: MarkdownComponent = { paragraph ->
        if (LocalDetailListDepth.current > 0) {
            CurrentComponentsBridge.paragraph(paragraph)
        } else {
            DetailMarkdownParagraph(
                content = paragraph.content,
                node = paragraph.node,
                modifier = textModifier,
                style = paragraph.typography.paragraph,
            )
        }
    }

    override val table: MarkdownComponent = {
        DetailArticleTable(
            content = it.content,
            node = it.node,
            style = it.typography.table,
            modifier = textModifier
        )
    }
}
