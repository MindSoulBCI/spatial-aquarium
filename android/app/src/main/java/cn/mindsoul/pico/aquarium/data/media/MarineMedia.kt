package cn.mindsoul.pico.aquarium.data.media
import android.content.Context
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
object MarineMedia {
 fun saveModel(context:Context,bytes:ByteArray,displayName:String):File {
  val json=org.json.JSONObject(cn.mindsoul.pico.aquarium.domain.model.GlbValidation.jsonChunk(bytes))
  require((json.optJSONArray("meshes")?.length()?:0)>0){"模型不包含网格"}
  for(key in listOf("buffers","images")){val array=json.optJSONArray(key)?:continue
   for(i in 0 until array.length()){val link=array.getJSONObject(i).optString("uri");require(link.isEmpty()||link.startsWith("data:")){"请导入嵌入纹理的自包含GLB，不支持外部文件引用"}}
  }
  val name=displayName.replace(Regex("[^\\p{L}\\p{N}_ -]"),"").take(40).ifBlank{"我的海洋生物"}
  val destination=File(directory(context,false),"${java.util.UUID.randomUUID()}_$name.glb")
  val partial=File(destination.path+".part");try{partial.writeBytes(bytes);check(partial.renameTo(destination)){"保存模型失败"}}finally{partial.delete()}
  return destination
 }

 val revision=MutableStateFlow(0)
 val message=MutableStateFlow("")
 fun directory(context:Context,photos:Boolean)=File(context.filesDir,if(photos)"marine-photos"else"marine-models").apply{mkdirs()}
 fun files(context:Context,photos:Boolean)=directory(context,photos).listFiles()?.filter{it.isFile&&!it.name.endsWith(".part")}?.sortedByDescending{it.lastModified()}?:emptyList()
 fun name(file:File)=file.nameWithoutExtension.substringAfter('_').take(48)
 fun notify(text:String){message.value=text;revision.value+=1}
}
