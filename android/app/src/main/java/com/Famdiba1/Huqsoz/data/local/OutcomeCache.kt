package com.Famdiba1.Huqsoz.data.local

import com.Famdiba1.Huqsoz.domain.model.BoardOutcome

class OutcomeCache {

    private val entries = LinkedHashMap<Long, BoardOutcome>()

    fun put(outcome: BoardOutcome) {
        entries[outcome.id] = outcome
        while (entries.size > 8) {
            val oldest = entries.keys.firstOrNull() ?: break
            entries.remove(oldest)
        }
    }

    fun get(id: Long): BoardOutcome? = entries[id]
}
