package com.Famdiba1.Huqsoz.data.repository

import com.Famdiba1.Huqsoz.data.local.FactoryPreferences
import com.Famdiba1.Huqsoz.domain.model.GameSettings
import com.Famdiba1.Huqsoz.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val preferences: FactoryPreferences
) : SettingsRepository {

    override fun settings(): GameSettings = GameSettings(
        colourblindPatterns = preferences.colourblindPatterns,
        dryRunPreview = preferences.dryRunPreview,
        expertBudget = preferences.expertBudget
    )

    override fun save(settings: GameSettings) {
        preferences.colourblindPatterns = settings.colourblindPatterns
        preferences.dryRunPreview = settings.dryRunPreview
        preferences.expertBudget = settings.expertBudget
    }
}
