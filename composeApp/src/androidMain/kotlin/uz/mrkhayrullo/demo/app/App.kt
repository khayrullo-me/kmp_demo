package uz.mrkhayrullo.demo.app

// ══════════════════════════════════════════════════════════════════════════════
// androidApp/src/main/java/uz/mrkhayrullo/demo/LoyaltyApplication.kt
// ══════════════════════════════════════════════════════════════════════════════

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import uz.mrkhayrullo.demo.di.androidModule
import uz.mrkhayrullo.demo.di.sharedModules

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@App)
            modules(androidModule+sharedModules )   // shared + android-specific
        }
    }
}

