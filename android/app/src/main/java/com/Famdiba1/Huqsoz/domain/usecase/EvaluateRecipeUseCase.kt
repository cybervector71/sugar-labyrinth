package com.Famdiba1.Huqsoz.domain.usecase

import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.domain.model.BonusRecipe

class EvaluateRecipeUseCase {
    operator fun invoke(
        recipe: BonusRecipe,
        contaminations: Int,
        movesLeft: Int,
        pressure: Int,
        pistachioFirst: Boolean
    ): Boolean = when (recipe) {
        BonusRecipe.PURE_BATCH -> contaminations == 0
        BonusRecipe.COPPER_SAVER -> movesLeft >= GameConfig.RECIPE_SAVER_MOVES
        BonusRecipe.PISTACHIO_FIRST -> pistachioFirst
        BonusRecipe.LOW_PRESSURE -> pressure <= GameConfig.RECIPE_LOW_PRESSURE
    }
}
