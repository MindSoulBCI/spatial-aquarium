package cn.mindsoul.pico.aquarium.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import cn.mindsoul.pico.aquarium.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        cn.mindsoul.pico.aquarium.i18n.initAppLang(this)
        cn.mindsoul.pico.aquarium.data.repository.MarineCommunity.initialize(this)
        launch(::mainApp)
    }
}
