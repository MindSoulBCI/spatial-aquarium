package cn.mindsoul.pico.aquarium.ui.game.components
import cn.mindsoul.pico.aquarium.i18n.tr
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.pico.spatial.core.ecs.*
import com.pico.spatial.core.ecs.resource.*
import com.pico.spatial.core.math.*
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.*
import com.pico.spatial.ui.foundation.geometry.*
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.Button
import androidx.compose.ui.unit.dp
import cn.mindsoul.pico.aquarium.domain.model.*
import kotlinx.coroutines.*
import kotlin.coroutines.coroutineContext
import kotlin.math.*
private data class MarineActor(val creature:Creature,val slot:Int,val anchor:Entity,val visual:Entity,val base:Vector3,val scale:Float)
private class MarineScene {
 var root:Entity?=null
 val actors=linkedMapOf<Int,MarineActor>()
 var sync:(suspend (List<Creature>)->Unit)?=null
 var transform:((SpatialTransformValue)->Unit)?=null
 val panels=mutableMapOf<Int,Entity>()
 var attachTools:(()->Unit)?=null
 var lastGesture=0L
 var disposed=false
 fun target(entity:Entity?):MarineActor?{var e=entity;while(e!=null){if(e in panels.values)return null;actors.values.firstOrNull{it.anchor==e}?.let{return it};e=e.getParent()};return null}
 fun dispose(){disposed=true;attachTools=null;sync=null;transform=null;root?.destroy();root=null;actors.clear()}
}
@Composable fun GameScene(s:GameState,event:(GameEvent)->Unit,immersive:Boolean,modifier:Modifier=Modifier.fillMaxSize(),onReady:()->Unit={}){
 val context=LocalContext.current
 val current by rememberUpdatedState(s);val send by rememberUpdatedState(event);val readyCallback by rememberUpdatedState(onReady)
 key(s.revision,immersive){
 val scene=remember{MarineScene()}
 var initialized by remember{mutableStateOf(false)}
 var message by remember{mutableStateOf(tr("正在准备海洋空间…","Preparing the ocean…"))}
 DisposableEffect(scene){onDispose{scene.dispose()}}
 LaunchedEffect(initialized,s.creatures){if(initialized){
 try{message=tr("正在加载海洋生物…","Loading sea creatures…");scene.sync?.invoke(s.creatures);message=if(s.creatures.isEmpty())tr("选择物种，添加你的第一只海洋生物","Choose a species and add your first sea creature")else"";readyCallback()}
 catch(e:CancellationException){throw e}
 catch(e:Exception){message=tr("加载失败：${e.message} · 可点击召回重试","Load failed: ${e.message} · Tap Recall to retry");android.util.Log.e("AquariumScene",message,e)}
 }}
 LaunchedEffect(initialized){if(initialized){var time=0f
 while(isActive){delay(33)
 if(android.os.SystemClock.elapsedRealtime()-scene.lastGesture>600)time+=.033f
 scene.attachTools?.invoke()
 scene.panels.forEach{(id,panel)->panel.enabled=current.selected==id&&id !in current.hidden}
 scene.actors.values.toList().forEachIndexed{i,a->
 a.anchor.enabled=a.creature.id !in current.hidden
 val whale=a.creature.species==4
 val t=time+(i*1.7f)
 val offset=Vector3(sin(t*(if(whale).16f else .12f))*(if(whale).18f else .08f),sin(t*.6f)*.065f,cos(t*.22f)*.045f)
 a.visual.components[TransformComponent::class.java]?.apply{
 setPosition(a.base+offset)
 // These source GLBs have no skeletal clips; gentle whole-body pulse is procedural.
 val pulse=if(whale)1f else 1f+sin(t*1.1f)*.025f
 setScaleVector(Vector3(a.scale*pulse,a.scale*(2f-pulse),a.scale*pulse))
 }
 }
 }
 }}
 Box(modifier){
 SpatialView(modifier=Modifier.fillMaxSize()
 .pointerInput(scene){detectSpatialTapGesture(context,targetedToEntity=TargetEntity.any()){tap->if(android.os.SystemClock.elapsedRealtime()-scene.lastGesture>350)scene.target(tap.targetEntity)?.let{send(GameEvent.Select(it.creature.id))}}}
 .pointerInput(scene){detectSpatialTransformGesture(context,targetedToEntity=TargetEntity.any()){scene.lastGesture=android.os.SystemClock.elapsedRealtime();scene.transform?.invoke(it)}},
 attachments={s.creatures.forEach{c->AttachmentPanel("marine-${c.id}"){
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
 Button(onClick={send(GameEvent.Hide(c.id))}){Text(tr("隐藏","Hide"))}
 Button(onClick={send(GameEvent.Delete(c.id))}){Text(tr("删除","Delete"))}
 }
 }}},
 initial={content,attachments->
 val root=Entity();scene.root=root;content.addEntity(root)
 val fitted=Entity();root.addChild(fitted)
 var stageCentered=false
 fun fit(){if(scene.actors.isNotEmpty()){
 scene.panels.values.forEach{it.enabled=false}
 val bounds=fitted.getVisualBounds(fitted)
 val ft=fitted.components[TransformComponent::class.java]!!
 if(!immersive){
 val corner=content.convertPosition(Vector3.ZERO,ViewCoordinateSpace.Local,content.localSpatialCoordinateSpace)
 val factor=min(abs(corner.x)*1.35f/bounds.size.x.coerceAtLeast(.01f),abs(corner.y)*1.35f/bounds.size.y.coerceAtLeast(.01f))
 if(factor.isFinite()&&factor>0){ft.setScaleVector(Vector3(factor,factor,factor));ft.setPosition(bounds.center*(-factor))}
 }else if(!stageCentered){ft.setPosition(bounds.center*(-1f));root.components[TransformComponent::class.java]!!.setPosition(Vector3(0f,1.25f,-2.2f));stageCentered=true}
 }}
 scene.sync={creatures->
 val wanted=creatures.map{it.id}.toSet()
 scene.actors.keys.filter{it !in wanted}.forEach{id->scene.panels.remove(id);scene.actors.remove(id)?.anchor?.destroy()}
 for((index,c) in creatures.withIndex()){
 coroutineContext.ensureActive()
 if(scene.actors.containsKey(c.id))continue
 val visual=Entity.loadSuspend(c.modelPath?.let{android.net.Uri.fromFile(java.io.File(it)).toString()}?:"asset://mindsoul/Aquarium/${MarineSpecies.assets[c.species]}.glb")
 if(scene.disposed||!coroutineContext.isActive){visual.destroy();throw CancellationException()}
 val anchor=Entity();fitted.addChild(anchor);anchor.addChild(visual)
 val vt=visual.components[TransformComponent::class.java]!!
 val b=visual.getVisualBounds(anchor);val extent=maxOf(b.size.x,b.size.y,b.size.z)
 check(extent>0f&&extent.isFinite()){tr("模型几何不可见","Model geometry is not visible")}
 val scale=(if(c.species==4)1.05f else .60f)/extent
 vt.setScaleVector(Vector3(scale,scale,scale))
 val center=visual.getVisualBounds(anchor).center;val base=center*(-1f);vt.setPosition(base)
 val at=anchor.components[TransformComponent::class.java]!!
 val occupied=scene.actors.values.map{it.slot}.toSet();val slot=(0 until 12).first{it !in occupied}
 at.setPosition(Vector3((slot%3-1)*1.05f,(slot/3)*.85f,if(c.species==4)-.12f else 0f))
 val bounds=visual.getVisualBounds(anchor)
 anchor.components.set(CollisionComponent(collisionShape=listOf(ShapeResource.createBox(bounds.size+Vector3(.08f,.14f,.08f))),physicsMaterial=PhysicsMaterialResource()))
 anchor.components.set(InteractableComponent());anchor.components.set(HoverEffectComponent())
 scene.actors[c.id]=MarineActor(c,slot,anchor,visual,base,scale)
 fit()
 }
 fit()
 android.util.Log.i("AquariumScene","loaded ${scene.actors.size} immersive=$immersive")
 }
 scene.attachTools={scene.actors.forEach{(id,actor)->if(id !in scene.panels)attachments.entity("marine-$id")?.let{panel->
 actor.anchor.addChild(panel);scene.panels[id]=panel;panel.enabled=false
 panel.components[TransformComponent::class.java]!!.apply{setPosition(Vector3(0f,-.42f,.30f));setScaleVector(Vector3(2f,2f,2f))}
 }}}
 scene.transform={value->scene.target(value.targetEntity)?.let{a->
 send(GameEvent.Select(a.creature.id))
 val zero=content.convertPosition(Vector3.ZERO,ViewCoordinateSpace.Global,content.localSpatialCoordinateSpace)
 val point=content.convertPosition(Vector3(value.dragAmount.x,value.dragAmount.y,value.dragAmount.z),ViewCoordinateSpace.Global,content.localSpatialCoordinateSpace)
 val delta=root.convertPositionTo(point,fitted)-root.convertPositionTo(zero,fitted)
 val at=a.anchor.components[TransformComponent::class.java]!!
 at.setPosition(at.position+delta)
 val scale=(at.scaleVector.x*value.scaleValue).coerceIn(.4f,3f);at.setScaleVector(Vector3(scale,scale,scale))
 val rotation=content.convertRotation(value.rotation.toQuaternion(),ViewCoordinateSpace.Global,content.localSpatialCoordinateSpace);at.setQuaternion(rotation*at.quaternion)
 }}
 initialized=true
 })
 if(message.isNotEmpty())Text(message)
 }
 }
}
