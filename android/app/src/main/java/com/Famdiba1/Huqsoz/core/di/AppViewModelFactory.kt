package com.Famdiba1.Huqsoz.core.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.Famdiba1.Huqsoz.presentation.app.AppViewModel
import com.Famdiba1.Huqsoz.presentation.chapters.ChaptersViewModel
import com.Famdiba1.Huqsoz.presentation.game.GameViewModel
import com.Famdiba1.Huqsoz.presentation.gameover.GameOverViewModel
import com.Famdiba1.Huqsoz.presentation.menu.MenuViewModel
import com.Famdiba1.Huqsoz.presentation.settings.SettingsViewModel
import com.Famdiba1.Huqsoz.presentation.splash.SplashViewModel
import com.Famdiba1.Huqsoz.presentation.stats.StatsViewModel

object AppViewModelFactory {

    val factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { AppViewModel() }
        initializer { SplashViewModel() }
        initializer {
            MenuViewModel(
                progressRepository = ServiceLocator.progressRepository,
                unlockProgress = ServiceLocator.unlockProgress,
                chapters = ServiceLocator.chapters
            )
        }
        initializer {
            GameViewModel(
                generateBoard = ServiceLocator.generateBoard,
                resolveFlow = ServiceLocator.resolveFlow,
                applyPour = ServiceLocator.applyPour,
                rotateTile = ServiceLocator.rotateTile,
                toggleConveyor = ServiceLocator.toggleConveyor,
                purgeValve = ServiceLocator.purge,
                evaluateRecipe = ServiceLocator.evaluateRecipe,
                computeStars = ServiceLocator.computeStars,
                progressRepository = ServiceLocator.progressRepository,
                settingsRepository = ServiceLocator.settingsRepository,
                outcomeCache = ServiceLocator.outcomeCache,
                chapters = ServiceLocator.chapters
            )
        }
        initializer {
            GameOverViewModel(
                outcomeCache = ServiceLocator.outcomeCache,
                progressRepository = ServiceLocator.progressRepository,
                chapters = ServiceLocator.chapters
            )
        }
        initializer {
            ChaptersViewModel(
                progressRepository = ServiceLocator.progressRepository,
                unlockProgress = ServiceLocator.unlockProgress,
                chapters = ServiceLocator.chapters
            )
        }
        initializer { StatsViewModel(ServiceLocator.progressRepository) }
        initializer {
            SettingsViewModel(
                settingsRepository = ServiceLocator.settingsRepository,
                progressRepository = ServiceLocator.progressRepository
            )
        }
    }
}
