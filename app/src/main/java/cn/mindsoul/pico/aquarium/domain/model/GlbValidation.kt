package cn.mindsoul.pico.aquarium.domain.model
import java.nio.ByteBuffer
import java.nio.ByteOrder
object GlbValidation {
 const val MAX_BYTES=50*1024*1024
 fun jsonChunk(bytes:ByteArray):String {
  require(bytes.size in 20..MAX_BYTES){"GLB文件大小无效（上限50MB）"}
  val b=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
  require(b.int==0x46546c67 && b.int==2){"仅支持GLB 2.0模型"}
  require(b.int==bytes.size){"GLB文件不完整"}
  val length=b.int
  require(b.int==0x4e4f534a && length>0 && length%4==0 && length<=bytes.size-20){"GLB模型描述无效"}
  var offset=20+length
  while(offset<bytes.size){
   require(bytes.size-offset>=8){"GLB数据块不完整"}
   val size=ByteBuffer.wrap(bytes,offset,4).order(ByteOrder.LITTLE_ENDIAN).int
   require(size>=0&&size%4==0&&size<=bytes.size-offset-8){"GLB数据块长度无效"};offset+=8+size
  }
  return String(bytes,20,length,Charsets.UTF_8).trimEnd(' ','\u0000')
 }
}
