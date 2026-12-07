package cn.mindsoul.pico.aquarium.ui.game.components
import cn.mindsoul.pico.aquarium.i18n.tr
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
 Text(if(wall)tr("心愿墙","Wish Wall")else tr("品类喜爱排行榜","Favorites Ranking"),style=PicoTheme.typography.headlineMedium,modifier=Modifier.weight(1f))
 Button(onClick={wall=!wall;message=""}){Text(if(wall)tr("返回喜爱榜","Back to Ranking")else tr("心愿墙","Wish Wall"))}
 Button(onClick=close){Text(tr("收起","Collapse"))}
 }
 Text(tr("本机数据 · 未联网 · 北京时间每日更新","Local data · Offline · Resets daily (Beijing time)"),style=PicoTheme.typography.bodySmall,color=PicoTheme.colorScheme.labelSecondary)
 if(!wall){
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){RankingPeriod.entries.forEach{p->Button(onClick={period=p},modifier=Modifier.weight(1f)){Text((if(period==p)"✓ "else"")+p.title)}}}
 Text(tr("${MarineRanking.start(today,period)} — $today · 已更新","${MarineRanking.start(today,period)} — $today · Updated"),style=PicoTheme.typography.bodySmall)
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
 if(ranks.isEmpty())Text(tr("还没有选中记录。选择喜欢的品类或海洋生物，建立你的喜爱榜。","No selections yet. Pick species or creatures you like to build your ranking."))
 ranks.forEachIndexed{i,row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Text("${i+1}",style=PicoTheme.typography.titleLarge)
 Text(MarineSpecies.displayName(row.name),modifier=Modifier.weight(1f),style=PicoTheme.typography.titleMedium)
 Text(tr("${row.count} 次选中","${row.count} picks"),style=PicoTheme.typography.bodyMedium)
 }}
 }
 Text(tr("切换选中计1次；连续操作同一只不重复。周榜从周一开始，月榜从每月1日开始。","Each new selection counts once; repeats on the same one don't. Weeks start Monday, months on the 1st."),style=PicoTheme.typography.bodySmall,color=PicoTheme.colorScheme.labelSecondary)
 }else{
 TextField(value=draft,onValueChange={draft=it.take(200);message=""},placeholder={Text(tr("想要什么海洋生物？例如：海马、蝠鲼…","Which sea creature would you like? e.g. seahorse, manta ray…"))},modifier=Modifier.fillMaxWidth())
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Button(onClick={val error=MarineCommunity.addWish(draft);if(error.isEmpty()){draft="";message=tr("心愿已保存到本机","Wish saved on this device")}else message=error},enabled=draft.isNotBlank()){Text(tr("发布心愿","Post Wish"))}
 Text(tr("${draft.length}/200 · 仅保存在本设备","${draft.length}/200 · Saved on this device only"),style=PicoTheme.typography.bodySmall)
 }
 if(message.isNotEmpty())Text(message,style=PicoTheme.typography.bodySmall)
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
 if(wishes.isEmpty())Text(tr("写下你想见到的海洋生物。","Write down a sea creature you'd like to see."))
 wishes.forEach{wish->Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Column(Modifier.weight(1f)){Text(wish.text);Text(wish.date,style=PicoTheme.typography.bodySmall,color=PicoTheme.colorScheme.labelSecondary)}
 Button(onClick={MarineCommunity.deleteWish(wish.id)}){Text(tr("删除","Delete"))}
 }}
 }
 }
 }
}
