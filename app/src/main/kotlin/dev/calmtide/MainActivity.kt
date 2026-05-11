package dev.calmtide

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.os.LocaleListCompat
import dev.polylex.PolylexContextWrapper

/**
 * Wrapping the activity context with [PolylexContextWrapper] is the
 * entire client-side integration. Every existing
 * `getString(R.string.X)` / `stringResource(R.string.X)` call now
 * resolves through Polylex's in-memory cache first, falling back to
 * the bundled `strings.xml` on any miss.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: HomeViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(PolylexContextWrapper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initial fetch so the user sees translations on the second
        // launch (per the session-immutability rule — first cold start
        // shows the bundled English).
        viewModel.refresh()

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        viewModel = viewModel,
                        onPickLocale = ::switchToLocale,
                    )
                }
            }
        }
    }

    private fun switchToLocale(localeTag: String) {
        viewModel.switchToLocale(localeTag) { applied ->
            if (applied) {
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(localeTag),
                )
                recreate()
            }
        }
    }
}
