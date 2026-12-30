package com.Famdiba1.Huqsoz.data.local

import android.content.Context
import android.content.SharedPreferences

class FactoryPreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    var bestScore: Int
        get() = store.getInt(KEY_BEST_SCORE, 0)
        set(value) = store.edit().putInt(KEY_BEST_SCORE, value).apply()

    var boardsCleared: Int
        get() = store.getInt(KEY_BOARDS, 0)
        set(value) = store.edit().putInt(KEY_BOARDS, value).apply()

    var cleanPours: Int
        get() = store.getInt(KEY_CLEAN, 0)
        set(value) = store.edit().putInt(KEY_CLEAN, value).apply()

    var contaminations: Int
        get() = store.getInt(KEY_CONTAMINATIONS, 0)
        set(value) = store.edit().putInt(KEY_CONTAMINATIONS, value).apply()

    var purgesUsed: Int
        get() = store.getInt(KEY_PURGES, 0)
        set(value) = store.edit().putInt(KEY_PURGES, value).apply()

    var bestCombo: Int
        get() = store.getInt(KEY_COMBO, 0)
        set(value) = store.edit().putInt(KEY_COMBO, value).apply()

    var expertCleared: Int
        get() = store.getInt(KEY_EXPERT, 0)
        set(value) = store.edit().putInt(KEY_EXPERT, value).apply()

    var blindShifts: Int
        get() = store.getInt(KEY_BLIND, 0)
        set(value) = store.edit().putInt(KEY_BLIND, value).apply()

    var lastBoardIndex: Int
        get() = store.getInt(KEY_LAST_BOARD, 0)
        set(value) = store.edit().putInt(KEY_LAST_BOARD, value).apply()

    var colourblindPatterns: Boolean
        get() = store.getBoolean(KEY_PATTERNS, false)
        set(value) = store.edit().putBoolean(KEY_PATTERNS, value).apply()

    var dryRunPreview: Boolean
        get() = store.getBoolean(KEY_PREVIEW, true)
        set(value) = store.edit().putBoolean(KEY_PREVIEW, value).apply()

    var expertBudget: Boolean
        get() = store.getBoolean(KEY_EXPERT_BUDGET, false)
        set(value) = store.edit().putBoolean(KEY_EXPERT_BUDGET, value).apply()

    fun stars(): Map<Int, Int> {
        val raw = store.getString(KEY_STARS, "").orEmpty()
        if (raw.isEmpty()) return emptyMap()
        val result = mutableMapOf<Int, Int>()
        for (chunk in raw.split(",")) {
            val parts = chunk.split(":")
            if (parts.size != 2) continue
            val board = parts[0].toIntOrNull() ?: continue
            val count = parts[1].toIntOrNull() ?: continue
            result[board] = count
        }
        return result
    }

    fun writeStars(values: Map<Int, Int>) {
        val raw = values.entries
            .sortedBy { it.key }
            .joinToString(",") { entry -> entry.key.toString() + ":" + entry.value }
        store.edit().putString(KEY_STARS, raw).apply()
    }

    fun wipeProgress() {
        store.edit()
            .remove(KEY_BEST_SCORE)
            .remove(KEY_BOARDS)
            .remove(KEY_CLEAN)
            .remove(KEY_CONTAMINATIONS)
            .remove(KEY_PURGES)
            .remove(KEY_COMBO)
            .remove(KEY_EXPERT)
            .remove(KEY_BLIND)
            .remove(KEY_LAST_BOARD)
            .remove(KEY_STARS)
            .apply()
    }

    private companion object {
        const val STORE_NAME = "sugar_labyrinth_store"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_BOARDS = "boards_cleared"
        const val KEY_CLEAN = "clean_pours"
        const val KEY_CONTAMINATIONS = "contaminations"
        const val KEY_PURGES = "purges_used"
        const val KEY_COMBO = "best_combo"
        const val KEY_EXPERT = "expert_cleared"
        const val KEY_BLIND = "blind_shifts"
        const val KEY_LAST_BOARD = "last_board"
        const val KEY_STARS = "stars_csv"
        const val KEY_PATTERNS = "opt_patterns"
        const val KEY_PREVIEW = "opt_preview"
        const val KEY_EXPERT_BUDGET = "opt_expert_budget"
    }
}
