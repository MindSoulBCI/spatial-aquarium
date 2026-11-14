package cn.mindsoul.pico.aquarium
import cn.mindsoul.pico.aquarium.ui.navigation.gameWindows
import cn.mindsoul.pico.aquarium.ui.game.GameViewModelFactory
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
fun mainApp(scope:SpatialAppScope){gameWindows(scope,GameViewModelFactory().create())}
