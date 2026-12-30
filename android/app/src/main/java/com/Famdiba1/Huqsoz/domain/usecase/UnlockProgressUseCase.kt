package com.Famdiba1.Huqsoz.domain.usecase

import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.domain.model.ChapterSpec
import com.Famdiba1.Huqsoz.domain.model.ProgressSnapshot

class UnlockProgressUseCase {

    fun chapterUnlocked(chapter: ChapterSpec, snapshot: ProgressSnapshot): Boolean =
        snapshot.totalStars >= chapter.starsToUnlock

    fun boardUnlocked(chapter: ChapterSpec, slot: Int, snapshot: ProgressSnapshot): Boolean {
        if (!chapterUnlocked(chapter, snapshot)) return false
        if (slot < GameConfig.BOARDS_PER_CHAPTER) return true
        val first = chapter.index * GameConfig.SLOTS_PER_CHAPTER
        return (0 until GameConfig.BOARDS_PER_CHAPTER).all { snapshot.cleared(first + it) }
    }

    fun chapterStars(chapter: ChapterSpec, snapshot: ProgressSnapshot): Int {
        val first = chapter.index * GameConfig.SLOTS_PER_CHAPTER
        return (0 until GameConfig.SLOTS_PER_CHAPTER).sumOf { snapshot.starsFor(first + it) }
    }

    fun nextBoard(chapters: List<ChapterSpec>, snapshot: ProgressSnapshot): Int {
        for (chapter in chapters) {
            if (!chapterUnlocked(chapter, snapshot)) continue
            val first = chapter.index * GameConfig.SLOTS_PER_CHAPTER
            for (slot in 0 until GameConfig.SLOTS_PER_CHAPTER) {
                val index = first + slot
                if (boardUnlocked(chapter, slot, snapshot) && !snapshot.cleared(index)) return index
            }
        }
        return snapshot.lastBoardIndex
    }
}
