package cn.mindsoul.pico.aquarium.ui.game.components
import cn.mindsoul.pico.aquarium.i18n.tr
import androidx.compose.runtime.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.*
import cn.mindsoul.pico.aquarium.R
import cn.mindsoul.pico.aquarium.domain.model.*
private object AquariumColors {
 // design-style: fixed-figma-color 用户要求不同物种按钮有独立颜色；均配深色文字
 val Species=listOf(Color(0xFFD6EBFA),Color(0xFFE2DCF6),Color(0xFFD5F1EF),Color(0xFFF8DDD0),Color(0xFFCBDCEE)) // design-style: fixed-figma-color 用户物种分类按钮浅色调色板
 val SpatialAction=Color(0xFF6750A4) // design-style: fixed-figma-color 用户界面规范v1.0 沉浸与脑机入口
}
@Composable fun GameContent(s:GameState,event:(GameEvent)->Unit,enter:()->Unit,brain:()->Unit,media:()->Unit,community:()->Unit){
 val selected=s.creatures.firstOrNull{it.id==s.selected}
 Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)){
 Image(painterResource(R.drawable.ic_aquarium_brand),tr("空间水族馆","Spatial Aquarium"),Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)))
 Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
 Text(tr("空间水族馆","Spatial Aquarium"),style=PicoTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
 Text(tr("把海洋带到身边","Bring the ocean close"),style=PicoTheme.typography.bodyMedium,color=PicoTheme.colorScheme.labelSecondary)
 }
 Button(onClick=enter,colors=ButtonDefaults.buttonColors(AquariumColors.SpatialAction,Color.White)){Text(tr("沉浸海洋","Immersive Ocean"))}
 Button(onClick=brain,colors=ButtonDefaults.buttonColors(AquariumColors.SpatialAction,Color.White)){Text(tr("脑机接口模拟体验","BCI Demo"))}
 }
 Text(selected?.label()?:MarineSpecies.label(s.choice),modifier=Modifier.align(Alignment.CenterHorizontally),fontSize=30.sp,fontWeight=FontWeight.SemiBold)
 GameScene(s,event,false,Modifier.fillMaxWidth().weight(1f))
 Text(tr("${s.creatures.size-s.hidden.size} 只展示 · ${s.hidden.size} 只隐藏 · 自由游动","${s.creatures.size-s.hidden.size} shown · ${s.hidden.size} hidden · Free swimming")+(selected?.let{tr(" · 已选中 #${it.id+1}"," · Selected #${it.id+1}")}?:tr(" · 点击生物选中"," · Tap a creature to select")),style=PicoTheme.typography.bodyMedium)
 if(s.message.isNotEmpty())Text(s.message,style=PicoTheme.typography.bodySmall)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
 MarineSpecies.names.indices.forEach{i->Button(onClick={event(GameEvent.Species(i))},modifier=Modifier.weight(1f),colors=ButtonDefaults.buttonColors(AquariumColors.Species[i],PicoTheme.colorScheme.labelPrimary)){Text((if(s.choice==i)"✓ "else"")+MarineSpecies.label(i))}}
 }
 GameActions(s,event,media)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){Button(onClick=community){Text(tr("喜爱榜 / 心愿墙","Favorites / Wishes"))}
 Text(tr("选中后可隐藏或删除 · 默认自由游动","Select to hide or delete · Free swimming"),style=PicoTheme.typography.bodySmall,modifier=Modifier.weight(1f))
 LanguageSwitch()
 }
 Text(tr("拖动 · 双手缩放旋转 · 悬停高亮 · 模拟测试数据，非真实脑电采集","Drag · Two-hand scale & rotate · Hover highlight · Simulated data, not real EEG"),style=PicoTheme.typography.bodySmall)
 MindSoulSupport()
 }
}
@Composable fun GameActions(s:GameState,e:(GameEvent)->Unit,media:()->Unit){
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
 Button(onClick={e(GameEvent.Add)},enabled=s.creatures.size<12){Text(tr("添加${MarineSpecies.names[s.choice]}","Add ${MarineSpecies.englishNames[s.choice]}"))}
 Button(onClick=media){Text(tr("相机 / 导入 / 已隐藏","Camera / Import / Hidden"))}
 Button(onClick={e(GameEvent.Reset)}){Text(tr("召回到面前","Recall"))}
 if(s.selected!=null)Button(onClick={e(GameEvent.Hide(s.selected))}){Text(tr("隐藏选中","Hide"))}
 if(s.selected!=null)Button(onClick={e(GameEvent.DeleteSelected)}){Text(tr("删除选中","Delete"))}
 if(s.selected!=null)Button(onClick={e(GameEvent.Select(null))}){Text(tr("取消选中","Deselect"))}
 }
}
@Composable fun CompactControls(s:GameState,e:(GameEvent)->Unit,exit:()->Unit,brain:()->Unit,media:()->Unit){
 Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Text(tr("空间水族馆 · 沉浸海洋","Spatial Aquarium · Immersive"),style=PicoTheme.typography.titleMedium)
 Text(tr("单手拖动 · 双手缩放旋转","One-hand drag · Two-hand scale & rotate"),style=PicoTheme.typography.bodySmall)
 Button(onClick=exit,modifier=Modifier.fillMaxWidth()){Text(tr("退出沉浸 · 返回主看板","Exit Immersive · Back to Home"))}
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
 Button(onClick=media,modifier=Modifier.weight(1f)){Text(tr("我的素材 / 已隐藏","My Media / Hidden"))}
 Button(onClick={e(GameEvent.Reset)},modifier=Modifier.weight(1f)){Text(tr("召回到面前","Recall"))}
 }
 Button(onClick=brain,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(AquariumColors.SpatialAction,Color.White)){Text(tr("脑机接口模拟体验","BCI Demo"))}
 Text(tr("模拟数据 · 非真实采集","Simulated data · Not real capture"),style=PicoTheme.typography.bodySmall)
 }
}
