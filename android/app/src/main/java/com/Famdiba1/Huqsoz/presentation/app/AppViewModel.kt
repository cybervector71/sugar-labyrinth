package com.Famdiba1.Huqsoz.presentation.app

import androidx.lifecycle.ViewModel
import com.Famdiba1.Huqsoz.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val history = ArrayDeque<Screen>()

    fun open(target: Screen) {
        val current = _screen.value
        if (current != Screen.Splash) history.addLast(current)
        _screen.value = target
    }

    fun swap(target: Screen) {
        _screen.value = target
    }

    fun toMenu() {
        history.clear()
        _screen.value = Screen.Menu
    }

    fun back(): Boolean {
        val previous = history.removeLastOrNull() ?: return false
        _screen.value = previous
        return true
    }
}
