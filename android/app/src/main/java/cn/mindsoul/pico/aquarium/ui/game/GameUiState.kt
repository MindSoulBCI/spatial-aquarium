package cn.mindsoul.pico.aquarium.ui.game
import cn.mindsoul.pico.aquarium.domain.model.*
data class GameUiState(val game:GameState)
sealed interface GameUiEvent { data class Action(val event:GameEvent):GameUiEvent }
