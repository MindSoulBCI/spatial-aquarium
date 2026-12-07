package cn.mindsoul.pico.aquarium.data.media
import android.content.Context
import cn.mindsoul.pico.aquarium.domain.model.MarineSpecies
import cn.mindsoul.pico.aquarium.i18n.tr
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
object MarineMedia {
 fun saveModel(context:Context,bytes:ByteArray,displayName:String):File {
  val json=org.json.JSONObject(cn.mindsoul.pico.aquarium.domain.model.GlbValidation.jsonChunk(bytes))
  require((json.optJSONArray("meshes")?.length()?:0)>0){tr("模型不包含网格","Model contains no mesh")}
  for(key in listOf("buffers","images")){val array=json.optJSONArray(key)?:continue
   for(i in 0 until array.length()){val link=array.getJSONObject(i).optString("uri");require(link.isEmpty()||link.startsWith("data:")){tr("请导入嵌入纹理的自包含GLB，不支持外部文件引用","Import a self-contained GLB with embedded textures; external file references are not supported")}}
  }
  val name=displayName.replace(Regex("[^\\p{L}\\p{N}_ -]"),"").take(40).ifBlank{"我的海洋生物"}
  val destination=File(directory(context,false),"${java.util.UUID.randomUUID()}_$name.glb")
  val partial=File(destination.path+".part");try{partial.writeBytes(bytes);check(partial.renameTo(destination)){tr("保存模型失败","Failed to save model")}}finally{partial.delete()}
  return destination
 }

 val revision=MutableStateFlow(0)
 val message=MutableStateFlow("")
 fun directory(context:Context,photos:Boolean)=File(context.filesDir,if(photos)"marine-photos"else"marine-models").apply{mkdirs()}
 fun files(context:Context,photos:Boolean)=directory(context,photos).listFiles()?.filter{it.isFile&&!it.name.endsWith(".part")}?.sortedByDescending{it.lastModified()}?:emptyList()
 fun name(file:File)=file.nameWithoutExtension.substringAfter('_').take(48)
 fun label(file:File)=MarineSpecies.displayName(name(file))
 fun notify(text:String){message.value=text;revision.value+=1}
}
