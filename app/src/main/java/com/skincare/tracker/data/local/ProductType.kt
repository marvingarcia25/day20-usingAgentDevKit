package com.skincare.tracker.data.local

/** Type of a [Product], used to group it within a routine and to choose its display label/icon. */
enum class ProductType(val displayName: String) {
    CLEANSER("Cleanser"),
    TONER("Toner"),
    SERUM("Serum"),
    TREATMENT("Treatment"),
    MOISTURIZER("Moisturizer"),
    SPF("SPF"),
    OTHER("Other")
}
