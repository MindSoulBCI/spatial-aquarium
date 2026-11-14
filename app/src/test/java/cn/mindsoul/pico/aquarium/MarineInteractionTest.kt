package cn.mindsoul.pico.aquarium
import org.junit.Test
import org.junit.Assert.*
import cn.mindsoul.pico.aquarium.domain.model.*
import cn.mindsoul.pico.aquarium.domain.usecase.GameUseCase
import java.nio.ByteBuffer
import java.nio.ByteOrder
class MarineInteractionTest {
 private val rules=GameUseCase()
 @Test fun hidingPreservesCreatureAndRestoringSelectsIt(){
 val initial=GameState(creatures=listOf(Creature(3,4)),selected=3)
 val hidden=rules.reduce(initial,GameEvent.Hide(3));assertEquals(initial.creatures,hidden.creatures);assertEquals(setOf(3),hidden.hidden);assertNull(hidden.selected)
 val restored=rules.reduce(hidden,GameEvent.Show(3));assertTrue(restored.hidden.isEmpty());assertEquals(3,restored.selected)
 }
 @Test fun deleteHiddenCreatureClearsAllReferences(){val result=rules.reduce(GameState(creatures=listOf(Creature(3,4)),hidden=setOf(3),selected=3),GameEvent.Delete(3));assertTrue(result.creatures.isEmpty());assertTrue(result.hidden.isEmpty());assertNull(result.selected)}
 @Test fun hidingMissingCreatureDoesNotPolluteVisibility(){assertTrue(rules.reduce(GameState(),GameEvent.Hide(99)).hidden.isEmpty())}
 @Test fun importedModelRetainsItsFileAndName(){val s=rules.reduce(GameState(),GameEvent.Import("/private/fish.glb","我的鱼"));assertEquals("/private/fish.glb",s.creatures.single().modelPath);assertEquals("我的鱼",s.creatures.single().displayName);assertEquals(s.creatures.single().id,s.selected)}
 @Test fun hiddenModelsStillCountTowardsCapacity(){var s=GameState();repeat(12){s=rules.reduce(s,GameEvent.Add)};s=rules.reduce(s,GameEvent.Hide(s.creatures.first().id));assertEquals(12,rules.reduce(s,GameEvent.Import("file","鱼")).creatures.size)}
 private fun glb()=ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN).putInt(0x46546c67).putInt(2).putInt(24).putInt(4).putInt(0x4e4f534a).put("{}  ".toByteArray()).array()
 @Test fun extractsAlignedJson(){assertEquals("{}",GlbValidation.jsonChunk(glb()))}
 @Test fun rejectsTruncatedAndInvalidVersion(){for(bytes in listOf(glb().copyOf(23),glb().apply{this[4]=1},glb().apply{this[12]=127})){assertThrows(IllegalArgumentException::class.java){GlbValidation.jsonChunk(bytes)}}}
}
