package com.Famdiba1.Huqsoz.core.ui

import androidx.compose.ui.graphics.Color
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.domain.model.BonusRecipe
import com.Famdiba1.Huqsoz.domain.model.Flavour
import com.Famdiba1.Huqsoz.core.theme.Pistachio
import com.Famdiba1.Huqsoz.core.theme.Raspberry
import com.Famdiba1.Huqsoz.core.theme.Vanilla

fun formatNumber(value: Int): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    val builder = StringBuilder()
    val head = digits.length % 3
    if (head > 0) builder.append(digits.substring(0, head))
    var index = head
    while (index < digits.length) {
        if (builder.isNotEmpty()) builder.append(' ')
        builder.append(digits.substring(index, index + 3))
        index += 3
    }
    return builder.toString()
}

fun flavourColour(flavour: Flavour): Color = when (flavour) {
    Flavour.RASPBERRY -> Raspberry
    Flavour.PISTACHIO -> Pistachio
    Flavour.VANILLA -> Vanilla
}

fun flavourSprite(flavour: Flavour): Int = when (flavour) {
    Flavour.RASPBERRY -> R.drawable.sprite_1
    Flavour.PISTACHIO -> R.drawable.sprite_2
    Flavour.VANILLA -> R.drawable.sprite_3
}

fun flavourLabel(flavour: Flavour): Int = when (flavour) {
    Flavour.RASPBERRY -> R.string.flavour_raspberry
    Flavour.PISTACHIO -> R.string.flavour_pistachio
    Flavour.VANILLA -> R.string.flavour_vanilla
}

fun recipeLabel(recipe: BonusRecipe): Int = when (recipe) {
    BonusRecipe.PURE_BATCH -> R.string.recipe_pure_batch
    BonusRecipe.COPPER_SAVER -> R.string.recipe_copper_saver
    BonusRecipe.PISTACHIO_FIRST -> R.string.recipe_pistachio_first
    BonusRecipe.LOW_PRESSURE -> R.string.recipe_low_pressure
}

fun recipeDescription(recipe: BonusRecipe): Int = when (recipe) {
    BonusRecipe.PURE_BATCH -> R.string.recipe_pure_batch_desc
    BonusRecipe.COPPER_SAVER -> R.string.recipe_copper_saver_desc
    BonusRecipe.PISTACHIO_FIRST -> R.string.recipe_pistachio_first_desc
    BonusRecipe.LOW_PRESSURE -> R.string.recipe_low_pressure_desc
}
