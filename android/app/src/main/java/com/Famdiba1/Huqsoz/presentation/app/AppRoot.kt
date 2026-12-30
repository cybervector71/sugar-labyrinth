package com.Famdiba1.Huqsoz.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Famdiba1.Huqsoz.core.di.AppViewModelFactory
import com.Famdiba1.Huqsoz.core.navigation.Screen
import com.Famdiba1.Huqsoz.core.theme.BackgroundDeep
import com.Famdiba1.Huqsoz.presentation.chapters.ChaptersPanel
import com.Famdiba1.Huqsoz.presentation.game.GameScreen
import com.Famdiba1.Huqsoz.presentation.gameover.GameOverScreen
import com.Famdiba1.Huqsoz.presentation.menu.MenuScreen
import com.Famdiba1.Huqsoz.presentation.rules.RulesPanel
import com.Famdiba1.Huqsoz.presentation.settings.SettingsPanel
import com.Famdiba1.Huqsoz.presentation.splash.SplashScreen
import com.Famdiba1.Huqsoz.presentation.stats.StatsPanel

@Composable
fun AppRoot(
    appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory.factory)
) {
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = screen != Screen.Splash) {
        if (!appViewModel.back()) {
            (context as? Activity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (fadeIn(tween(320)) + scaleIn(tween(320), initialScale = 0.98f))
                    .togetherWith(fadeOut(tween(260)))
            }
        ) { target ->
            when (target) {
                Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.toMenu() }
                )

                Screen.Menu -> MenuScreen(
                    onPlay = { boardIndex -> appViewModel.open(Screen.Game(boardIndex, 0)) },
                    onChapters = { appViewModel.open(Screen.Chapters) },
                    onRules = { appViewModel.open(Screen.Rules) },
                    onStats = { appViewModel.open(Screen.Stats) },
                    onSettings = { appViewModel.open(Screen.Settings) }
                )

                is Screen.Game -> GameScreen(
                    boardIndex = target.boardIndex,
                    attempt = target.attempt,
                    onFinished = { outcomeId -> appViewModel.swap(Screen.Result(outcomeId)) },
                    onMenu = { appViewModel.toMenu() }
                )

                is Screen.Result -> GameOverScreen(
                    outcomeId = target.outcomeId,
                    onPlayAgain = { boardIndex, attempt ->
                        appViewModel.swap(Screen.Game(boardIndex, attempt))
                    },
                    onMenu = { appViewModel.toMenu() },
                    onChapters = { appViewModel.open(Screen.Chapters) }
                )

                Screen.Chapters -> ChaptersPanel(
                    onMenu = { appViewModel.toMenu() },
                    onBoard = { boardIndex -> appViewModel.open(Screen.Game(boardIndex, 0)) }
                )

                Screen.Rules -> RulesPanel(
                    onMenu = { appViewModel.toMenu() }
                )

                Screen.Stats -> StatsPanel(
                    onMenu = { appViewModel.toMenu() }
                )

                Screen.Settings -> SettingsPanel(
                    onMenu = { appViewModel.toMenu() }
                )
            }
        }
    }
}
