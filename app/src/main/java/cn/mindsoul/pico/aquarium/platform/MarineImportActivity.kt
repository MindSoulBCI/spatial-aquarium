package cn.mindsoul.pico.aquarium.platform
import cn.mindsoul.pico.aquarium.domain.model.MarineSpecies
import cn.mindsoul.pico.aquarium.i18n.tr
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.widget.TextView
import androidx.core.content.FileProvider
import cn.mindsoul.pico.aquarium.data.media.MarineMedia
import cn.mindsoul.pico.aquarium.domain.model.GlbValidation
import kotlinx.coroutines.*
import org.json.JSONObject
import java.io.File
import java.util.UUID

/** Only accesses a user-selected document or explicitly requested camera capture. */
class MarineImportActivity:Activity(){
 private val work=CoroutineScope(SupervisorJob()+Dispatchers.Main)
 private lateinit var capture:File
 private val mode get()=intent.getStringExtra("mode")?:"model"
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  capture=File(cacheDir,savedInstanceState?.getString("capture")?:"marine-camera-${UUID.randomUUID()}.jpg")
  setContentView(TextView(this).apply{text=tr("正在打开${if(mode=="camera")"相机"else"文件选择器"}…","Opening ${if(mode=="camera")"camera"else"file picker"}…");textSize=22f;setPadding(32,32,32,32)})
  if(savedInstanceState!=null)return
  try {
   val request=if(mode=="camera"){
    val uri=FileProvider.getUriForFile(this,"$packageName.media",capture)
    Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT,uri)
      .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
      .apply{clipData=android.content.ClipData.newRawUri("拍摄素材",uri)}
   }else Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(if(mode=="photo")"image/*"else"*/*")
   @Suppress("DEPRECATION")
   startActivityForResult(request,71)
  }catch(_:ActivityNotFoundException){done(if(mode=="camera")tr("当前模拟器没有拍照应用，请使用导入照片；相机需在支持的设备验证","No camera app on this emulator. Use Import Photo; the camera needs a supported device.")else tr("当前设备没有文件选择器","No file picker on this device"))}
   catch(_:Exception){done(tr("无法打开${if(mode=="camera")"相机"else"文件选择器"}，请重试","Cannot open ${if(mode=="camera")"camera"else"file picker"}. Please retry."))}
 }
 override fun onSaveInstanceState(outState:Bundle){outState.putString("capture",capture.name);super.onSaveInstanceState(outState)}
 @Deprecated("Platform result bridge")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){
  super.onActivityResult(requestCode,resultCode,data)
  if(requestCode!=71)return
  if(resultCode!=RESULT_OK){done(tr("已取消，当前海洋场景保持不变","Cancelled. The ocean scene is unchanged."));return}
  setContentView(TextView(this).apply{text=tr("正在保存本机素材…","Saving to local media…");textSize=22f})
  work.launch{
   try{
    val result=withContext(Dispatchers.IO){
     val uri=if(mode=="camera")Uri.fromFile(capture)else requireNotNull(data?.data){tr("没有选择文件","No file selected")}
     val limit=if(mode=="model")GlbValidation.MAX_BYTES else 20*1024*1024
     val bytes=(if(mode=="camera")capture.inputStream()else requireNotNull(contentResolver.openInputStream(uri))).use{input->
      val out=java.io.ByteArrayOutputStream();val buffer=ByteArray(8192);var count=0
      while(true){val n=input.read(buffer);if(n<0)break;count+=n;require(count<=limit){tr("文件过大，上限${limit/1024/1024}MB","File too large (max ${limit/1024/1024} MB)")};out.write(buffer,0,n)};out.toByteArray()
     }
     if(mode=="model"){
      var name="我的海洋生物"
      contentResolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)?.use{if(it.moveToFirst())name=it.getString(0).substringBeforeLast('.')}
      val saved=MarineMedia.saveModel(this@MarineImportActivity,bytes,name)
      name=MarineMedia.name(saved)
      tr("已导入 $name，点击素材列表中的添加进入海洋","Imported ${MarineSpecies.displayName(name)}. Tap Add in the media list to place it.")
     }else{
      val bounds=BitmapFactory.Options().apply{inJustDecodeBounds=true};BitmapFactory.decodeByteArray(bytes,0,bytes.size,bounds)
      require(bounds.outWidth>0&&bounds.outHeight>0){tr("不是有效照片","Not a valid photo")}
      var sample=1;while(maxOf(bounds.outWidth,bounds.outHeight)/sample>2048)sample*=2
      val bitmap=requireNotNull(BitmapFactory.decodeByteArray(bytes,0,bytes.size,BitmapFactory.Options().apply{inSampleSize=sample})){tr("照片解码失败","Failed to decode photo")}
      val destination=File(MarineMedia.directory(this@MarineImportActivity,true),"${UUID.randomUUID()}_${if(mode=="camera")"相机照片"else"导入照片"}.jpg")
      val partial=File(destination.path+".part")
      try{partial.outputStream().use{check(bitmap.compress(Bitmap.CompressFormat.JPEG,92,it))};check(partial.renameTo(destination))}finally{bitmap.recycle();partial.delete()}
      tr("照片已保存在本机素材库；照片转3D生成待接入","Photo saved to local media. Photo-to-3D is not yet available.")
     }
    };done(result)
   }catch(e:CancellationException){throw e}catch(e:Exception){done(tr("导入失败：${e.message?:"请换一个文件重试"}","Import failed: ${e.message?:"try another file"}"))}
  }
 }
 private fun done(message:String){MarineMedia.notify(message);if(::capture.isInitialized)capture.delete();finish()}
 override fun onDestroy(){work.cancel();super.onDestroy()}
}
