package com.julietwamboi.hakikapay

import android.app.Application
import com.cloudinary.android.MediaManager

class HakikaPayApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Cloudinary
        val config = mapOf(
            "cloud_name" to "djzph19xc",
            "api_key" to "731754783922143",
            "api_secret" to "h_agMA4iIGRJ2-qgordBSjMRx4I"
        )
        MediaManager.init(this, config)
    }
}
