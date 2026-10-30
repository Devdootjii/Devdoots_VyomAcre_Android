package com.devdoots.vyomacre

import android.app.Application
import android.content.Context
import com.devdoots.vyomacre.data.ApiClient
import org.osmdroid.config.Configuration

class VyomAcreApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.init(this)

        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = packageName
        val tileCache = java.io.File(cacheDir, "osmdroid")
        if (!tileCache.exists()) tileCache.mkdirs()
        Configuration.getInstance().osmdroidBasePath = tileCache
        Configuration.getInstance().osmdroidTileCache = java.io.File(tileCache, "tiles")
    }
}
