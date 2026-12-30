package com.Famdiba1.Huqsoz.domain.model

enum class OutcomeKind { SHIPPED, OUT_OF_MOVES, BOILER_BLEW }

data class StarRating(
    val earned: Int,
    val clearedBoard: Boolean,
    val sparedMoves: Boolean,
    val recipeDone: Boolean
)

data class BoardOutcome(
    val id: Long,
    val kind: OutcomeKind,
    val boardIndex: Int,
    val attempt: Int,
    val expert: Boolean,
    val score: Int,
    val rating: StarRating,
    val unitsShipped: Int,
    val unitsRequired: Int,
    val cleanPours: Int,
    val contaminations: Int,
    val purges: Int,
    val bestCombo: Int,
    val pressureLeft: Int,
    val movesLeft: Int,
    val recipe: BonusRecipe,
    val recipeDone: Boolean,
    val blindShift: Boolean
) {
    val won: Boolean
        get() = kind == OutcomeKind.SHIPPED
}
