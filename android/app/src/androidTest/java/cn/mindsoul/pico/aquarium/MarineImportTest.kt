package cn.mindsoul.pico.aquarium
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import cn.mindsoul.pico.aquarium.data.media.MarineMedia
import java.nio.ByteBuffer
import java.nio.ByteOrder
@RunWith(AndroidJUnit4::class)
class MarineImportTest {
 @Test fun savesRealBundledGlbAsPrivateImportedAsset(){
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  val bytes=context.assets.open("mindsoul/Aquarium/ocean-jelly-soft.glb").use{it.readBytes()}
  val file=MarineMedia.saveModel(context,bytes,"导入验证")
  try{assertArrayEquals(bytes,file.readBytes());assertTrue(MarineMedia.files(context,false).contains(file));assertEquals("导入验证",MarineMedia.name(file))}finally{file.delete()}
 }
 @Test fun rejectsExternalTextureWithoutSavingFile(){
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  val original=MarineMedia.files(context,false).map{it.name}.toSet()
  val json="""{"asset":{"version":"2.0"},"meshes":[{}],"images":[{"uri":"https://example.invalid/texture.png"}]}"""
  val payload=json.padEnd((json.length+3)/4*4,' ').toByteArray()
  val bytes=ByteBuffer.allocate(20+payload.size).order(ByteOrder.LITTLE_ENDIAN).putInt(0x46546c67).putInt(2).putInt(20+payload.size).putInt(payload.size).putInt(0x4e4f534a).put(payload).array()
  assertThrows(IllegalArgumentException::class.java){MarineMedia.saveModel(context,bytes,"外部纹理")}
  assertEquals(original,MarineMedia.files(context,false).map{it.name}.toSet())
 }
}
