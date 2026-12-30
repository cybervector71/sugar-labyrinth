package com.Famdiba1.Huqsoz.domain.usecase

import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.domain.model.StarRating

class ComputeStarsUseCase {
    operator fun invoke(cleared: Boolean, movesLeft: Int, recipeDone: Boolean): StarRating {
        if (!cleared) return StarRating(0, false, false, false)
        val spared = movesLeft >= GameConfig.STAR_MOVE_MARGIN
        val third = spared && recipeDone
        val earned = 1 + (if (spared) 1 else 0) + (if (third) 1 else 0)
        return StarRating(earned, true, spared, recipeDone)
    }
}
