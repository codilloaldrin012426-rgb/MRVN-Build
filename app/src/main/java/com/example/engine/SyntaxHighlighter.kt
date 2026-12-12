package com.example.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.example.data.model.CodeLanguage

object SyntaxHighlighter {

    private val javaKotlinKeywords = setOf(
        "package", "import", "public", "private", "protected", "class", "interface", "object",
        "extends", "implements", "static", "final", "void", "boolean", "int", "long", "float",
        "double", "new", "return", "if", "else", "for", "while", "switch", "case", "break",
        "try", "catch", "finally", "throw", "throws", "null", "true", "false", "this", "super",
        "val", "var", "fun", "override", "data", "sealed", "when", "suspend", "plugins", "android",
        "defaultConfig", "buildTypes", "dependencies", "implementation", "id"
    )

    private val jsKeywords = setOf(
        "const", "let", "var", "function", "return", "if", "else", "for", "while", "async",
        "await", "import", "export", "default", "class", "new", "true", "false", "null",
        "document", "window", "console", "addEventListener"
    )

    fun highlight(code: String, language: CodeLanguage, darkTheme: Boolean = true): AnnotatedString {
        val keywordColor = if (darkTheme) Color(0xFFC084FC) else Color(0xFF7C3AED)
        val stringColor = if (darkTheme) Color(0xFF34D399) else Color(0xFF059669)
        val commentColor = if (darkTheme) Color(0xFF6B7280) else Color(0xFF9CA3AF)
        val tagColor = if (darkTheme) Color(0xFF38BDF8) else Color(0xFF0284C7)
        val attrColor = if (darkTheme) Color(0xFFFBBF24) else Color(0xFFD97706)
        val numberColor = if (darkTheme) Color(0xFFF472B6) else Color(0xFFDB2777)
        val annotationColor = if (darkTheme) Color(0xFFFB923C) else Color(0xFFEA580C)

        return buildAnnotatedString {
            append(code)

            when (language) {
                CodeLanguage.XML, CodeLanguage.HTML -> {
                    // Tags: <tag or </tag or >
                    Regex("</?[a-zA-Z0-9:._-]+").findAll(code).forEach {
                        addStyle(SpanStyle(color = tagColor, fontWeight = FontWeight.SemiBold), it.range.first, it.range.last + 1)
                    }
                    // Attributes: android:name= or class=
                    Regex("""\s([a-zA-Z0-9:_-]+)=""") .findAll(code).forEach { match ->
                        val group = match.groups[1] ?: return@forEach
                        addStyle(SpanStyle(color = attrColor), group.range.first, group.range.last + 1)
                    }
                    // Strings "..."
                    Regex("\"[^\"]*\"").findAll(code).forEach {
                        addStyle(SpanStyle(color = stringColor), it.range.first, it.range.last + 1)
                    }
                    // Comments <!-- ... -->
                    Regex("<!--[\\s\\S]*?-->").findAll(code).forEach {
                        addStyle(SpanStyle(color = commentColor), it.range.first, it.range.last + 1)
                    }
                }
                CodeLanguage.CSS -> {
                    // Selectors and properties
                    Regex("""([a-zA-Z-]+)\s*:""").findAll(code).forEach { match ->
                        val g = match.groups[1] ?: return@forEach
                        addStyle(SpanStyle(color = tagColor), g.range.first, g.range.last + 1)
                    }
                    Regex("#[0-9a-fA-F]{3,8}|\\b\\d+(px|dp|rem|em|%)?\\b").findAll(code).forEach {
                        addStyle(SpanStyle(color = numberColor), it.range.first, it.range.last + 1)
                    }
                    Regex("/\\*[\\s\\S]*?\\*/").findAll(code).forEach {
                        addStyle(SpanStyle(color = commentColor), it.range.first, it.range.last + 1)
                    }
                }
                else -> {
                    val keywords = if (language == CodeLanguage.JS) jsKeywords else javaKotlinKeywords
                    Regex("\\b(${keywords.joinToString("|")})\\b").findAll(code).forEach {
                        addStyle(SpanStyle(color = keywordColor, fontWeight = FontWeight.SemiBold), it.range.first, it.range.last + 1)
                    }
                    Regex("@[A-Za-z_][A-Za-z0-9_]*").findAll(code).forEach {
                        addStyle(SpanStyle(color = annotationColor), it.range.first, it.range.last + 1)
                    }
                    Regex("\\b\\d+(\\.\\d+)?[fL]?\\b").findAll(code).forEach {
                        addStyle(SpanStyle(color = numberColor), it.range.first, it.range.last + 1)
                    }
                    Regex("\"([^\"\\\\]|\\\\.)*\"|'([^'\\\\]|\\\\.)*'").findAll(code).forEach {
                        addStyle(SpanStyle(color = stringColor), it.range.first, it.range.last + 1)
                    }
                    Regex("//[^\\n]*|/\\*[\\s\\S]*?\\*/").findAll(code).forEach {
                        addStyle(SpanStyle(color = commentColor), it.range.first, it.range.last + 1)
                    }
                }
            }
        }
    }
}
