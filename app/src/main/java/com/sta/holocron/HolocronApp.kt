package com.sta.holocron

import android.app.Application
import com.sta.holocron.di.AppContainer

class HolocronApp : Application() {
    val container: AppContainer by lazy { AppContainer() }
}
