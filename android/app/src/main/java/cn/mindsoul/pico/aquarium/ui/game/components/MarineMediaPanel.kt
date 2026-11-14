package cn.mindsoul.pico.aquarium.ui.game.components
import android.content.Intent
import android.graphics.BitmapFactory
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.*
import cn.mindsoul.pico.aquarium.domain.model.*
import cn.mindsoul.pico.aquarium.data.media.MarineMedia
import cn.mindsoul.pico.aquarium.platform.MarineImportActivity
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun Creature.label()=displayName?:MarineSpecies.names[species]
@Composable fun MarineMediaPanel(s:GameState,event:(GameEvent)->Unit,close:()->Unit){
 val context=LocalContext.current
 val revision by MarineMedia.revision.collectAsStateWithLifecycle()
 val notice by MarineMedia.message.collectAsStateWithLifecycle()
 var tab by rememberSaveable{mutableStateOf("models")}
 val models=remember(revision){MarineMedia.files(context,false)}
 val photos=remember(revision){MarineMedia.files(context,true)}
 val open:(String)->Unit={mode->context.startActivity(Intent(context,MarineImportActivity::class.java).putExtra("mode",mode).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}
 Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
 Text("相机与我的素材",style=PicoTheme.typography.headlineMedium,modifier=Modifier.weight(1f))
 Button(onClick=close){Text("收起")}
 }
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
 Button(onClick={tab="photos";open("camera")},modifier=Modifier.weight(1f)){Text("相机拍照")}
 Button(onClick={tab="photos";open("photo")},modifier=Modifier.weight(1f)){Text("导入照片")}
 Button(onClick={tab="models";open("model")},modifier=Modifier.weight(1f)){Text("导入 GLB")}
 }
 Text("本机保存 · 照片转3D生成待接入",style=PicoTheme.typography.bodySmall,color=PicoTheme.colorScheme.labelSecondary)
 if(notice.isNotEmpty())Text(notice,style=PicoTheme.typography.bodySmall)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
 listOf("models" to "模型 ${models.size}","photos" to "照片 ${photos.size}","hidden" to "已隐藏 ${s.hidden.size}").forEach{(id,label)->
 Button(onClick={tab=id},modifier=Modifier.weight(1f)){Text((if(tab==id)"✓ "else"")+label)}
 }
 }
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
 when(tab){
 "models"->{if(models.isEmpty())Text("选择自包含 GLB 2.0 文件（含纹理，最大50MB），导入后点击添加。",style=PicoTheme.typography.bodyMedium)
 models.forEach{file->Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
 Text(MarineMedia.name(file),modifier=Modifier.weight(1f))
 Button(onClick={event(GameEvent.Import(file.path,MarineMedia.name(file)))},enabled=s.creatures.size<12){Text("添加")}
 }}
 }
 "photos"->{if(photos.isEmpty())Text("拍照完成或选择照片后会返回这里，照片仅保存到本机。",style=PicoTheme.typography.bodyMedium)
 photos.forEach{file->Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
 PhotoThumbnail(file)
 Column{Text(MarineMedia.name(file));Text("照片素材 · 尚未生成3D",style=PicoTheme.typography.bodySmall,color=PicoTheme.colorScheme.labelSecondary)}
 }}
 }
 else->{if(s.hidden.isEmpty())Text("没有隐藏的海洋生物。选中生物后，点击旁边的隐藏按钮。",style=PicoTheme.typography.bodyMedium)
 s.creatures.filter{it.id in s.hidden}.forEach{c->Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
 Text("${c.label()} #${c.id+1}",modifier=Modifier.weight(1f))
 Button(onClick={event(GameEvent.Show(c.id))}){Text("恢复显示")}
 Button(onClick={event(GameEvent.Delete(c.id))}){Text("删除")}
 }}
 }
 }
 }
 }
}
@Composable private fun PhotoThumbnail(file:File){
 val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null,file.path){value=withContext(Dispatchers.IO){BitmapFactory.decodeFile(file.path,BitmapFactory.Options().apply{inSampleSize=8})?.asImageBitmap()}}
 bitmap?.let{Image(it,"照片预览",Modifier.size(56.dp))}
}
