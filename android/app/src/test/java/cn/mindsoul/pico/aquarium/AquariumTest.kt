package cn.mindsoul.pico.aquarium
import org.junit.Test
import org.junit.Assert.*
import cn.mindsoul.pico.aquarium.domain.model.*
import cn.mindsoul.pico.aquarium.domain.usecase.GameUseCase
class AquariumTest {
 private val rules=GameUseCase()
 @Test fun speciesSelectionAddsTheChosenAnimal(){var s=rules.reduce(GameState(),GameEvent.Species(4));s=rules.reduce(s,GameEvent.Add);assertEquals(4,s.creatures.last().species)}
 @Test fun deletionTargetsOnlySelectedAnimal(){var s=GameState(creatures=listOf(Creature(0,0),Creature(1,4)));s=rules.reduce(s,GameEvent.Select(0));s=rules.reduce(s,GameEvent.DeleteSelected);assertEquals(listOf(Creature(1,4)),s.creatures);assertNull(s.selected)}
 @Test fun staleSelectionAndInvalidSpeciesAreSafe(){assertNull(rules.reduce(GameState(),GameEvent.Select(99)).selected);assertEquals(4,rules.reduce(GameState(),GameEvent.Species(100)).choice)}
 @Test fun aquaticCapacityIsTwelve(){var s=GameState();repeat(20){s=rules.reduce(s,GameEvent.Add)};assertEquals(12,s.creatures.size)}
 @Test fun eegPaginationPreservesCreatures(){val first=GameState(creatures=listOf(Creature(0,0)));var s=rules.reduce(first,GameEvent.Channels);repeat(3){s=rules.reduce(s,GameEvent.Page)};assertEquals(3,s.page);assertEquals(first.creatures,s.creatures);s=rules.reduce(s,GameEvent.Page);assertEquals(0,s.page)}
}
