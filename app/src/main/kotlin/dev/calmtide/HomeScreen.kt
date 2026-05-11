package dev.calmtide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/**
 * One-screen demo: greeting, intention card, recommended sessions,
 * streak summary, primary CTA, language picker (demo control).
 *
 * Every visible string comes from [stringResource]. With Polylex
 * wrapping the activity context, the same code renders English
 * (bundled) on first cold start and translated strings on subsequent
 * launches once the SDK has fetched a locale bundle.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onPickLocale: (String) -> Unit,
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.app_name)) })
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.home_greeting, "Akhilesh"),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
            )

            Spacer(Modifier.height(20.dp))
            IntentionCard()

            Spacer(Modifier.height(28.dp))
            SectionTitle(stringResource(R.string.section_recommended))
            Spacer(Modifier.height(8.dp))
            RecommendedSessions()

            Spacer(Modifier.height(28.dp))
            SectionTitle(stringResource(R.string.section_continue_practice))
            Spacer(Modifier.height(8.dp))
            StreakCard()

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { /* no-op for demo */ },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.cta_start_trial))
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { /* no-op for demo */ },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.cta_secondary_continue))
            }

            Spacer(Modifier.height(28.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))

            DemoControls(state = state, onPickLocale = onPickLocale, onRefresh = {
                viewModel.refresh(force = true)
            })

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun IntentionCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.intention_card_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.intention_card_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun RecommendedSessions() {
    val sessions = listOf(
        Session(
            titleRes = R.string.session_evening_winddown_title,
            descriptionRes = R.string.session_evening_winddown_description,
            durationMin = 12,
            levelRes = R.string.level_beginner,
        ),
        Session(
            titleRes = R.string.session_box_breathing_title,
            descriptionRes = R.string.session_box_breathing_description,
            durationMin = 5,
            levelRes = R.string.level_all,
        ),
        Session(
            titleRes = R.string.session_mountain_visualization_title,
            descriptionRes = R.string.session_mountain_visualization_description,
            durationMin = 18,
            levelRes = R.string.level_intermediate,
        ),
        Session(
            titleRes = R.string.session_ocean_sounds_title,
            descriptionRes = R.string.session_ocean_sounds_description,
            durationMin = 30,
            levelRes = R.string.level_all,
        ),
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        sessions.forEach { SessionCard(it) }
    }
}

@Composable
private fun SessionCard(session: Session) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stringResource(session.titleRes),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(session.descriptionRes),
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AssistChip(
                    onClick = { },
                    label = {
                        Text(stringResource(R.string.duration_minutes, session.durationMin))
                    },
                    colors = AssistChipDefaults.assistChipColors(),
                )
                AssistChip(
                    onClick = { },
                    label = { Text(stringResource(session.levelRes)) },
                )
            }
        }
    }
}

@Composable
private fun StreakCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.streak_title, 12),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.streak_total_time, 4, 32),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.streak_encouragement),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun DemoControls(
    state: HomeUiState,
    onPickLocale: (String) -> Unit,
    onRefresh: () -> Unit,
) {
    Text(
        text = stringResource(R.string.language_section_title),
        style = MaterialTheme.typography.titleSmall,
    )
    Spacer(Modifier.height(4.dp))
    Text(stringResource(R.string.demo_pick_language))

    Spacer(Modifier.height(10.dp))
    LocalePicker(onPickLocale)

    Spacer(Modifier.height(12.dp))
    OutlinedButton(onClick = onRefresh) {
        Text(stringResource(R.string.demo_refresh_translations))
    }

    Spacer(Modifier.height(8.dp))
    val statusText = when (state) {
        HomeUiState.Loading -> stringResource(R.string.demo_status_loading)
        is HomeUiState.Active ->
            stringResource(R.string.demo_status_active, state.locale, state.translationCount)
        is HomeUiState.Error -> stringResource(R.string.demo_status_error, state.message)
    }
    Text(text = statusText, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun LocalePicker(onPickLocale: (String) -> Unit) {
    val locales = listOf(
        "en" to "English",
        "hi" to "हिन्दी",
        "ja" to "日本語",
        "fr" to "Français",
        "es" to "Español",
        "ar" to "العربية",
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        locales.forEach { (tag, label) ->
            OutlinedButton(
                onClick = { onPickLocale(tag) },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text("$label ($tag)")
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
    )
}

private data class Session(
    val titleRes: Int,
    val descriptionRes: Int,
    val durationMin: Int,
    val levelRes: Int,
)
