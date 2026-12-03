package com.enes.kelimekarti.core

data class ParsedCard(val word: String, val meaning: String, val example: String? = null)

data class ParseResult(val cards: List<ParsedCard>, val skippedLines: List<Int>)

/**
 * Kelime listesi ayrıştırıcı (parser).
 *
 * Desteklenen biçimler (her satır için ayraç otomatik bulunur):
 * - Quizlet dışa aktarma (export) varsayılanı: `kelime<TAB>anlam`
 * - CSV: `kelime,anlam[,örnek cümle]` (tırnaklı alanlar desteklenir)
 * - Noktalı virgül: `kelime;anlam`
 * - Tire: `kelime - anlam`
 *
 * Boş satırlar ve `#` ile başlayan satırlar atlanır. İlk satır başlık
 * (word/kelime/term/terim) ise atlanır.
 */
object WordListParser {
    private val headerWords = setOf("word", "kelime", "term", "terim", "english", "ingilizce")

    fun parse(text: String): ParseResult {
        val cards = mutableListOf<ParsedCard>()
        val skipped = mutableListOf<Int>()
        val seen = mutableSetOf<String>()

        text.removePrefix("﻿").lineSequence().forEachIndexed { index, raw ->
            val lineNo = index + 1
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("#")) return@forEachIndexed

            val fields = splitLine(line).map { it.trim() }
            if (fields.size < 2 || fields[0].isEmpty() || fields[1].isEmpty()) {
                skipped += lineNo
                return@forEachIndexed
            }
            if (cards.isEmpty() && fields[0].lowercase() in headerWords) return@forEachIndexed

            val key = fields[0].lowercase()
            if (!seen.add(key)) return@forEachIndexed // aynı kelime iki kez gelirse ilkini tut

            cards += ParsedCard(
                word = fields[0],
                meaning = fields[1],
                example = fields.getOrNull(2)?.takeIf { it.isNotEmpty() },
            )
        }
        return ParseResult(cards, skipped)
    }

    internal fun splitLine(line: String): List<String> = when {
        '\t' in line -> line.split('\t')
        ';' in line && ',' !in line -> splitQuoted(line, ';')
        ',' in line || '"' in line -> splitQuoted(line, ',')
        " - " in line -> line.split(" - ", limit = 3)
        else -> listOf(line)
    }

    /** Tırnak işaretli CSV alanlarını doğru böler: "a, b",c → [a, b] [c] */
    private fun splitQuoted(line: String, sep: Char): List<String> {
        val out = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> { sb.append('"'); i++ }
                c == '"' -> inQuotes = !inQuotes
                c == sep && !inQuotes -> { out += sb.toString(); sb.clear() }
                else -> sb.append(c)
            }
            i++
        }
        out += sb.toString()
        return out
    }
}
