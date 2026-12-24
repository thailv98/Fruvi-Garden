package com.fruvi.garden.domain.usecase

import com.fruvi.garden.core.gameengine.GameResult
import com.fruvi.garden.domain.repository.GameRecordOutcome
import com.fruvi.garden.domain.repository.ProgressRepository

/**
 * Single entry point for every progress-changing event. It records the event, then updates
 * dependent systems (daily missions, achievements) so rewards stay consistent everywhere.
 */
class ProgressCoordinator(
    private val progress: ProgressRepository,
) {
    suspend fun recordGame(sessionId: String, result: GameResult): GameRecordOutcome =
        progress.recordGame(sessionId, result)
}
