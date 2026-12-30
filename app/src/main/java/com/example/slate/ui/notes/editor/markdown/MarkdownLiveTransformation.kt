package com.example.slate.ui.notes.editor.markdown

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

/** Displays Markdown formatting as the note is edited. */
internal class MarkdownLiveTransformation(
    private val keywordColor: Color,
    private val stringColor: Color,
    private val commentColor: Color,
    private val numberColor: Color
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val renderer = MarkdownTextRenderer(text.text, keywordColor, stringColor, commentColor, numberColor)
        val rendered = renderer.render()
        return TransformedText(rendered, renderer.offsetMapping())
    }
}

private class MarkdownTextRenderer(
    private val source: String,
    private val keywordColor: Color,
    private val stringColor: Color,
    private val commentColor: Color,
    private val numberColor: Color
) {
    private val output = AnnotatedString.Builder()
    private val originalToRendered = IntArray(source.length + 1)
    private val renderedToOriginal = mutableListOf(0)
    private var inCodeFence = false
    private var codeLanguage: String? = null

    fun render(): AnnotatedString {
        var lineStart = 0
        while (lineStart <= source.length) {
            val newline = source.indexOf('\n', lineStart)
            val lineEnd = if (newline == -1) source.length else newline
            renderLine(lineStart, lineEnd)
            if (newline == -1) break
            appendSource(newline, newline + 1)
            lineStart = newline + 1
        }
        originalToRendered[source.length] = output.length
        setRenderedBoundary(output.length, source.length)
        return output.toAnnotatedString()
    }

    fun offsetMapping(): OffsetMapping {
        val forward = originalToRendered.copyOf()
        val backward = renderedToOriginal.toIntArray()
        return object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                forward[offset.coerceIn(0, forward.lastIndex)]

            override fun transformedToOriginal(offset: Int): Int =
                backward[offset.coerceIn(0, backward.lastIndex)]
        }
    }

    private fun renderLine(start: Int, end: Int) {
        val fence = fenceMarker(start, end)
        if (fence != null) {
            appendSource(start, end, CODE_STYLE)
            if (inCodeFence) {
                inCodeFence = false
                codeLanguage = null
            } else {
                inCodeFence = true
                codeLanguage = fenceLanguage(start, end)
            }
            return
        }
        if (inCodeFence) {
            appendCodeLine(start, end)
            return
        }

        var contentStart = start
        val headingLevel = headingLevel(start, end)
        if (headingLevel > 0) {
            contentStart = start + headingLevel + 1
            hideSource(start, contentStart)
            appendInline(contentStart, end, headingStyle(headingLevel))
            return
        }

        val quoteMarker = quoteMarkerEnd(start, end)
        if (quoteMarker > start) {
            val marker = source.indexOf('>', start)
            appendSource(start, marker)
            appendReplacement(marker, marker + 1, "│", SpanStyle(fontWeight = FontWeight.Bold))
            contentStart = quoteMarker
            appendInline(contentStart, end)
            return
        }

        val listMarker = listMarker(start, end)
        if (listMarker != null) {
            val (markerStart, markerEnd) = listMarker
            appendSource(start, markerStart)
            appendReplacement(markerStart, markerStart + 1, "•", SpanStyle(fontWeight = FontWeight.Bold))
            appendSource(markerStart + 1, markerEnd)
            appendInline(markerEnd, end)
            return
        }

        appendInline(start, end)
    }

    private fun appendCodeLine(start: Int, end: Int) {
        val language = codeLanguage
        when (language) {
            "kotlin", "kt", "kts" -> appendTokenizedCodeLine(start, end, KOTLIN_TOKEN) { token, _ ->
                kotlinTokenColor(token)
            }
            "bash", "sh", "shell", "zsh" -> appendTokenizedCodeLine(start, end, SHELL_TOKEN, ::shellTokenColor)
            else -> {
                val pattern = if (language in HASH_COMMENT_LANGUAGES) HASH_COMMENT_TOKEN else GENERIC_TOKEN
                appendTokenizedCodeLine(start, end, pattern) { token, _ -> genericTokenColor(token) }
            }
        }
    }

    private fun appendTokenizedCodeLine(
        start: Int,
        end: Int,
        tokenPattern: Regex,
        tokenColor: (String, String) -> Color?
    ) {
        var cursor = start
        val line = source.substring(start, end)
        for (match in tokenPattern.findAll(line)) {
            val tokenStart = start + match.range.first
            val tokenEnd = start + match.range.last + 1
            appendSource(cursor, tokenStart, CODE_STYLE)
            val token = match.value
            val color = tokenColor(token, line.substring(0, match.range.first))
            appendSource(tokenStart, tokenEnd, color?.let { CODE_STYLE.copy(color = it) } ?: CODE_STYLE)
            cursor = tokenEnd
        }
        appendSource(cursor, end, CODE_STYLE)
    }

    private fun kotlinTokenColor(token: String): Color? = when {
        token.startsWith("//") -> commentColor
        token.startsWith('"') || token.startsWith('\'') -> stringColor
        token.startsWith('@') -> keywordColor
        token.firstOrNull()?.isDigit() == true -> numberColor
        token in KOTLIN_KEYWORDS -> keywordColor
        else -> null
    }

    private fun shellTokenColor(token: String, prefix: String): Color? = when {
        token.startsWith('#') -> commentColor
        token.startsWith('"') || token.startsWith('\'') -> stringColor
        token.startsWith('$') -> stringColor
        token.startsWith('-') -> keywordColor
        token.firstOrNull()?.isDigit() == true -> numberColor
        token in SHELL_COMMANDS && prefix.isBlank() -> keywordColor
        else -> null
    }

    private fun genericTokenColor(token: String): Color? = when {
        token.startsWith("//") || token.startsWith("/*") || token.startsWith('#') -> commentColor
        token.startsWith('"') || token.startsWith('\'') || token.startsWith('`') -> stringColor
        token.firstOrNull()?.isDigit() == true -> numberColor
        token in COMMON_KEYWORDS -> keywordColor
        else -> null
    }

    private fun fenceLanguage(start: Int, end: Int): String? {
        var marker = start
        while (marker < end && source[marker] == ' ') marker++
        val character = source[marker]
        while (marker < end && source[marker] == character) marker++
        return source.substring(marker, end)
            .trim()
            .split(Regex("\\s+"))
            .firstOrNull()
            ?.lowercase()
            ?.ifBlank { null }
    }

    private fun appendInline(start: Int, end: Int, baseStyle: SpanStyle? = null) {
        val line = source.substring(start, end)
        var cursor = 0
        for (match in INLINE_MARKDOWN.findAll(line)) {
            val matchStart = start + match.range.first
            val matchEnd = start + match.range.last + 1
            appendSource(start + cursor, matchStart, baseStyle)

            when {
                match.groups[1] != null || match.groups[2] != null -> {
                    val content = match.groups[1] ?: match.groups[2]!!
                    hideSource(matchStart, start + content.range.first)
                    appendSource(start + content.range.first, start + content.range.last + 1, SpanStyle(fontWeight = FontWeight.Bold))
                    hideSource(start + content.range.last + 1, matchEnd)
                }
                match.groups[3] != null -> {
                    val content = match.groups[3]!!
                    hideSource(matchStart, start + content.range.first)
                    appendSource(start + content.range.first, start + content.range.last + 1, SpanStyle(textDecoration = TextDecoration.LineThrough))
                    hideSource(start + content.range.last + 1, matchEnd)
                }
                match.groups[4] != null -> {
                    val content = match.groups[4]!!
                    hideSource(matchStart, start + content.range.first)
                    appendSource(start + content.range.first, start + content.range.last + 1, CODE_STYLE)
                    hideSource(start + content.range.last + 1, matchEnd)
                }
                match.groups[5] != null || match.groups[6] != null -> {
                    val content = match.groups[5] ?: match.groups[6]!!
                    hideSource(matchStart, start + content.range.first)
                    appendSource(start + content.range.first, start + content.range.last + 1, SpanStyle(fontStyle = FontStyle.Italic))
                    hideSource(start + content.range.last + 1, matchEnd)
                }
                match.groups[7] != null -> {
                    val label = match.groups[7]!!
                    hideSource(matchStart, start + label.range.first)
                    appendSource(
                        start + label.range.first,
                        start + label.range.last + 1,
                        SpanStyle(textDecoration = TextDecoration.Underline)
                    )
                    hideSource(start + label.range.last + 1, matchEnd)
                }
            }
            cursor = match.range.last + 1
        }
        appendSource(start + cursor, end, baseStyle)
    }

    private fun appendSource(start: Int, end: Int, style: SpanStyle? = null) {
        if (start >= end) return
        if (style != null) output.pushStyle(style)
        for (index in start until end) {
            val renderedOffset = output.length
            originalToRendered[index] = renderedOffset
            setRenderedBoundary(renderedOffset, index)
            output.append(source[index])
            originalToRendered[index + 1] = output.length
            setRenderedBoundary(output.length, index + 1)
        }
        if (style != null) output.pop()
    }

    private fun appendReplacement(start: Int, end: Int, replacement: String, style: SpanStyle? = null) {
        require(end - start == replacement.length) { "Replacement must preserve source length" }
        if (style != null) output.pushStyle(style)
        for (offset in replacement.indices) {
            val sourceOffset = start + offset
            val renderedOffset = output.length
            originalToRendered[sourceOffset] = renderedOffset
            setRenderedBoundary(renderedOffset, sourceOffset)
            output.append(replacement[offset])
            originalToRendered[sourceOffset + 1] = output.length
            setRenderedBoundary(output.length, sourceOffset + 1)
        }
        if (style != null) output.pop()
    }

    private fun hideSource(start: Int, end: Int) {
        val renderedOffset = output.length
        for (sourceOffset in start..end) originalToRendered[sourceOffset] = renderedOffset
        setRenderedBoundary(renderedOffset, end)
    }

    private fun setRenderedBoundary(renderedOffset: Int, sourceOffset: Int) {
        while (renderedToOriginal.size <= renderedOffset) renderedToOriginal.add(sourceOffset)
        renderedToOriginal[renderedOffset] = sourceOffset
    }

    private fun headingLevel(start: Int, end: Int): Int {
        var index = start
        while (index < end && source[index] == '#' && index - start < 6) index++
        val count = index - start
        return if (count > 0 && index < end && source[index].isWhitespace()) count else 0
    }

    private fun quoteMarkerEnd(start: Int, end: Int): Int {
        var marker = start
        while (marker < end && (source[marker] == ' ' || source[marker] == '\t')) marker++
        if (marker >= end || source[marker] != '>') return start
        return if (marker + 1 < end && source[marker + 1] == ' ') marker + 1 else marker + 1
    }

    private fun listMarker(start: Int, end: Int): Pair<Int, Int>? {
        var marker = start
        while (marker < end && (source[marker] == ' ' || source[marker] == '\t')) marker++
        if (marker + 1 >= end || source[marker] !in "-*+" || !source[marker + 1].isWhitespace()) return null
        var content = marker + 1
        while (content < end && source[content].isWhitespace()) content++
        return marker to content
    }

    private fun fenceMarker(start: Int, end: Int): Char? {
        var marker = start
        while (marker < end && source[marker] == ' ') marker++
        if (marker + 2 >= end) return null
        val character = source[marker]
        return if ((character == '`' || character == '~') &&
            source[marker + 1] == character && source[marker + 2] == character
        ) character else null
    }

    private fun headingStyle(level: Int) = SpanStyle(
        fontSize = when (level) {
            1 -> 28.sp
            2 -> 24.sp
            3 -> 21.sp
            4 -> 19.sp
            5 -> 17.sp
            else -> 16.sp
        },
        fontWeight = FontWeight.SemiBold
    )

    private companion object {
        val CODE_STYLE = SpanStyle(fontFamily = FontFamily.Monospace)
        val KOTLIN_TOKEN = Regex(
            "//.*|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|@[A-Za-z_]\\w*|\\b\\d+(?:\\.\\d+)?\\b|\\b[A-Za-z_]\\w*\\b"
        )
        val SHELL_TOKEN = Regex(
            "#.*|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|\\${'$'}\\{[^}]*\\}|\\${'$'}[A-Za-z_][A-Za-z0-9_]*|--?[A-Za-z][A-Za-z0-9-]*|\\b\\d+\\b|\\b[A-Za-z_][A-Za-z0-9_-]*\\b"
        )
        val GENERIC_TOKEN = Regex(
            "//.*|/\\*.*?\\*/|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|`(?:\\\\.|[^`\\\\])*`|\\b\\d+(?:\\.\\d+)?\\b|\\b[A-Za-z_][A-Za-z0-9_]*\\b"
        )
        val HASH_COMMENT_TOKEN = Regex(
            "#.*|//.*|/\\*.*?\\*/|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|`(?:\\\\.|[^`\\\\])*`|\\b\\d+(?:\\.\\d+)?\\b|\\b[A-Za-z_][A-Za-z0-9_]*\\b"
        )
        val HASH_COMMENT_LANGUAGES = setOf("python", "py", "ruby", "rb", "yaml", "yml", "toml", "r", "makefile")
        val COMMON_KEYWORDS = setOf(
            "abstract", "and", "as", "async", "await", "bool", "boolean", "break", "byte", "case", "catch",
            "char", "class", "const", "continue", "def", "default", "delegate", "delete", "do", "double",
            "elif", "else", "elseif", "enum", "except", "export", "extends", "extern", "false", "final",
            "finally", "float", "for", "foreach", "from", "func", "function", "fun", "global", "go", "goto",
            "if", "implements", "import", "in", "include", "instanceof", "int", "integer", "interface", "is",
            "lambda", "let", "long", "match", "module", "mut", "namespace", "new", "nil", "none", "nonlocal",
            "not", "null", "object", "operator", "or", "package", "pass", "private", "protected", "public",
            "raise", "return", "self", "short", "signed", "sizeof", "static", "struct", "super", "switch",
            "synchronized", "template", "this", "throw", "throws", "trait", "true", "try", "type", "typedef",
            "typename", "union", "unsigned", "use", "using", "var", "virtual", "void", "volatile", "where",
            "while", "with", "yield", "val", "when", "println", "select", "insert", "update", "delete", "from",
            "where", "join", "left", "right", "inner", "outer", "on", "group", "by", "order", "having", "limit",
            "create", "table", "values", "set", "into", "as", "distinct", "count", "sum", "avg", "min", "max"
        )
        val SHELL_COMMANDS = setOf("curl", "wget", "git", "ssh", "scp", "cat", "echo", "printf", "export", "cd")
        val KOTLIN_KEYWORDS = setOf(
            "as", "break", "class", "continue", "do", "else", "false", "for", "fun", "if", "in",
            "interface", "is", "null", "object", "package", "return", "super", "this", "throw", "true",
            "try", "typealias", "val", "var", "when", "while", "by", "catch", "constructor", "delegate",
            "dynamic", "field", "file", "finally", "get", "import", "init", "param", "property", "receiver",
            "set", "setparam", "where", "actual", "abstract", "annotation", "companion", "const", "crossinline",
            "data", "enum", "expect", "external", "final", "infix", "inline", "inner", "internal", "lateinit",
            "noinline", "open", "operator", "out", "override", "private", "protected", "public", "reified",
            "sealed", "suspend", "tailrec", "vararg", "value"
        )
        val INLINE_MARKDOWN = Regex(
            "\\*\\*(.+?)\\*\\*|__(.+?)__|~~(.+?)~~|`([^`]+)`|(?<!\\*)\\*([^*]+?)\\*(?!\\*)|(?<!_)_([^_]+?)_(?!_)|\\[([^\\]]+)\\]\\(([^)]+)\\)"
        )
    }
}
