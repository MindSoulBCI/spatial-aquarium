package cn.mindsoul.pico.aquarium.domain.model

data class Creature(val id:Int,val species:Int,val modelPath:String?=null,val displayName:String?=null)
data class GameState(
 val kind:String="aquarium",val title:String="空间水族馆",val creatures:List<Creature> = emptyList(),
 val hidden:Set<Int> = emptySet(),val selected:Int?=null,val choice:Int=0,val coat:Int=0,val breathing:Boolean=false,val paused:Boolean=false,
 val pets:Int=0,val revision:Int=0,val nextId:Int=3,val focus:Int=50,
 val charge:Float=0f,val charging:Boolean=false,val summoned:Boolean=false,
 val channels:Int=3,val page:Int=0,val waves:Boolean=true,val device:String="未选择",
 val immersive:Boolean=false,val message:String=""
)
sealed interface GameEvent {
 data class Import(val path:String,val name:String):GameEvent
 data class Hide(val id:Int):GameEvent
 data class Show(val id:Int):GameEvent
 data class Delete(val id:Int):GameEvent

 data class Species(val index:Int):GameEvent;data class Select(val id:Int?):GameEvent;data object DeleteSelected:GameEvent
 data object Add:GameEvent; data object Next:GameEvent;data object Play:GameEvent
 data object Reset:GameEvent;data object Remove:GameEvent;data object Pet:GameEvent
 data object Start:GameEvent;data class Focus(val value:Int):GameEvent
 data class Tick(val seconds:Float):GameEvent;data object Channels:GameEvent
 data object Page:GameEvent;data object Waves:GameEvent;data class Device(val name:String):GameEvent
 data class Immersive(val active:Boolean):GameEvent;data class Message(val text:String):GameEvent
}
