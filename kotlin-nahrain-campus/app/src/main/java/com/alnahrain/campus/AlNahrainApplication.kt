package com.alnahrain.campus

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Al-Nahrain Campus Application Class
 * 
 * Main entry point for the application.
 * Initializes Hilt dependency injection and global configurations.
 */
@HiltAndroidApp
class AlNahrainApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize global components here
        // Example: Crashlytics, Analytics, etc.
        
        instance = this
    }
    
    companion object {
        lateinit var instance: AlNahrainApplication
            private set
    }
}
