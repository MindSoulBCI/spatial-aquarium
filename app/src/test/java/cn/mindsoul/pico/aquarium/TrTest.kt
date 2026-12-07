package cn.mindsoul.pico.aquarium
import cn.mindsoul.pico.aquarium.domain.model.MarineSpecies
import cn.mindsoul.pico.aquarium.domain.model.RankingPeriod
import cn.mindsoul.pico.aquarium.i18n.AppLang
import cn.mindsoul.pico.aquarium.i18n.tr
import cn.mindsoul.pico.aquarium.i18n.trServer
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
class TrTest {
 private lateinit var savedLocale:Locale
 @Before fun save(){savedLocale=Locale.getDefault()}
 @After fun restore(){Locale.setDefault(savedLocale);AppLang.mode="system"}

 @Test fun englishModeReturnsEnglish(){AppLang.mode="en";assertEquals("Delete",tr("删除","Delete"))}
 @Test fun chineseModeReturnsChinese(){AppLang.mode="zh";assertEquals("删除",tr("删除","Delete"))}
 @Test fun systemModeFollowsLocale(){
  AppLang.mode="system"
  Locale.setDefault(Locale.SIMPLIFIED_CHINESE);assertEquals("删除",tr("删除","Delete"))
  Locale.setDefault(Locale.US);assertEquals("Delete",tr("删除","Delete"))
  Locale.setDefault(Locale.JAPANESE);assertEquals("Delete",tr("删除","Delete"))
 }
 @Test fun storedNamesStayChineseButDisplayTranslates(){
  AppLang.mode="en"
  assertEquals("月光水母",MarineSpecies.names[0])
  assertEquals("Moon Jellyfish",MarineSpecies.displayName("月光水母"))
  assertEquals("Humpback Whale",MarineSpecies.label(4))
  assertEquals("自定义",MarineSpecies.displayName("自定义"))
  assertEquals("Weekly",RankingPeriod.WEEK.title)
 }
 @Test fun chineseServerMessageFallsBackInEnglish(){
  AppLang.mode="en";assertEquals("generic",trServer("邮箱已注册","失败","generic"));assertEquals("Email taken",trServer("Email taken","失败","generic"))
  AppLang.mode="zh";assertEquals("邮箱已注册",trServer("邮箱已注册","失败","generic"));assertEquals("失败",trServer(null,"失败","generic"))
 }
}
