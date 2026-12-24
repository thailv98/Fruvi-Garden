package com.fruvi.garden.feature.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fruvi.garden.BuildConfig
import com.fruvi.garden.R
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruviLogo
import com.fruvi.garden.core.designsystem.FruviScaffold
import com.fruvi.garden.core.designsystem.GameCard

private val PRIVACY_SECTIONS = listOf(
    R.string.privacy_s1_title to R.string.privacy_s1_body,
    R.string.privacy_s2_title to R.string.privacy_s2_body,
    R.string.privacy_s3_title to R.string.privacy_s3_body,
    R.string.privacy_s4_title to R.string.privacy_s4_body,
    R.string.privacy_s5_title to R.string.privacy_s5_body,
    R.string.privacy_s6_title to R.string.privacy_s6_body,
)

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    FruviScaffold(title = stringResource(R.string.privacy_title), onBack = onBack) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).navigationBarsPadding().testTag("privacy_screen"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.privacy_summary), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
            PRIVACY_SECTIONS.forEach { (title, body) ->
                GameCard(Modifier.fillMaxWidth()) {
                    Text(stringResource(title), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, modifier = Modifier.semantics { heading() })
                    Text(stringResource(body), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text)
                }
            }
            Text(stringResource(R.string.privacy_effective), style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.textMuted)
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    FruviScaffold(title = stringResource(R.string.about_title), onBack = onBack) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).navigationBarsPadding().testTag("about_screen"),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FruviLogo(compact = true)
            Text(stringResource(R.string.about_version, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.textMuted, modifier = Modifier.testTag("about_version"))
            GameCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.about_body), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text)
            }
            GameCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.about_credits_title), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
                Text(stringResource(R.string.about_credits), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text)
            }
            Text(stringResource(R.string.about_made_with_care), style = MaterialTheme.typography.labelLarge, color = Fruvi.palette.textMuted, textAlign = TextAlign.Center)
        }
    }
}
