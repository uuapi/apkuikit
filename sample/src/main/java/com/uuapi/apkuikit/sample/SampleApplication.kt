package com.uuapi.apkuikit.sample

import android.app.Application
import com.uuapi.apkuikit.ApkUiKit

class SampleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ApkUiKit.initialize()
    }
}
