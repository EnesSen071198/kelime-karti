package com.enes.kelimekarti.data

data class TopicInfo(val code: String, val name: String, val emoji: String)

object Topics {
    val all: List<TopicInfo> = listOf(
        TopicInfo("in", "İnsan & İlişkiler", "👥"),
        TopicInfo("vu", "Vücut & Sağlık", "🩺"),
        TopicInfo("du", "Duygu & Karakter", "💭"),
        TopicInfo("hy", "Hayvanlar", "🐾"),
        TopicInfo("ye", "Yemek & İçecek", "🍽️"),
        TopicInfo("do", "Doğa & Hava", "🌿"),
        TopicInfo("ev", "Ev & Eşyalar", "🏠"),
        TopicInfo("gi", "Giyim & Moda", "👕"),
        TopicInfo("se", "Şehir & Seyahat", "✈️"),
        TopicInfo("is", "İş & Ekonomi", "💼"),
        TopicInfo("eg", "Eğitim & Bilim", "🎓"),
        TopicInfo("tm", "Teknoloji & Medya", "💻"),
        TopicInfo("sa", "Sanat, Spor & Eğlence", "🎨"),
        TopicInfo("to", "Toplum & Siyaset", "🏛️"),
        TopicInfo("zs", "Zaman & Sayılar", "⏰"),
        TopicInfo("fi", "Temel Fiiller", "🏃"),
        TopicInfo("si", "Sıfatlar", "✨"),
        TopicInfo("so", "Genel & Soyut", "🧩"),
        TopicInfo("ak", "e-YDS Akademik", "📘"),
    )
    private val byCode = all.associateBy { it.code }
    fun of(code: String?): TopicInfo? = code?.let { byCode[it] }
}

/** Çalışma / widget destesi. [key] ayarlarda saklanır. */
sealed class Deck(val key: String) {
    data object All : Deck("all")
    data class Freq(val top: Int) : Deck("freq:$top")
    data class Topic(val code: String) : Deck("topic:$code")
    data class Level(val level: String) : Deck("level:$level")
    data object Mine : Deck("mine")

    val label: String
        get() = when (this) {
            All -> "Tüm kelimeler"
            is Freq -> "En sık $top kelime"
            is Topic -> Topics.of(code)?.let { "${it.emoji} ${it.name}" } ?: code
            is Level -> "$level seviyesi"
            Mine -> "Kendi listem"
        }

    val shortLabel: String
        get() = when (this) {
            All -> "Tümü"
            is Freq -> "İlk $top"
            is Topic -> Topics.of(code)?.name ?: code
            is Level -> level
            Mine -> "Listem"
        }

    fun matches(c: CardEntity): Boolean = when (this) {
        All -> true
        is Freq -> c.freqRank != null && c.freqRank <= top
        is Topic -> c.topic == code
        is Level -> c.level == level
        Mine -> !c.builtin
    }

    // DAO filtre parametreleri
    val topicParam get() = (this as? Topic)?.code
    val levelParam get() = (this as? Level)?.level
    val maxRankParam get() = (this as? Freq)?.top
    val mineOnlyParam get() = this is Mine

    companion object {
        val FREQS = listOf(100, 200, 500, 1000, 2000)
        val LEVELS = listOf("A1", "A2", "B1", "B2", "C1", "C2")

        fun parse(key: String?): Deck = when {
            key == null || key == "all" -> All
            key == "mine" -> Mine
            key.startsWith("freq:") -> key.removePrefix("freq:").toIntOrNull()?.let { Freq(it) } ?: All
            key.startsWith("topic:") -> Topic(key.removePrefix("topic:"))
            key.startsWith("level:") -> Level(key.removePrefix("level:"))
            else -> All
        }
    }
}
