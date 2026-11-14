package cn.mindsoul.pico.aquarium.ui.game
import androidx.lifecycle.ViewModel
import cn.mindsoul.pico.aquarium.domain.model.*
import cn.mindsoul.pico.aquarium.domain.usecase.GameUseCase
import kotlinx.coroutines.flow.*
class GameViewModel(initial:GameState,private val rules:GameUseCase):ViewModel(){
 private var lastSelectionKey:String?=null
 private val mutable=MutableStateFlow(GameUiState(initial))
 val state:StateFlow<GameUiState> = mutable.asStateFlow()
 fun onEvent(e:GameEvent)=onUiEvent(GameUiEvent.Action(e))
 fun onUiEvent(e:GameUiEvent){when(e){is GameUiEvent.Action->{val before=mutable.value.game
 val next=rules.reduce(before,e.event)
 val selection=when(val event=e.event){
 is GameEvent.Species->("species:${next.choice}" to MarineSpecies.names[next.choice])
 is GameEvent.Select->next.creatures.firstOrNull{it.id==next.selected}?.let{("creature:${it.id}" to (it.displayName?:MarineSpecies.names[it.species]))}
 else->null
 }
 if(selection!=null){if(selection.first!=lastSelectionKey)cn.mindsoul.pico.aquarium.data.repository.MarineCommunity.select(selection.second);lastSelectionKey=selection.first}
 else if(e.event is GameEvent.Select||e.event is GameEvent.Hide||e.event is GameEvent.Delete||e.event==GameEvent.DeleteSelected)lastSelectionKey=null
 mutable.value=GameUiState(next)}}}
}
