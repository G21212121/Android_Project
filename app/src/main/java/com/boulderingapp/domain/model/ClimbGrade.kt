package com.boulderingapp.domain.model

// Wspólna skala stopni trudności (skala Fontainebleau)
// współdzielona między ekranami treningu i ProfileScreen

enum class ClimbGrade(val label: String) {
    UNKNOWN("?"),
    G1("1"),
    G2("2"),
    G3("3"),
    G4A("4A"),
    G4B("4B"),
    G4C("4C"),
    G5A("5A"),
    G5A_PLUS("5A+"),
    G5B("5B"),
    G5B_PLUS("5B+"),
    G5C("5C"),
    G5C_PLUS("5C+"),
    G6A("6A"),
    G6A_PLUS("6A+"),
    G6B("6B"),
    G6B_PLUS("6B+"),
    G6C("6C"),
    G6C_PLUS("6C+"),
    G7A("7A"),
    G7A_PLUS("7A+"),
    G7B("7B"),
    G7B_PLUS("7B+"),
    G7C("7C"),
    G7C_PLUS("7C+"),
    G8A("8A"),
    G8A_PLUS("8A+"),
    G8B("8B"),
    G8B_PLUS("8B+"),
    G8C("8C"),
    G8C_PLUS("8C+"),
    G9A("9A");

    companion object {
        fun fromLabel(label: String): ClimbGrade? =
            entries.firstOrNull { it.label.equals(label.trim(), ignoreCase = true) }
    }
}