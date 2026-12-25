package com.boulderingapp.domain.model

// Kategorie tagów przypisywanych trasom boulderowym
enum class BoulderTagCategory(val label: String) {
    ATTEMPT("Attempt"),
    TYPE("Type"),
    STYLE("Style"),
    HOLDS("Holds"),
    CUSTOM("Custom");

    companion object {
        // Kolejność wyświetlania predefiniowanych kategorii w UI i filtrach
        val predefinedOrder: List<BoulderTagCategory> = listOf(
            ATTEMPT,
            TYPE,
            STYLE,
            HOLDS
        )
    }
}

// Predefiniowane tagi tras boulderowych z przypisaną kategorią domenową
enum class PredefinedBoulderTag(
    val label: String,
    val category: BoulderTagCategory
) {
    // Attempt
    PROJECT("project", BoulderTagCategory.ATTEMPT),
    HARD("hard", BoulderTagCategory.ATTEMPT),
    SOFT("soft", BoulderTagCategory.ATTEMPT),
    CLOSE("close", BoulderTagCategory.ATTEMPT),

    // Type
    SLAB("slab", BoulderTagCategory.TYPE),
    OVERHANG("overhang", BoulderTagCategory.TYPE),
    ANGLE_0_15("0–15°", BoulderTagCategory.TYPE),
    ANGLE_15_30("15–30°", BoulderTagCategory.TYPE),
    ANGLE_30_45("30–45°", BoulderTagCategory.TYPE),
    ANGLE_45_60("45–60°", BoulderTagCategory.TYPE),
    ANGLE_OVER_60(">60°", BoulderTagCategory.TYPE),

    // Style
    TECHNICAL("technical", BoulderTagCategory.STYLE),
    POWERFUL("powerful", BoulderTagCategory.STYLE),
    REACHY("reachy", BoulderTagCategory.STYLE),
    FOOTWORK("footwork", BoulderTagCategory.STYLE),
    STATIC("static", BoulderTagCategory.STYLE),
    DYNAMIC("dynamic", BoulderTagCategory.STYLE),
    DYNO("dyno", BoulderTagCategory.STYLE),
    FLEXIBILITY("flexibility", BoulderTagCategory.STYLE),
    TRAVERSE("traverse", BoulderTagCategory.STYLE),
    MANTLE("mantle", BoulderTagCategory.STYLE),
    COMPRESSION("compression", BoulderTagCategory.STYLE),
    EXPANSION("expansion", BoulderTagCategory.STYLE),

    // Holds
    CRIMPS("crimps", BoulderTagCategory.HOLDS),
    SLOPERS("slopers", BoulderTagCategory.HOLDS),
    JUGS("jugs", BoulderTagCategory.HOLDS),
    POCKETS("pockets", BoulderTagCategory.HOLDS),
    PINCHES("pinches", BoulderTagCategory.HOLDS),
    LEDGES("ledges", BoulderTagCategory.HOLDS),
    VOLUMES("volumes", BoulderTagCategory.HOLDS),
    DUAL_TEXTURE("dual texture", BoulderTagCategory.HOLDS);

    fun toBoulderTag(): BoulderTag.Predefined = BoulderTag.Predefined(this)

    companion object {
        fun byCategory(category: BoulderTagCategory): List<PredefinedBoulderTag> =
            entries.filter { it.category == category }

        fun fromLabel(label: String): PredefinedBoulderTag? =
            entries.firstOrNull { it.label.equals(label.trim(), ignoreCase = true) }

        fun fromKey(key: String): PredefinedBoulderTag? =
            entries.firstOrNull { it.name.equals(key.trim(), ignoreCase = true) }
    }
}

// Silnie typowany model tagu trasy boulderowej: predefiniowany z katalogu lub własny użytkownika
sealed interface BoulderTag {
    val label: String
    val category: BoulderTagCategory

    // Stabilny klucz pod zapis w Room / JSON (np. "predefined:CRIMPS" albo "custom:heel hook")
    val storageKey: String

    // Porównanie logiczne bez uwzględniania wielkości liter w tagach własnych
    fun matches(other: BoulderTag): Boolean = when {
        this is Predefined && other is Predefined -> this.tag == other.tag
        else -> this.label.equals(other.label, ignoreCase = true)
    }

    data class Predefined(val tag: PredefinedBoulderTag) : BoulderTag {
        override val label: String get() = tag.label
        override val category: BoulderTagCategory get() = tag.category
        override val storageKey: String get() = "$PREDEFINED_PREFIX${tag.name}"
    }

    data class Custom(override val label: String) : BoulderTag {
        override val category: BoulderTagCategory get() = BoulderTagCategory.CUSTOM
        override val storageKey: String get() = "$CUSTOM_PREFIX$label"
    }

    companion object {
        private const val PREDEFINED_PREFIX = "predefined:"
        private const val CUSTOM_PREFIX = "custom:"

        // Tworzy tag z tekstu użytkownika: dopasowuje do predefiniowanego lub tworzy Custom
        fun fromInput(raw: String): BoulderTag? {
            val cleaned = raw.trim()
            if (cleaned.isEmpty()) return null
            val predefined = PredefinedBoulderTag.fromLabel(cleaned)
            return if (predefined != null) Predefined(predefined) else Custom(cleaned)
        }

        // Odtwarza tag z klucza zapisanego w bazie danych / JSON
        fun fromStorageKey(key: String): BoulderTag? {
            val trimmed = key.trim()
            if (trimmed.isEmpty()) return null
            return when {
                trimmed.startsWith(PREDEFINED_PREFIX) -> {
                    val enumName = trimmed.removePrefix(PREDEFINED_PREFIX)
                    PredefinedBoulderTag.fromKey(enumName)?.let { Predefined(it) }
                }

                trimmed.startsWith(CUSTOM_PREFIX) -> {
                    val label = trimmed.removePrefix(CUSTOM_PREFIX).trim()
                    if (label.isNotEmpty()) Custom(label) else null
                }

                else -> fromInput(trimmed)
            }
        }
    }
}
