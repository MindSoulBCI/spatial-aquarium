package cn.mindsoul.pico.aquarium.ui.game.components
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.*
import cn.mindsoul.pico.aquarium.i18n.AppLang
import cn.mindsoul.pico.aquarium.i18n.setAppLang
@Composable fun LanguageSwitch(modifier:androidx.compose.ui.Modifier=androidx.compose.ui.Modifier){
 val context=LocalContext.current
 Row(modifier,verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
 listOf("system" to "跟随系统 / System","zh" to "中文","en" to "English").forEach{(mode,label)->
 Button(onClick={setAppLang(context,mode)}){Text((if(AppLang.mode==mode)"✓ "else"")+label,style=PicoTheme.typography.bodySmall)}
 }
 }
}
