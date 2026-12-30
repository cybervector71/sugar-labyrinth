package com.Famdiba1.Huqsoz.data.sample

import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.domain.model.ChapterSpec
import com.Famdiba1.Huqsoz.domain.model.Flavour

object SampleData {

    val chapters: List<ChapterSpec> = listOf(
        ChapterSpec(
            index = 0,
            nameRes = R.string.chapter_1_name,
            subtitleRes = R.string.chapter_1_sub,
            cols = 5,
            rows = 5,
            flavours = listOf(Flavour.RASPBERRY, Flavour.PISTACHIO),
            minTanks = 2,
            maxTanks = 2,
            maxQuota = 1,
            conveyors = 0,
            tees = 0,
            slack = 6,
            pressureMax = 10,
            starsToUnlock = 0
        ),
        ChapterSpec(
            index = 1,
            nameRes = R.string.chapter_2_name,
            subtitleRes = R.string.chapter_2_sub,
            cols = 5,
            rows = 6,
            flavours = listOf(Flavour.RASPBERRY, Flavour.PISTACHIO),
            minTanks = 2,
            maxTanks = 3,
            maxQuota = 2,
            conveyors = 1,
            tees = 1,
            slack = 5,
            pressureMax = 9,
            starsToUnlock = GameConfig.STARS_FOR_CHAPTER_2
        ),
        ChapterSpec(
            index = 2,
            nameRes = R.string.chapter_3_name,
            subtitleRes = R.string.chapter_3_sub,
            cols = 6,
            rows = 6,
            flavours = listOf(Flavour.RASPBERRY, Flavour.PISTACHIO, Flavour.VANILLA),
            minTanks = 3,
            maxTanks = 3,
            maxQuota = 2,
            conveyors = 2,
            tees = 2,
            slack = 4,
            pressureMax = 8,
            starsToUnlock = GameConfig.STARS_FOR_CHAPTER_3
        ),
        ChapterSpec(
            index = 3,
            nameRes = R.string.chapter_4_name,
            subtitleRes = R.string.chapter_4_sub,
            cols = 6,
            rows = 7,
            flavours = listOf(Flavour.RASPBERRY, Flavour.PISTACHIO, Flavour.VANILLA),
            minTanks = 3,
            maxTanks = 4,
            maxQuota = 3,
            conveyors = 3,
            tees = 2,
            slack = 4,
            pressureMax = 8,
            starsToUnlock = GameConfig.STARS_FOR_CHAPTER_4
        )
    )
}
