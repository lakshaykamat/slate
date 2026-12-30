package com.example.slate.ui.notes.editor.markdown

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import org.commonmark.node.BlockQuote
import org.commonmark.node.BulletList
import org.commonmark.node.Code
import org.commonmark.node.Emphasis
import org.commonmark.node.FencedCodeBlock
import org.commonmark.node.HardLineBreak
import org.commonmark.node.Heading
import org.commonmark.node.HtmlBlock
import org.commonmark.node.HtmlInline
import org.commonmark.node.IndentedCodeBlock
import org.commonmark.node.Link
import org.commonmark.node.ListItem
import org.commonmark.node.Node
import org.commonmark.node.OrderedList
import org.commonmark.node.Paragraph
import org.commonmark.node.SoftLineBreak
import org.commonmark.node.StrongEmphasis
import org.commonmark.node.Text as MarkdownText
import org.commonmark.node.ThematicBreak
import org.commonmark.parser.Parser

@Composable
fun MarkdownContent(source: String) {
    val document = remember(source) { Parser.builder().build().parse(source) }
    MarkdownBlocks(document)
}

@Composable
private fun MarkdownBlocks(parent: Node) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        var child = parent.firstChild
        while (child != null) {
            MarkdownBlock(child)
            child = child.next
        }
    }
}

@Composable
private fun MarkdownBlock(node: Node) {
    when (node) {
        is Heading -> Text(
            inlineText(node),
            style = when (node.level) {
                1 -> MaterialTheme.typography.headlineLarge
                2 -> MaterialTheme.typography.headlineMedium
                3 -> MaterialTheme.typography.headlineSmall
                4 -> MaterialTheme.typography.titleLarge
                5 -> MaterialTheme.typography.titleMedium
                else -> MaterialTheme.typography.titleSmall
            },
            fontWeight = FontWeight.SemiBold
        )
        is Paragraph -> Text(inlineText(node), style = MaterialTheme.typography.bodyLarge)
        is FencedCodeBlock -> CodeBlock(node.literal)
        is IndentedCodeBlock -> CodeBlock(node.literal)
        is HtmlBlock -> CodeBlock(node.literal)
        is ThematicBreak -> HorizontalDivider()
        is BlockQuote -> Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.fillMaxHeight().width(3.dp).background(MaterialTheme.colorScheme.outlineVariant))
            Column(Modifier.padding(start = 12.dp)) { MarkdownBlocks(node) }
        }
        is BulletList -> MarkdownList(node, ordered = false)
        is OrderedList -> MarkdownList(node, ordered = true)
        is ListItem -> MarkdownBlocks(node)
        else -> MarkdownBlocks(node)
    }
}

@Composable
private fun MarkdownList(node: Node, ordered: Boolean) {
    var number = (node as? OrderedList)?.markerStartNumber ?: 1
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        var item = node.firstChild
        while (item != null) {
            Row {
                Text(if (ordered) "${number++}." else "•", Modifier.padding(end = 10.dp),
                    style = MaterialTheme.typography.bodyLarge)
                Column(Modifier.weight(1f)) { MarkdownBlocks(item!!) }
            }
            item = item.next
        }
    }
}

@Composable
private fun CodeBlock(code: String) {
    Text(
        code.trimEnd('\n'),
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(12.dp),
        style = MaterialTheme.typography.bodyMedium,
        fontFamily = FontFamily.Monospace
    )
}

private fun inlineText(node: Node): AnnotatedString = buildAnnotatedString { appendChildren(node) }

private fun AnnotatedString.Builder.appendChildren(parent: Node) {
    var child = parent.firstChild
    while (child != null) {
        when (child) {
            is MarkdownText -> append(child.literal)
            is Code -> {
                pushStyle(SpanStyle(fontFamily = FontFamily.Monospace))
                append(child.literal)
                pop()
            }
            is Emphasis -> {
                pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                appendChildren(child)
                pop()
            }
            is StrongEmphasis -> {
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                appendChildren(child)
                pop()
            }
            is Link -> {
                val safe = child.destination.startsWith("https://", ignoreCase = true) ||
                    child.destination.startsWith("http://", ignoreCase = true) ||
                    child.destination.startsWith("mailto:", ignoreCase = true)
                if (safe) {
                    pushLink(LinkAnnotation.Url(child.destination,
                        TextLinkStyles(style = SpanStyle(textDecoration = TextDecoration.Underline))))
                }
                appendChildren(child)
                if (safe) pop()
            }
            is SoftLineBreak -> append(' ')
            is HardLineBreak -> append('\n')
            is HtmlInline -> append(child.literal)
            else -> appendChildren(child)
        }
        child = child.next
    }
}
