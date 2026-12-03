package com.enes.kelimekarti.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WordListParserTest {

    @Test fun quizletTabExport() {
        val r = WordListParser.parse("abandon\tterk etmek\nmitigate\thafifletmek, azaltmak\n")
        assertEquals(2, r.cards.size)
        assertEquals(ParsedCard("mitigate", "hafifletmek, azaltmak"), r.cards[1])
    }

    @Test fun csvWithHeaderQuotesAndExample() {
        val text = "﻿word,meaning,example\n" +
            "\"scarce\",\"kıt, az bulunan\",\"Water is scarce here.\"\n" +
            "feasible,uygulanabilir\n"
        val r = WordListParser.parse(text)
        assertEquals(2, r.cards.size)
        assertEquals("kıt, az bulunan", r.cards[0].meaning)
        assertEquals("Water is scarce here.", r.cards[0].example)
        assertNull(r.cards[1].example)
    }

    @Test fun semicolonAndDash() {
        val r = WordListParser.parse("hinder;engellemek\nfoster - teşvik etmek")
        assertEquals(listOf("hinder", "foster"), r.cards.map { it.word })
        assertEquals("teşvik etmek", r.cards[1].meaning)
    }

    @Test fun skipsBadLinesCommentsAndDuplicates() {
        val r = WordListParser.parse("# not\nsadece_kelime\nbias,önyargı\nBias,taraflılık\n\n")
        assertEquals(1, r.cards.size)
        assertEquals("önyargı", r.cards[0].meaning)
        assertEquals(listOf(2), r.skippedLines)
    }
}
