package com.Famdiba1.Huqsoz.domain.repository

import com.Famdiba1.Huqsoz.domain.model.BoardOutcome
import com.Famdiba1.Huqsoz.domain.model.ProgressSnapshot

interface ProgressRepository {
    fun snapshot(): ProgressSnapshot
    fun record(outcome: BoardOutcome)
    fun rememberBoard(boardIndex: Int)
    fun clear()
}
