package com.fruvi.garden.feature.encyclopedia

import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fruvi.garden.R
import com.fruvi.garden.core.audio.rememberSpeaker
import com.fruvi.garden.core.designsystem.ButtonStyle
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruitImage
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.FruviScaffold
import com.fruvi.garden.core.designsystem.GameButton
import com.fruvi.garden.core.designsystem.GameCard
import com.fruvi.garden.core.designsystem.GameIcon
import com.fruvi.garden.core.designsystem.GameIconView
import com.fruvi.garden.core.designsystem.Pill
import com.fruvi.garden.core.designsystem.SectionTitle
import com.fruvi.garden.core.designsystem.colorFamilyName
import com.fruvi.garden.core.designsystem.colorFamilySwatch
import com.fruvi.garden.core.designsystem.rarityColor
import com.fruvi.garden.core.designsystem.rarityName
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.model.Stat
import java.util.Locale

@Composable
fun EncyclopediaScreen(onBack: () -> Unit, onFruit: (String) -> Unit) {
    FruviScaffold(title = stringResource(R.string.encyclopedia_title), onBack = onBack) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(100.dp),
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp).navigationBarsPadding().testTag("encyclopedia_list"),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(FruitCatalog.all, key = { it.id }) { fruit ->
                GameCard(Modifier.testTag("fruit_${fruit.id}"), onClick = { onFruit(fruit.id) }, contentPadding = 8.dp) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { FruitImage(fruit.visual, null, Modifier.size(64.dp)) }
                    Text(
                        stringResource(fruit.nameRes), style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.text,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                    Box(Modifier.size(14.dp).clip(CircleShape).background(colorFamilySwatch(fruit.colorFamily)).align(Alignment.CenterHorizontally))
                }
            }
        }
    }
}

/** Resolves a string in a specific locale, so each page can show the fruit's name in both languages. */
fun Context.stringIn(locale: Locale, res: Int): String {
    val config = Configuration(resources.configuration).apply { setLocale(locale) }
    return createConfigurationContext(config).getString(res)
}

@Composable
fun FruitDetailScreen(fruitId: String, onBack: () -> Unit, onFruit: (String) -> Unit) {
    val c = LocalAppContainer.current
    val context = LocalContext.current
    val fruit = FruitCatalog.byId(fruitId) ?: FruitCatalog.all.first()
    val speaker = rememberSpeaker()
    val current = LocalConfiguration.current.locales[0]
    val isVi = current.language == "vi"
    val otherLocale = if (isVi) Locale.ENGLISH else Locale("vi")
    val otherName = remember(fruit, isVi) { context.stringIn(otherLocale, fruit.nameRes) }
    val name = stringResource(fruit.nameRes)
    LaunchedEffect(fruit.id) { c.coordinator.recordUnique("encyclopedia:${fruit.id}", Stat.ENCYCLOPEDIA_VIEWED) }
    val index = FruitCatalog.all.indexOf(fruit)

    FruviScaffold(title = name, onBack = onBack) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).navigationBarsPadding().testTag("fruit_detail"),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FruitImage(fruit.visual, name, Modifier.size(170.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(stringResource(rarityName(fruit.rarity)), rarityColor(fruit.rarity))
                Pill(stringResource(colorFamilyName(fruit.colorFamily)), colorFamilySwatch(fruit.colorFamily), textColor = Color.White)
            }
            GameCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.encyclopedia_say_it))
                Text(stringResource(R.string.encyclopedia_pronunciation, fruit.pronunciation), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, modifier = Modifier.testTag("pronunciation"))
                Text(
                    stringResource(if (isVi) R.string.encyclopedia_in_english else R.string.encyclopedia_in_vietnamese, otherName),
                    style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.textMuted, modifier = Modifier.testTag("other_language_name"),
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameButton(
                        stringResource(R.string.encyclopedia_listen), { speaker.speak(if (isVi) otherName else name, Locale.ENGLISH) }, Modifier.weight(1f),
                        style = ButtonStyle.BLUE, enabled = speaker.ready, height = 48.dp,
                        leading = { GameIconView(GameIcon.MUSIC, Modifier.size(22.dp), tint = Color.White, accent = Color.White) },
                    )
                    GameButton(
                        stringResource(R.string.encyclopedia_listen_vi), { speaker.speak(if (isVi) name else otherName, Locale("vi")) }, Modifier.weight(1f),
                        style = ButtonStyle.PINK, enabled = speaker.ready, height = 48.dp,
                    )
                }
                if (!speaker.ready) Text(stringResource(R.string.encyclopedia_no_voice), style = MaterialTheme.typography.labelSmall, color = Fruvi.palette.textMuted)
            }
            GameCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.encyclopedia_about))
                Text(stringResource(fruit.descriptionRes), style = MaterialTheme.typography.bodyLarge, color = Fruvi.palette.text)
            }
            GameCard(Modifier.fillMaxWidth(), color = Color(0xFFFFF6D6)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GameIconView(GameIcon.INFO, Modifier.size(28.dp), accent = FruviColors.Orange)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.encyclopedia_fun_fact), style = MaterialTheme.typography.titleMedium, color = FruviColors.Cocoa)
                }
                Text(stringResource(fruit.funFactRes), style = MaterialTheme.typography.bodyLarge, color = FruviColors.Cocoa)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val prev = FruitCatalog.all[(index - 1 + FruitCatalog.all.size) % FruitCatalog.all.size]
                val next = FruitCatalog.all[(index + 1) % FruitCatalog.all.size]
                GameButton(stringResource(R.string.encyclopedia_prev), { onFruit(prev.id) }, Modifier.weight(1f), style = ButtonStyle.CREAM, height = 48.dp)
                GameButton(stringResource(R.string.encyclopedia_next), { onFruit(next.id) }, Modifier.weight(1f).testTag("next_fruit"), style = ButtonStyle.CREAM, height = 48.dp)
            }
            Text(stringResource(R.string.count_of, index + 1, FruitCatalog.all.size), style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.textMuted, textAlign = TextAlign.Center)
        }
    }
}
