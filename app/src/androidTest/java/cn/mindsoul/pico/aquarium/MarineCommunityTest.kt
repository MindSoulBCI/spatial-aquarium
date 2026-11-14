package cn.mindsoul.pico.aquarium
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import cn.mindsoul.pico.aquarium.data.repository.MarineCommunity
import cn.mindsoul.pico.aquarium.domain.model.*
import cn.mindsoul.pico.aquarium.domain.usecase.GameUseCase
import cn.mindsoul.pico.aquarium.ui.game.GameViewModel
import org.json.JSONArray
@RunWith(AndroidJUnit4::class)
class MarineCommunityTest {
 @Test fun wishPersistsAndCanBeRemoved(){
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  MarineCommunity.initialize(context)
  val text="测试心愿-${System.nanoTime()}"
  assertTrue(MarineCommunity.addWish(" ").isNotEmpty())
  assertTrue(MarineCommunity.addWish("鱼".repeat(201)).isNotEmpty())
  assertEquals("",MarineCommunity.addWish(text))
  MarineCommunity.initialize(context)
  val wish=MarineCommunity.wishes().single{it.text==text}
  try{assertEquals(MarineCommunity.today().toString(),wish.date)}finally{MarineCommunity.deleteWish(wish.id)}
  assertFalse(MarineCommunity.wishes().any{it.id==wish.id})
 }
 @Test fun repeatedTransformSelectionCountsOnceAndReselectCountsAgain(){
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  MarineCommunity.initialize(context)
  val name="测试品类-${System.nanoTime()}"
  try{
   val vm=GameViewModel(GameState(creatures=listOf(Creature(4,0,"/test.glb",name))),GameUseCase())
   repeat(20){vm.onEvent(GameEvent.Select(4))}
   assertEquals(1,MarineCommunity.records().single{it.category==name}.count)
   vm.onEvent(GameEvent.Select(null));vm.onEvent(GameEvent.Select(4))
   MarineCommunity.initialize(context)
   assertEquals(2,MarineCommunity.records().single{it.category==name}.count)
  }finally{
   val prefs=context.getSharedPreferences("marine_community",0)
   val old=JSONArray(prefs.getString("selections","[]"));val clean=JSONArray()
   for(i in 0 until old.length()){val item=old.getJSONObject(i);if(item.getString("name")!=name)clean.put(item)}
   prefs.edit().putString("selections",clean.toString()).commit()
  }
 }
}
