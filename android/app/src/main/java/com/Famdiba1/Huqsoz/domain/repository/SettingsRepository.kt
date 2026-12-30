package com.Famdiba1.Huqsoz.domain.repository

import com.Famdiba1.Huqsoz.domain.model.GameSettings

interface SettingsRepository {
    fun settings(): GameSettings
    fun save(settings: GameSettings)
}
