package com.bingxue.birthdaycard.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.bingxue.birthdaycard.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
