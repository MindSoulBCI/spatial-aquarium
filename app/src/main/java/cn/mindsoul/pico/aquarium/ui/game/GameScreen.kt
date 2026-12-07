package cn.mindsoul.pico.aquarium.ui.game
import cn.mindsoul.pico.aquarium.i18n.tr
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cn.mindsoul.pico.aquarium.ui.account.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import cn.mindsoul.pico.aquarium.domain.model.*
import cn.mindsoul.pico.aquarium.ui.game.components.*
import com.pico.spatial.ui.platform.containers.*
import kotlinx.coroutines.*

@Composable fun GameScreen(shared:GameViewModel,surface:String){
 val vm:GameViewModel=viewModel(factory = GameViewModelFactory(shared))
 val snapshot by vm.state.collectAsStateWithLifecycle()
 val state=snapshot.game
 val nav=LocalSpatialNavigator.current
 val scope=rememberCoroutineScope()
 val lifecycle=LocalLifecycleOwner.current.lifecycle
 var active by remember{mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))}
 DisposableEffect(lifecycle){val observer=LifecycleEventObserver{_,_->active=lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)};lifecycle.addObserver(observer);onDispose{lifecycle.removeObserver(observer)}}
 val ticker=(surface=="home"&&!state.immersive)||(surface=="stage"&&state.immersive)
 LaunchedEffect(active,ticker){if(active&&ticker)while(isActive){delay(100);vm.onEvent(GameEvent.Tick(.1f))}}
 val enter:()->Unit={scope.launch{when(val result=nav.openStage("GameStage",StageStyle.Mixed)){
  OpenStageResult.Allowed->{nav.closeWindowContainer("MarineCommunity","community");nav.closeWindowContainer("MarineMedia","media");nav.closeWindowContainer("Devices","devices");nav.closeWindowContainer("EEG","eeg");vm.onEvent(GameEvent.Immersive(true));nav.openWindowContainer("Controls","controls")}
  OpenStageResult.NotAllowed->vm.onEvent(GameEvent.Message(tr("系统暂不允许进入空间体验","The system does not allow immersive mode right now")))
  is OpenStageResult.Error->vm.onEvent(GameEvent.Message(tr("打开失败：${result.reason}","Failed to open: ${result.reason}")))
 }}}
 val exit:()->Unit={scope.launch{nav.restoreWindowContainer("GameHome");nav.closeStage();nav.closeWindowContainer("Controls","controls");vm.onEvent(GameEvent.Immersive(false))}}
 val brain:()->Unit={nav.openWindowContainer("Devices","devices");nav.openWindowContainer("EEG","eeg")}
 val media:()->Unit={nav.openWindowContainer("MarineMedia","media")}
 val community:()->Unit={nav.openWindowContainer("MarineCommunity","community")}
 when(surface){
 "home"->{
 val account=rememberAccount();val user by account.user.collectAsStateWithLifecycle()
 LaunchedEffect(user){nav.closeWindowContainer("Devices","devices");nav.closeWindowContainer("EEG","eeg");if(user!=null){media();community()}else{nav.closeWindowContainer("MarineMedia","media");nav.closeWindowContainer("MarineCommunity","community")}}
 if(user==null)AccountGate(account)else GameContent(state,vm::onEvent,enter,brain,media,community)
 }
 "stage"->{DisposableEffect(Unit){onDispose{vm.onEvent(GameEvent.Immersive(false))}};GameScene(state,vm::onEvent,true,onReady={nav.minimizeWindowContainer("GameHome")})}
 "controls"->CompactControls(state,vm::onEvent,exit,brain,media)
 "community"->MarineCommunityPanel{nav.closeWindowContainer("MarineCommunity","community")}
 "media"->MarineMediaPanel(state,vm::onEvent){nav.closeWindowContainer("MarineMedia","media")}
 "devices"->DevicePanel(state,vm::onEvent)
 "eeg"->EegPanel(state,vm::onEvent)
 }
 if(surface=="home")GameAudio(state,active)
}

@Composable private fun viewModel(factory:GameViewModelFactory):GameViewModel {
 val store=remember{ViewModelStore()}
 DisposableEffect(store){onDispose{store.clear()}}
 return remember(store){ViewModelProvider(store,factory)[GameViewModel::class.java]}
}
