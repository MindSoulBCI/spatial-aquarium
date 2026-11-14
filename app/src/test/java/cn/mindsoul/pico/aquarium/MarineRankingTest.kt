package cn.mindsoul.pico.aquarium
import org.junit.Test
import org.junit.Assert.*
import java.time.LocalDate
import cn.mindsoul.pico.aquarium.domain.model.*
class MarineRankingTest {
 private val day=LocalDate.of(2026,11,14)
 private val rows=listOf(DailySelection(day,"鲸鱼",2),DailySelection(day.minusDays(1),"水母",5),DailySelection(day.minusDays(8),"海马",9),DailySelection(day.minusMonths(1),"旧记录",99),DailySelection(day.plusDays(1),"未来",100))
 @Test fun dayUsesOnlyToday(){assertEquals(listOf(RankedCategory("鲸鱼",2)),MarineRanking.rank(rows,day,RankingPeriod.DAY))}
 @Test fun weekStartsMondayAndSortsByCount(){assertEquals(LocalDate.of(2026,11,9),MarineRanking.start(day,RankingPeriod.WEEK));assertEquals(listOf("水母","鲸鱼"),MarineRanking.rank(rows,day,RankingPeriod.WEEK).map{it.name})}
 @Test fun monthExcludesPreviousMonthAndFuture(){assertEquals(listOf("海马","水母","鲸鱼"),MarineRanking.rank(rows,day,RankingPeriod.MONTH).map{it.name})}
 @Test fun midnightMovesDayWithoutErasingHistory(){assertTrue(MarineRanking.rank(rows.filter{it.date<=day},day.plusDays(1),RankingPeriod.DAY).isEmpty());assertEquals(3,MarineRanking.rank(rows.filter{it.date<=day},day.plusDays(1),RankingPeriod.MONTH).size)}
 @Test fun januaryWeekCanBeginInPreviousYear(){assertEquals(LocalDate.of(2025,12,29),MarineRanking.start(LocalDate.of(2026,1,1),RankingPeriod.WEEK))}
}
