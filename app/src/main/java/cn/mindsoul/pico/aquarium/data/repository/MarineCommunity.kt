package cn.mindsoul.pico.aquarium.data.repository
import android.content.Context
import android.content.SharedPreferences
import cn.mindsoul.pico.aquarium.domain.model.DailySelection
import cn.mindsoul.pico.aquarium.i18n.tr
import java.time.LocalDate
import java.time.ZoneId
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.flow.MutableStateFlow

data class MarineWish(val id:String,val text:String,val date:String)
/** Local installation only; no leaderboard or wish data is sent to a server. */
object MarineCommunity {
 val zone:ZoneId=ZoneId.of("Asia/Shanghai")
 val revision=MutableStateFlow(0)
 private var prefs:SharedPreferences?=null
 fun initialize(context:Context){prefs=context.applicationContext.getSharedPreferences("marine_community",0)}
 fun today():LocalDate=LocalDate.now(zone)
 @Synchronized fun records():List<DailySelection> = runCatching{
  val array=JSONArray(prefs?.getString("selections","[]")?:"[]")
  (0 until array.length()).map{array.getJSONObject(it)}.map{DailySelection(LocalDate.parse(it.getString("date")),it.getString("name"),it.getInt("count"))}
 }.getOrDefault(emptyList())
 @Synchronized fun select(name:String){
  val store=prefs?:return
  val date=today();val rows=records().filter{!it.date.isBefore(date.minusDays(400))}.toMutableList()
  val index=rows.indexOfFirst{it.date==date&&it.category==name}
  if(index>=0)rows[index]=rows[index].copy(count=(rows[index].count+1).coerceAtMost(1000000))else rows.add(DailySelection(date,name.take(48),1))
  val array=JSONArray();rows.forEach{array.put(JSONObject().put("date",it.date.toString()).put("name",it.category).put("count",it.count))}
  store.edit().putString("selections",array.toString()).apply();revision.value+=1
 }
 @Synchronized fun wishes():List<MarineWish> = runCatching{
  val array=JSONArray(prefs?.getString("wishes","[]")?:"[]")
  (0 until array.length()).map{array.getJSONObject(it)}.map{MarineWish(it.getString("id"),it.getString("text"),it.getString("date"))}
 }.getOrDefault(emptyList())
 @Synchronized fun addWish(text:String):String {
  val clean=text.trim().filter{!it.isISOControl()||it=='\n'}
  if(clean.isBlank())return tr("请输入想要的品类或模型","Enter a species or model you want")
  if(clean.length>200)return tr("留言最多200字","Up to 200 characters")
  val rows=wishes();if(rows.size>=100)return tr("本机心愿墙已满，请删除旧留言后再添加","Wish wall is full. Delete old wishes first.")
  val store=prefs?:return tr("本机存储尚未准备好","Local storage is not ready")
  val all=listOf(MarineWish(java.util.UUID.randomUUID().toString(),clean,today().toString()))+rows
  val array=JSONArray();all.forEach{array.put(JSONObject().put("id",it.id).put("text",it.text).put("date",it.date))}
  store.edit().putString("wishes",array.toString()).apply();revision.value+=1;return ""
 }
 @Synchronized fun deleteWish(id:String){
  val array=JSONArray();wishes().filterNot{it.id==id}.forEach{array.put(JSONObject().put("id",it.id).put("text",it.text).put("date",it.date))}
  prefs?.edit()?.putString("wishes",array.toString())?.apply();revision.value+=1
 }
}
