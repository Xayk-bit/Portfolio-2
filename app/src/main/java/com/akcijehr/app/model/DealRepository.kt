package com.akcijehr.app.model

object DealRepository {

    fun getAllDeals(): List<Deal> = listOf(
        Deal(1,  "Juneći mljeveno meso 500g", Category.MESO,     Store.KONZUM,   "🥩", 2.12, 3.05, "18.03."),
        Deal(2,  "Gouda sir narezani 200g",   Category.MLIJECNI, Store.LIDL,     "🧀", 1.13, 1.72, "16.03."),
        Deal(3,  "Jagode 500g",               Category.VOCE,     Store.SPAR,     "🍓", 1.33, 1.99, "15.03."),
        Deal(4,  "Coca-Cola 1.5L",            Category.PICE,     Store.KAUFLAND, "🥤", 0.93, 1.33, "19.03."),
        Deal(5,  "Ledo sladoled Magnum",      Category.SLATKISI, Store.KONZUM,   "🍦", 1.72, 2.65, "20.03."),
        Deal(6,  "Ariel gel za pranje 2L",    Category.KUCNA,    Store.LIDL,     "🧺", 3.32, 5.31, "16.03."),
        Deal(7,  "Piletina batak 1kg",        Category.MESO,     Store.EUROSPIN, "🍗", 2.52, 3.71, "17.03."),
        Deal(8,  "Mladi krumpir 1kg",         Category.VOCE,     Store.SPAR,     "🥔", 0.53, 0.86, "15.03."),
        Deal(9,  "Vindija jogurt 180g",       Category.MLIJECNI, Store.KAUFLAND, "🥛", 0.33, 0.53, "18.03."),
        Deal(10, "Heineken 6-pack 0.33L",     Category.PICE,     Store.KONZUM,   "🍺", 3.98, 5.97, "22.03."),
        Deal(11, "Milka čokolada 300g",       Category.SLATKISI, Store.LIDL,     "🍫", 1.46, 2.39, "16.03."),
        Deal(12, "Domestos 750ml",            Category.KUCNA,    Store.EUROSPIN, "🫧", 1.06, 1.79, "20.03."),
        Deal(13, "Losos filet 300g",          Category.MESO,     Store.SPAR,     "🐟", 4.64, 7.30, "14.03."),
        Deal(14, "Maslac Lura 250g",          Category.MLIJECNI, Store.KAUFLAND, "🧈", 1.33, 1.99, "19.03."),
        Deal(15, "Banana 1kg",                Category.VOCE,     Store.LIDL,     "🍌", 0.60, 0.93, "16.03."),
        Deal(16, "Pepsi Cola 2L",             Category.PICE,     Store.EUROSPIN, "🧃", 0.73, 1.19, "18.03."),
        Deal(17, "Svinjetina but 1kg",        Category.MESO,     Store.KAUFLAND, "🥓", 3.32, 5.04, "21.03."),
        Deal(18, "Ementalski sir 400g",       Category.MLIJECNI, Store.KONZUM,   "🧀", 1.86, 2.92, "17.03."),
        Deal(19, "Rajčica cherry 250g",       Category.VOCE,     Store.SPAR,     "🍅", 0.80, 1.19, "15.03."),
        Deal(20, "Cedevita naranča 200g",     Category.PICE,     Store.LIDL,     "🍊", 1.59, 2.39, "16.03.")
    )

    fun filterDeals(
        deals: List<Deal> = getAllDeals(),
        category: Category? = null,
        store: Store? = null,
        searchQuery: String = ""
    ): List<Deal> {
        return deals.filter { deal ->
            val matchCategory = category == null || category == Category.SVE || deal.category == category
            val matchStore = store == null || deal.store == store
            val matchSearch = searchQuery.isBlank() ||
                deal.name.contains(searchQuery, ignoreCase = true) ||
                deal.store.displayName.contains(searchQuery, ignoreCase = true)
            matchCategory && matchStore && matchSearch
        }
    }
}
