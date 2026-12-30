package com.Famdiba1.Huqsoz.domain.model

data class FlowResult(
    val cellFlavours: List<Set<Flavour>>,
    val contaminated: Set<Int>,
    val tankFlavours: Map<Int, Set<Flavour>>
) {
    fun flavoursAt(cell: Int): Set<Flavour> =
        if (cell in cellFlavours.indices) cellFlavours[cell] else emptySet()

    val anyContamination: Boolean
        get() = contaminated.isNotEmpty()
}

data class PourResult(
    val units: Int,
    val badTanks: Int,
    val deliveredTanks: Set<Int>,
    val contaminatedCells: Set<Int>,
    val pressureGain: Int,
    val combo: Int,
    val scoreGain: Int
)

enum class BonusRecipe { PURE_BATCH, COPPER_SAVER, PISTACHIO_FIRST, LOW_PRESSURE }
