package cn.mindsoul.pico.aquarium.domain.usecase
import cn.mindsoul.pico.aquarium.domain.model.*
import cn.mindsoul.pico.aquarium.i18n.tr
class GameUseCase {
 fun reduce(s:GameState,e:GameEvent):GameState=when(e){
 is GameEvent.Import->if(s.creatures.size>=12)s.copy(message=tr("最多展示12只，请先删除一只","Up to 12 creatures. Delete one first."))else s.copy(creatures=s.creatures+Creature(s.nextId,0,e.path,e.name),nextId=s.nextId+1,selected=s.nextId,message=tr("已添加：${e.name}","Added: ${MarineSpecies.displayName(e.name)}"))
 is GameEvent.Hide->if(s.creatures.none{it.id==e.id})s else s.copy(hidden=s.hidden+e.id,selected=null)
 is GameEvent.Show->s.copy(hidden=s.hidden-e.id,selected=e.id.takeIf{id->s.creatures.any{it.id==id}})
 is GameEvent.Delete->s.copy(creatures=s.creatures.filterNot{it.id==e.id},hidden=s.hidden-e.id,selected=s.selected.takeUnless{it==e.id})

 is GameEvent.Species->s.copy(choice=e.index.coerceIn(0,4),selected=null,message="")
 is GameEvent.Select->s.copy(selected=e.id?.takeIf{id->s.creatures.any{it.id==id}})
 GameEvent.DeleteSelected->s.copy(creatures=s.creatures.filterNot{it.id==s.selected},hidden=s.hidden.filterNot{it==s.selected}.toSet(),selected=null)

 GameEvent.Add->if(s.creatures.size >= if(s.kind=="cat")9 else 12)s else s.copy(creatures=s.creatures+Creature(s.nextId,s.choice),nextId=s.nextId+1)
 GameEvent.Next->if(s.kind=="cat")s.copy(coat=(s.coat+1)%4) else s.copy(choice=(s.choice+1)%(if(s.kind=="dragon")2 else 5))
 GameEvent.Play->if(s.kind=="cat")s.copy(breathing=!s.breathing)else s.copy(paused=!s.paused)
 GameEvent.Reset->s.copy(revision=s.revision+1,selected=null)
 GameEvent.Remove->s.copy(creatures=s.creatures.dropLast(1))
 GameEvent.Pet->s.copy(pets=s.pets+1)
 GameEvent.Start->s.copy(charge=0f,charging=true,summoned=false,revision=s.revision+1)
 is GameEvent.Focus->s.copy(focus=e.value.coerceIn(0,100),charge=if(e.value<70)0f else s.charge)
 is GameEvent.Tick->if(s.charging){val charge=if(s.focus>=70)(s.charge+e.seconds.coerceIn(0f,.25f)).coerceAtMost(10f)else 0f;s.copy(charge=charge,summoned=charge>=10f,charging=charge<10f)}else s
 GameEvent.Channels->s.copy(channels=if(s.channels==3)32 else 3,page=0)
 GameEvent.Page->s.copy(page=if(s.channels==32)(s.page+1)%4 else 0)
 GameEvent.Waves->s.copy(waves=!s.waves)
 is GameEvent.Device->s.copy(device=e.name)
 is GameEvent.Immersive->s.copy(immersive=e.active)
 is GameEvent.Message->s.copy(message=e.text)
 }
}
