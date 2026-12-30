package com.Famdiba1.Huqsoz.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.data.local.OutcomeCache
import com.Famdiba1.Huqsoz.domain.model.BoardOutcome
import com.Famdiba1.Huqsoz.domain.model.ChapterSpec
import com.Famdiba1.Huqsoz.domain.model.Flavour
import com.Famdiba1.Huqsoz.domain.model.OutcomeKind
import com.Famdiba1.Huqsoz.domain.model.TileType
import com.Famdiba1.Huqsoz.domain.repository.ProgressRepository
import com.Famdiba1.Huqsoz.domain.repository.SettingsRepository
import com.Famdiba1.Huqsoz.domain.usecase.ApplyPourUseCase
import com.Famdiba1.Huqsoz.domain.usecase.ComputeStarsUseCase
import com.Famdiba1.Huqsoz.domain.usecase.EvaluateRecipeUseCase
import com.Famdiba1.Huqsoz.domain.usecase.GenerateBoardUseCase
import com.Famdiba1.Huqsoz.domain.usecase.PurgeUseCase
import com.Famdiba1.Huqsoz.domain.usecase.ResolveFlowUseCase
import com.Famdiba1.Huqsoz.domain.usecase.RotateTileUseCase
import com.Famdiba1.Huqsoz.domain.usecase.ToggleConveyorUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val generateBoard: GenerateBoardUseCase,
    private val resolveFlow: ResolveFlowUseCase,
    private val applyPour: ApplyPourUseCase,
    private val rotateTile: RotateTileUseCase,
    private val toggleConveyor: ToggleConveyorUseCase,
    private val purgeValve: PurgeUseCase,
    private val evaluateRecipe: EvaluateRecipeUseCase,
    private val computeStars: ComputeStarsUseCase,
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val outcomeCache: OutcomeCache,
    private val chapters: List<ChapterSpec>
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val channel = Channel<GameEvent>(Channel.BUFFERED)
    val events: Flow<GameEvent> = channel.receiveAsFlow()

    private var loadedKey: String = ""
    private var pourJob: Job? = null
    private var currentBoardIndex = 0
    private var currentAttempt = 0
    private var cleanPours = 0
    private var contaminations = 0
    private var purges = 0
    private var bestCombo = 1
    private var completionOrder = mutableListOf<Flavour>()
    private var outcomeCounter = 0L

    fun load(boardIndex: Int, attempt: Int) {
        val key = boardIndex.toString() + ":" + attempt
        if (key == loadedKey) return
        loadedKey = key
        currentBoardIndex = boardIndex
        currentAttempt = attempt
        pourJob?.cancel()
        cleanPours = 0
        contaminations = 0
        purges = 0
        bestCombo = 1
        completionOrder = mutableListOf()
        viewModelScope.launch {
            val settings = settingsRepository.settings()
            val board = generateBoard(boardIndex, attempt, settings.expertBudget)
            progressRepository.rememberBoard(boardIndex)
            val chapter = chapters.getOrNull(board.chapterIndex) ?: chapters.first()
            val flow = resolveFlow(board)
            _state.value = GameUiState(
                board = board,
                flow = flow,
                filled = board.tanks.associate { it.cell to 0 },
                marked = emptySet(),
                movesLeft = board.moveBudget,
                pressure = 0,
                combo = 1,
                score = 0,
                phase = GamePhase.IDLE,
                pourFraction = 0f,
                purgeEnabled = false,
                paused = false,
                chapterNameRes = chapter.nameRes,
                settings = settings
            )
        }
    }

    fun onTileTap(cell: Int) {
        val current = _state.value
        val board = current.board ?: return
        if (current.phase != GamePhase.IDLE || current.paused) return
        val tile = board.tiles.getOrNull(cell) ?: return
        val next = when (tile.type) {
            TileType.PIPE -> rotateTile(board, cell)
            TileType.CONVEYOR -> toggleConveyor(board, cell)
            else -> null
        } ?: return
        val flow = resolveFlow(next)
        val moves = current.movesLeft - 1
        _state.update {
            it.copy(
                board = next,
                flow = flow,
                movesLeft = moves,
                purgeEnabled = purgeValve.available(flow.anyContamination, moves)
            )
        }
        if (moves <= 0) closeRound(OutcomeKind.OUT_OF_MOVES)
    }

    fun onDrop() {
        val current = _state.value
        val board = current.board ?: return
        if (current.phase != GamePhase.IDLE || current.paused || current.movesLeft <= 0) return
        _state.update { it.copy(phase = GamePhase.POURING, pourFraction = 0f) }
        pourJob?.cancel()
        pourJob = viewModelScope.launch {
            val steps = 18
            for (step in 1..steps) {
                delay((GameConfig.POUR_MS / steps).toLong())
                val fraction = step.toFloat() / steps.toFloat()
                _state.update { it.copy(pourFraction = fraction) }
            }
            val snapshot = _state.value
            val result = applyPour(board, snapshot.filled, snapshot.combo)
            val filled = snapshot.filled.toMutableMap()
            for (tankCell in result.deliveredTanks) {
                filled[tankCell] = (filled[tankCell] ?: 0) + 1
            }
            for (tank in board.tanks) {
                val level = filled[tank.cell] ?: 0
                if (level >= tank.quota && tank.flavour !in completionOrder) {
                    completionOrder.add(tank.flavour)
                }
            }
            val pressure = (snapshot.pressure + result.pressureGain).coerceAtMost(board.pressureMax)
            val moves = snapshot.movesLeft - 1
            if (result.badTanks == 0 && result.units > 0) cleanPours++
            contaminations += result.badTanks
            if (result.combo > bestCombo) bestCombo = result.combo
            val flow = resolveFlow(board)
            _state.update {
                it.copy(
                    filled = filled,
                    marked = result.contaminatedCells,
                    flow = flow,
                    pressure = pressure,
                    movesLeft = moves,
                    combo = result.combo,
                    score = it.score + result.scoreGain,
                    pourFraction = 0f,
                    phase = GamePhase.IDLE,
                    purgeEnabled = purgeValve.available(flow.anyContamination, moves)
                )
            }
            val after = _state.value
            when {
                after.planComplete -> closeRound(OutcomeKind.SHIPPED)
                pressure >= board.pressureMax -> closeRound(OutcomeKind.BOILER_BLEW)
                moves <= 0 -> closeRound(OutcomeKind.OUT_OF_MOVES)
            }
        }
    }

    fun onPurge() {
        val current = _state.value
        if (current.phase != GamePhase.IDLE || current.paused) return
        if (!current.purgeEnabled) return
        val outcome = purgeValve(current.pressure, current.movesLeft)
        purges++
        _state.update {
            it.copy(
                pressure = outcome.pressure,
                movesLeft = outcome.movesLeft,
                combo = outcome.combo,
                marked = emptySet(),
                purgeEnabled = purgeValve.available(it.flow.anyContamination, outcome.movesLeft)
            )
        }
        if (outcome.movesLeft <= 0) closeRound(OutcomeKind.OUT_OF_MOVES)
    }

    fun setPaused(value: Boolean) {
        _state.update { it.copy(paused = value) }
    }

    fun pause() {
        pourJob?.cancel()
        pourJob = null
    }

    private fun closeRound(kind: OutcomeKind) {
        val current = _state.value
        val board = current.board ?: return
        if (current.phase == GamePhase.FINISHED) return
        _state.update { it.copy(phase = GamePhase.FINISHED) }
        viewModelScope.launch {
            delay(GameConfig.RESULT_DELAY_MS)
            val won = kind == OutcomeKind.SHIPPED
            val movesLeft = current.movesLeft.coerceAtLeast(0)
            val pistachioFirst = completionOrder.firstOrNull() == Flavour.PISTACHIO
            val recipeDone = won && evaluateRecipe(
                board.recipe,
                contaminations,
                movesLeft,
                current.pressure,
                pistachioFirst
            )
            val rating = computeStars(won, movesLeft, recipeDone)
            var total = current.score
            if (won) {
                if (recipeDone) total += GameConfig.RECIPE_BONUS
                total += movesLeft * GameConfig.POINTS_PER_SPARE_MOVE
                total += (board.pressureMax - current.pressure).coerceAtLeast(0) *
                    GameConfig.POINTS_PER_SPARE_PRESSURE
            }
            outcomeCounter++
            val outcome = BoardOutcome(
                id = System.currentTimeMillis() + outcomeCounter,
                kind = kind,
                boardIndex = currentBoardIndex,
                attempt = currentAttempt,
                expert = board.expert,
                score = total,
                rating = rating,
                unitsShipped = current.filled.values.sum(),
                unitsRequired = board.totalUnits,
                cleanPours = cleanPours,
                contaminations = contaminations,
                purges = purges,
                bestCombo = bestCombo,
                pressureLeft = (board.pressureMax - current.pressure).coerceAtLeast(0),
                movesLeft = movesLeft,
                recipe = board.recipe,
                recipeDone = recipeDone,
                blindShift = !current.settings.dryRunPreview
            )
            progressRepository.record(outcome)
            outcomeCache.put(outcome)
            loadedKey = ""
            channel.send(GameEvent.Finished(outcome.id))
        }
    }
}
