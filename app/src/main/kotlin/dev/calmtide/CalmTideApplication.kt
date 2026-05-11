package dev.calmtide

import android.app.Application
import dev.polylex.Polylex
import dev.polylex.PolylexConfig

/**
 * One-time Polylex SDK initialization. Reads the manifest URL from
 * BuildConfig (set in app/build.gradle.kts; overridable via
 * `-Ppolylex.manifestUrl=...`).
 *
 * The app does NOT need to know anything about the CDN, the action,
 * or the translation pipeline — just the manifest URL.
 */
class CalmTideApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        Polylex.initialize(
            config = PolylexConfig(
                manifestUrl = BuildConfig.POLYLEX_MANIFEST_URL,
                enableLogging = BuildConfig.DEBUG,
            ),
            context = applicationContext,
        )
    }
}
