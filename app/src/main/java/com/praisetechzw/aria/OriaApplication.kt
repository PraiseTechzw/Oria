package com.praisetechzw.aria

import android.app.Application

/**
 * ORIA application class — entry point for the app.
 *
 * Holds app-level initialization. Dependency injection is currently handled
 * via the manual factory pattern in OriaViewModel.provideFactory();
 * Hilt can be added later when the build toolchain is stable.
 */
class OriaApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize any app-level singletons here (e.g., Firebase, crash reporting)
    }
}
