package cn.mindsoul.pico.aquarium.ui.navigation
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.foundation.dsl.*
import com.pico.spatial.ui.design.PicoTheme
import cn.mindsoul.pico.aquarium.ui.game.*
fun gameWindows(scope:SpatialAppScope,vm:GameViewModel)=with(scope){
 DefaultWindowContainer { PicoTheme { GameScreen(vm,"home") } }
 Stage("GameStage") { PicoTheme { GameScreen(vm,"stage") } }
 WindowContainer("Devices",form=Form.Planar,defaultSize=WindowContainerSize(480.dp,720.dp),
 placement={containers.firstOrNull{it.id=="GameHome"}?.let{Placement.left(it,120.dp)}?:Placement.none()}){PicoTheme{GameScreen(vm,"devices")}}
 WindowContainer("EEG",form=Form.Planar,defaultSize=WindowContainerSize(480.dp,680.dp),
 placement={containers.firstOrNull{it.id=="GameHome"}?.let{Placement.right(it,120.dp)}?:Placement.none()}){PicoTheme{GameScreen(vm,"eeg")}}
 WindowContainer("MarineCommunity",form=Form.Planar,defaultSize=WindowContainerSize(600.dp,480.dp),
 placement={containers.firstOrNull{it.id=="GameHome"}?.let{Placement.top(it,64.dp)}?:Placement.none()}){PicoTheme{GameScreen(vm,"community")}}
 WindowContainer("MarineMedia",form=Form.Planar,defaultSize=WindowContainerSize(600.dp,440.dp),
 placement={containers.firstOrNull{it.id=="GameHome"}?.let{Placement.bottom(it,48.dp)}?:Placement.none()}){PicoTheme{GameScreen(vm,"media")}}
 WindowContainer("Controls",form=Form.Planar,defaultSize=WindowContainerSize(360.dp,340.dp),
 placement={containers.firstOrNull{it.id=="GameHome"}?.let{Placement.bottom(it,80.dp)}?:Placement.none()}){PicoTheme{GameScreen(vm,"controls")}}
}
