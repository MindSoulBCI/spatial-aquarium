package cn.mindsoul.pico.aquarium.domain.model
import cn.mindsoul.pico.aquarium.i18n.tr
object MarineSpecies {
 val names=listOf("月光水母","长须水母","玻璃水母","彩色水母","座头鲸")
 val englishNames=listOf("Moon Jellyfish","Long-tentacle Jellyfish","Glass Jellyfish","Rainbow Jellyfish","Humpback Whale")
 val assets=listOf("ocean-jelly-soft","ocean-jelly-long","ocean-jelly-glass","ocean-jelly-color","ocean-whale")
 fun label(index:Int):String=tr(names[index],englishNames[index])
 /** Stored ranking categories and default media file names are Chinese; translate known ones for display only. */
 fun displayName(stored:String):String=names.indexOf(stored).let{if(it>=0)return label(it)
  when(stored){"我的海洋生物"->tr(stored,"My Sea Creature");"相机照片"->tr(stored,"Camera Photo");"导入照片"->tr(stored,"Imported Photo");else->stored}}
}
