package cn.mindsoul.pico.aquarium.ui.game.components
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.*
import cn.mindsoul.pico.aquarium.domain.model.*
import cn.mindsoul.pico.aquarium.data.repository.MarineCommunity
import kotlinx.coroutines.delay

@Composable fun MarineCommunityPanel(close:()->Unit){
 val revision by MarineCommunity.revision.collectAsStateWithLifecycle()
 var period by rememberSaveable{mutableStateOf(RankingPeriod.DAY)}
 var wall by rememberSaveable{mutableStateOf(false)}
 var draft by rememberSaveable{mutableStateOf("")}
 var message by rememberSaveable{mutableStateOf("")}
 var today by remember{mutableStateOf(MarineCommunity.today())}
 LaunchedEffect(Unit){while(true){today=MarineCommunity.today();delay(1000)}}
 val records=remember(revision){MarineCommunity.records()}
 val ranks=remember(records,today,period){MarineRanking.rank(records,today,period)}
 val wishes=remember(revision){MarineCommunity.wishes()}
 Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
 Text(if(wall)"心愿墙"else"品类喜爱排行榜",style=PicoTheme.typography.headlineMedium,modifier=Modifier.weight(1f))
 Button(onClick={wall=!wall;message=""}){Text(if(wall)"返回喜爱榜"else"心愿墙")}
 Button(onClick=close){Text("收起")}
 }
 Text("本机数据 · 未联网 · 北京时间每日更新",style=PicoTheme.typography.bodySmall,color=PicoTheme.colorScheme.labelSecondary)
 if(!wall){
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){RankingPeriod.entries.forEach{p->Button(onClick={period=p},modifier=Modifier.weight(1f)){Text((if(period==p)"✓ "else"")+p.title)}}}
 Text("${MarineRanking.start(today,period)} — $today · 已更新",style=PicoTheme.typography.bodySmall)
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
 if(ranks.isEmpty())Text("还没有选中记录。选择喜欢的品类或海洋生物，建立你的喜爱榜。")
 ranks.forEachIndexed{i,row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Text("${i+1}",style=PicoTheme.typography.titleLarge)
 Text(row.name,modifier=Modifier.weight(1f),style=PicoTheme.typography.titleMedium)
 Text("${row.count} 次选中",style=PicoTheme.typography.bodyMedium)
 }}
 }
 Text("切换选中计1次；连续操作同一只不重复。周榜从周一开始，月榜从每月1日开始。",style=PicoTheme.typography.bodySmall,color=PicoTheme.colorScheme.labelSecondary)
 }else{
 TextField(value=draft,onValueChange={draft=it.take(200);message=""},placeholder={Text("想要什么海洋生物？例如：海马、蝠鲼…")},modifier=Modifier.fillMaxWidth())
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Button(onClick={val error=MarineCommunity.addWish(draft);if(error.isEmpty()){draft="";message="心愿已保存到本机"}else message=error},enabled=draft.isNotBlank()){Text("发布心愿")}
 Text("${draft.length}/200 · 仅保存在本设备",style=PicoTheme.typography.bodySmall)
 }
 if(message.isNotEmpty())Text(message,style=PicoTheme.typography.bodySmall)
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
 if(wishes.isEmpty())Text("写下你想见到的海洋生物。")
 wishes.forEach{wish->Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Column(Modifier.weight(1f)){Text(wish.text);Text(wish.date,style=PicoTheme.typography.bodySmall,color=PicoTheme.colorScheme.labelSecondary)}
 Button(onClick={MarineCommunity.deleteWish(wish.id)}){Text("删除")}
 }}
 }
 }
 }
}
