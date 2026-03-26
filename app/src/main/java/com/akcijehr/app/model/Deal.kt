package com.akcijehr.app.model

data class Deal(
    val id: Int,
    val name: String,
    val category: Category,
    val store: Store,
    val emoji: String,
    val newPrice: Double,
    val oldPrice: Double,
    val validUntil: String
) {
    val discountPercent: Int
        get() = ((1 - newPrice / oldPrice) * 100).toInt()
}

enum class Category(val displayName: String) {
    SVE("Sve"),
    MESO("Meso & riba"),
    MLIJECNI("Mliječni"),
    VOCE("Voće & povrće"),
    PICE("Piće"),
    SLATKISI("Slatkiši"),
    KUCNA("Kućna kemija")
}

enum class Store(
    val displayName: String,
    val colorHex: String,
    val bgColorHex: String
) {
    KONZUM("Konzum", "#E8002C", "#FFE8EC"),
    LIDL("Lidl", "#003087", "#E8EEFF"),
    SPAR("Spar", "#009842", "#E0F7E9"),
    KAUFLAND("Kaufland", "#E3000B", "#FFE8E8"),
    EUROSPIN("Eurospin", "#8B6800", "#FFF8D6")
}
