package com.Famdiba1.Huqsoz.core.di

import android.content.Context
import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.data.local.FactoryPreferences
import com.Famdiba1.Huqsoz.data.local.OutcomeCache
import com.Famdiba1.Huqsoz.data.repository.ProgressRepositoryImpl
import com.Famdiba1.Huqsoz.data.repository.SettingsRepositoryImpl
import com.Famdiba1.Huqsoz.data.sample.FallbackBoards
import com.Famdiba1.Huqsoz.data.sample.SampleData
import com.Famdiba1.Huqsoz.domain.model.ChapterSpec
import com.Famdiba1.Huqsoz.domain.repository.ProgressRepository
import com.Famdiba1.Huqsoz.domain.repository.SettingsRepository
import com.Famdiba1.Huqsoz.domain.usecase.ApplyPourUseCase
import com.Famdiba1.Huqsoz.domain.usecase.ComputeStarsUseCase
import com.Famdiba1.Huqsoz.domain.usecase.EvaluateRecipeUseCase
import com.Famdiba1.Huqsoz.domain.usecase.GenerateBoardUseCase
import com.Famdiba1.Huqsoz.domain.usecase.PurgeUseCase
import com.Famdiba1.Huqsoz.domain.usecase.ResolveFlowUseCase
import com.Famdiba1.Huqsoz.domain.usecase.RotateTileUseCase
import com.Famdiba1.Huqsoz.domain.usecase.ToggleConveyorUseCase
import com.Famdiba1.Huqsoz.domain.usecase.UnlockProgressUseCase

object ServiceLocator {

    private var preferences: FactoryPreferences? = null

    val outcomeCache: OutcomeCache = OutcomeCache()

    val chapters: List<ChapterSpec> = SampleData.chapters

    val resolveFlow: ResolveFlowUseCase = ResolveFlowUseCase()
    val applyPour: ApplyPourUseCase = ApplyPourUseCase(resolveFlow)
    val rotateTile: RotateTileUseCase = RotateTileUseCase()
    val toggleConveyor: ToggleConveyorUseCase = ToggleConveyorUseCase()
    val purge: PurgeUseCase = PurgeUseCase()
    val evaluateRecipe: EvaluateRecipeUseCase = EvaluateRecipeUseCase()
    val computeStars: ComputeStarsUseCase = ComputeStarsUseCase()
    val unlockProgress: UnlockProgressUseCase = UnlockProgressUseCase()

    val generateBoard: GenerateBoardUseCase = GenerateBoardUseCase(
        chapters = chapters,
        resolveFlow = resolveFlow,
        fallback = { spec, slack -> FallbackBoards.board(spec, slack) },
        slotsPerChapter = GameConfig.SLOTS_PER_CHAPTER,
        boardsPerChapter = GameConfig.BOARDS_PER_CHAPTER,
        expertSlack = GameConfig.EXPERT_SLACK,
        maxAttempts = GameConfig.MAX_GENERATION_ATTEMPTS
    )

    fun init(context: Context) {
        if (preferences == null) preferences = FactoryPreferences(context.applicationContext)
    }

    private fun store(): FactoryPreferences = checkNotNull(preferences)

    val progressRepository: ProgressRepository
        get() = ProgressRepositoryImpl(store())

    val settingsRepository: SettingsRepository
        get() = SettingsRepositoryImpl(store())
}
