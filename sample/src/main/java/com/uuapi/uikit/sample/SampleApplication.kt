package com.uuapi.uikit.sample

import android.app.Application
import com.uuapi.uikit.UiKit

class SampleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        UiKit.initialize()
    }
}
