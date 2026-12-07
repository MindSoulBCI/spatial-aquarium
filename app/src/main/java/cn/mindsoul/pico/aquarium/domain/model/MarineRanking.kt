package cn.mindsoul.pico.aquarium.domain.model
import cn.mindsoul.pico.aquarium.i18n.tr
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters

enum class RankingPeriod(private val zh:String,private val en:String){DAY("日榜","Daily"),WEEK("周榜","Weekly"),MONTH("月榜","Monthly");val title:String get()=tr(zh,en)}
data class DailySelection(val date:LocalDate,val category:String,val count:Int)
data class RankedCategory(val name:String,val count:Int)
object MarineRanking {
 fun start(today:LocalDate,period:RankingPeriod):LocalDate=when(period){
  RankingPeriod.DAY->today
  RankingPeriod.WEEK->today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
  RankingPeriod.MONTH->today.withDayOfMonth(1)
 }
 fun rank(records:List<DailySelection>,today:LocalDate,period:RankingPeriod):List<RankedCategory>{
  val from=start(today,period)
  return records.filter{!it.date.isBefore(from)&&!it.date.isAfter(today)&&it.count>0}
   .groupBy{it.category}.map{(name,rows)->RankedCategory(name,rows.sumOf{it.count})}
   .sortedWith(compareByDescending<RankedCategory>{it.count}.thenBy{it.name})
 }
}
