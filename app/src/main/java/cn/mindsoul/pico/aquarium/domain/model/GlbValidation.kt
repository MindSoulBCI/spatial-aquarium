package cn.mindsoul.pico.aquarium.domain.model
import cn.mindsoul.pico.aquarium.i18n.tr
import java.nio.ByteBuffer
import java.nio.ByteOrder
object GlbValidation {
 const val MAX_BYTES=50*1024*1024
 fun jsonChunk(bytes:ByteArray):String {
  require(bytes.size in 20..MAX_BYTES){tr("GLB文件大小无效（上限50MB）","Invalid GLB file size (max 50 MB)")}
  val b=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
  require(b.int==0x46546c67 && b.int==2){tr("仅支持GLB 2.0模型","Only GLB 2.0 models are supported")}
  require(b.int==bytes.size){tr("GLB文件不完整","GLB file is incomplete")}
  val length=b.int
  require(b.int==0x4e4f534a && length>0 && length%4==0 && length<=bytes.size-20){tr("GLB模型描述无效","Invalid GLB model description")}
  var offset=20+length
  while(offset<bytes.size){
   require(bytes.size-offset>=8){tr("GLB数据块不完整","GLB chunk is incomplete")}
   val size=ByteBuffer.wrap(bytes,offset,4).order(ByteOrder.LITTLE_ENDIAN).int
   require(size>=0&&size%4==0&&size<=bytes.size-offset-8){tr("GLB数据块长度无效","Invalid GLB chunk length")};offset+=8+size
  }
  return String(bytes,20,length,Charsets.UTF_8).trimEnd(' ','\u0000')
 }
}
