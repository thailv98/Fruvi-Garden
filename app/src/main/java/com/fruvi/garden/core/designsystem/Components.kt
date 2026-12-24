package com.fruvi.garden.core.designsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fruvi.garden.R
import com.fruvi.garden.core.audio.AudioPlayer
import com.fruvi.garden.core.audio.Sfx
import com.fruvi.garden.core.audio.SilentAudioPlayer
import com.fruvi.garden.domain.catalog.FruitCatalog
import kotlin.math.cos
import kotlin.math.sin

val LocalAudio = staticCompositionLocalOf<AudioPlayer> { SilentAudioPlayer }

/** Animated garden backdrop: sky, sun, drifting clouds and rolling hills. */
@Composable
fun GardenBackground(modifier: Modifier = Modifier, showHills: Boolean = true, content: @Composable BoxScope.() -> Unit = {}) {
    val palette = Fruvi.palette
    val reduced = Fruvi.reducedMotion
    val transition = rememberInfiniteTransition(label = "bg")
    val drift by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(if (reduced) 1_000_000 else 40_000, easing = LinearEasing)), label = "drift",
    )
    val sway by transition.animateFloat(
        -1f, 1f, infiniteRepeatable(tween(if (reduced) 1_000_000 else 3_000), RepeatMode.Reverse), label = "sway",
    )
    Box(
        modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(Brush.verticalGradient(listOf(palette.skyTop, palette.skyBottom)))
                val sunC = Offset(size.width * 0.82f, size.height * 0.1f)
                val sunR = size.minDimension * 0.09f
                val sunColor = if (palette.isDark) Color(0xFFF4F1C9) else FruviColors.Lemon
                rotate(drift * 360f, sunC) {
                    for (i in 0 until 10) {
                        val a = i * 36f * (Math.PI / 180f).toFloat()
                        drawLine(
                            sunColor.copy(alpha = 0.55f),
                            sunC + Offset(cos(a) * sunR * 1.25f, sin(a) * sunR * 1.25f),
                            sunC + Offset(cos(a) * sunR * 1.7f, sin(a) * sunR * 1.7f),
                            sunR * 0.16f, StrokeCap.Round,
                        )
                    }
                }
                drawCircle(sunColor, sunR, sunC)
                val w = size.width
                fun cloud(x: Float, y: Float, s: Float) {
                    val cc = Color.White.copy(alpha = if (palette.isDark) 0.18f else 0.85f)
                    drawCircle(cc, s, Offset(x, y))
                    drawCircle(cc, s * 0.75f, Offset(x - s * 0.9f, y + s * 0.25f))
                    drawCircle(cc, s * 0.8f, Offset(x + s * 0.95f, y + s * 0.2f))
                }
                cloud(((drift * 1.0f) % 1f) * (w * 1.4f) - w * 0.2f, size.height * 0.16f, size.minDimension * 0.06f)
                cloud((((drift + 0.55f) * 1.0f) % 1f) * (w * 1.4f) - w * 0.2f, size.height * 0.26f, size.minDimension * 0.045f)
                if (showHills) {
                    val h = size.height
                    val far = Path().apply {
                        moveTo(0f, h * 0.78f)
                        cubicTo(w * 0.25f, h * 0.70f, w * 0.55f, h * 0.82f, w, h * 0.72f)
                        lineTo(w, h); lineTo(0f, h); close()
                    }
                    drawPath(far, palette.hillFar)
                    val near = Path().apply {
                        moveTo(0f, h * 0.86f)
                        cubicTo(w * 0.3f, h * 0.8f, w * 0.7f, h * 0.92f, w, h * 0.84f)
                        lineTo(w, h); lineTo(0f, h); close()
                    }
                    drawPath(near, palette.hill)
                    for (i in 0 until 7) {
                        val fx = w * (0.07f + i * 0.145f)
                        val fy = h * (0.9f + (i % 2) * 0.03f)
                        drawFlower(Offset(fx + sway * 3f, fy), size.minDimension * 0.016f, FLOWER_COLORS[i % FLOWER_COLORS.size])
                    }
                }
            },
        content = content,
    )
}

private val FLOWER_COLORS = listOf(FruviColors.Strawberry, FruviColors.Lemon, Color.White, FruviColors.Grape, FruviColors.Orange)

fun DrawScope.drawFlower(center: Offset, r: Float, color: Color) {
    drawLine(FruviColors.LeafDark, center, center + Offset(0f, r * 3f), r * 0.45f)
    for (i in 0 until 5) {
        val a = i * 72f * (Math.PI / 180f).toFloat()
        drawCircle(color, r * 0.75f, center + Offset(cos(a) * r, sin(a) * r))
    }
    drawCircle(FruviColors.Lemon, r * 0.6f, center)
}

enum class ButtonStyle(val top: Color, val bottom: Color, val shadow: Color, val text: Color) {
    PRIMARY(Color(0xFF6BD66E), FruviColors.LeafDark, Color(0xFF1F6B2C), Color.White),
    ORANGE(Color(0xFFFFB55A), Color(0xFFF07A12), Color(0xFFB35500), Color.White),
    PINK(Color(0xFFFF8FA5), Color(0xFFE8456A), Color(0xFFA8243F), Color.White),
    BLUE(Color(0xFF7FD8FF), Color(0xFF2FA4DD), Color(0xFF1A6E99), Color.White),
    PURPLE(Color(0xFFB48CF0), Color(0xFF7A4FCF), Color(0xFF52309A), Color.White),
    CREAM(Color(0xFFFFFFFF), Color(0xFFFFEFCB), Color(0xFFD9B77A), FruviColors.Cocoa),
}

/** Chunky, tactile game button with a press-down animation and click sound. */
@Composable
fun GameButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.PRIMARY,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    height: Dp = 56.dp,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
) {
    val audio = LocalAudio.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val offset by animateFloatAsState(if (pressed) 1f else 0f, label = "press")
    val alpha = if (enabled) 1f else 0.45f
    Box(
        modifier
            .heightIn(min = height)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    audio.play(Sfx.BUTTON)
                    onClick()
                },
            )
            .drawBehind {
                val corner = CornerRadius(20.dp.toPx())
                val depth = 5.dp.toPx()
                drawRoundRect(style.shadow.copy(alpha = alpha), topLeft = Offset(0f, depth), size = Size(size.width, size.height - depth), cornerRadius = corner)
                val press = depth * offset
                drawRoundRect(
                    Brush.verticalGradient(listOf(style.top.copy(alpha = alpha), style.bottom.copy(alpha = alpha)), startY = press, endY = size.height - depth + press),
                    topLeft = Offset(0f, press), size = Size(size.width, size.height - depth), cornerRadius = corner,
                )
                drawRoundRect(
                    Color.White.copy(alpha = 0.28f * alpha),
                    topLeft = Offset(size.width * 0.06f, press + 4.dp.toPx()),
                    size = Size(size.width * 0.88f, (size.height - depth) * 0.32f),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                )
            }
            .padding(start = 18.dp, end = 18.dp, top = (4 * offset + 2).dp, bottom = (9 - 4 * offset).dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text,
                style = textStyle,
                color = style.text.copy(alpha = alpha),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Rounded content card with a soft border. */
@Composable
fun GameCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = Fruvi.palette.card,
    contentPadding: Dp = 16.dp,
    onClickLabel: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val audio = LocalAudio.current
    val shape = RoundedCornerShape(24.dp)
    var m = modifier
        .shadow(4.dp, shape, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
        .clip(shape)
        .background(color)
        .border(2.dp, Fruvi.palette.cardBorder, shape)
    if (onClick != null) m = m.clickable(role = Role.Button, onClickLabel = onClickLabel) { audio.play(Sfx.BUTTON); onClick() }
    Column(m.padding(contentPadding), content = content)
}

/** Screen chrome: back button, title, optional actions, and garden background. */
@Composable
fun FruviScaffold(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    background: @Composable BoxScope.(content: @Composable () -> Unit) -> Unit = { inner -> GardenBackground(showHills = false) { inner() } },
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.fillMaxSize()) {
        background {
            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onBack != null) {
                        RoundIconButton(onClick = onBack, contentDescription = stringResource(R.string.cd_back)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = FruviColors.Cocoa)
                        }
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(
                        title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Fruvi.palette.text,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    actions()
                }
                content()
            }
        }
    }
}

@Composable
fun RoundIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    content: @Composable () -> Unit,
) {
    val audio = LocalAudio.current
    Box(
        modifier
            .size(48.dp)
            .shadow(3.dp, CircleShape)
            .clip(CircleShape)
            .background(color)
            .border(2.dp, Color(0xFFFFE2A8), CircleShape)
            .clickable(role = Role.Button) { audio.play(Sfx.BUTTON); onClick() }
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun CoinIcon(modifier: Modifier = Modifier) {
    // A size set by the caller is applied first and wins; otherwise the icon is 22dp.
    Canvas(modifier.size(22.dp)) {
        val r = size.minDimension / 2f
        drawCircle(FruviColors.CoinDark, r, center + Offset(0f, r * 0.08f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE680), FruviColors.Coin), center - Offset(r * 0.3f, r * 0.3f), r * 1.4f), r * 0.9f, center)
        drawCircle(FruviColors.CoinDark.copy(alpha = 0.6f), r * 0.58f, center, style = Stroke(r * 0.12f))
        val leaf = Path().apply {
            moveTo(center.x, center.y + r * 0.35f)
            cubicTo(center.x - r * 0.45f, center.y, center.x - r * 0.1f, center.y - r * 0.45f, center.x, center.y - r * 0.35f)
            cubicTo(center.x + r * 0.1f, center.y - r * 0.45f, center.x + r * 0.45f, center.y, center.x, center.y + r * 0.35f)
        }
        drawPath(leaf, FruviColors.CoinDark.copy(alpha = 0.8f))
    }
}

@Composable
fun StatChip(text: String, modifier: Modifier = Modifier, contentDescription: String? = null, icon: @Composable () -> Unit) {
    val desc = contentDescription
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.92f))
            .border(2.dp, Color(0xFFFFE2A8), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .then(if (desc != null) Modifier.semantics(mergeDescendants = true) { this.contentDescription = desc } else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.titleSmall, color = FruviColors.Cocoa)
    }
}

@Composable
fun CoinChip(coins: Long, modifier: Modifier = Modifier) {
    StatChip(
        text = coins.toString(),
        modifier = modifier,
        contentDescription = androidx.compose.ui.res.pluralStringResource(R.plurals.cd_coins, coins.coerceIn(0, Int.MAX_VALUE.toLong()).toInt(), coins),
    ) { CoinIcon() }
}

@Composable
fun FruviProgressBar(progress: Float, modifier: Modifier = Modifier, color: Color = FruviColors.Leaf, track: Color = Color(0x33000000)) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), label = "progress")
    Canvas(modifier.height(14.dp)) {
        val corner = CornerRadius(size.height / 2f)
        drawRoundRect(track, cornerRadius = corner)
        if (animated > 0f) {
            drawRoundRect(
                Brush.horizontalGradient(listOf(color.copy(alpha = 0.85f), color)),
                size = Size(size.width * animated, size.height), cornerRadius = corner,
            )
            drawRoundRect(
                Color.White.copy(alpha = 0.35f),
                topLeft = Offset(size.height * 0.3f, size.height * 0.18f),
                size = Size((size.width * animated - size.height * 0.6f).coerceAtLeast(0f), size.height * 0.28f),
                cornerRadius = corner,
            )
        }
    }
}

@Composable
fun StarRow(stars: Int, modifier: Modifier = Modifier, max: Int = 3, size: Dp = 28.dp) {
    val desc = stringResource(R.string.cd_stars, stars, max)
    Row(modifier.semantics(mergeDescendants = true) { contentDescription = desc }) {
        for (i in 0 until max) {
            StarIcon(filled = i < stars, modifier = Modifier.size(size))
        }
    }
}

@Composable
fun StarIcon(filled: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val r = size.minDimension / 2f * 0.95f
        val p = Path()
        for (i in 0 until 10) {
            val rr = if (i % 2 == 0) r else r * 0.45f
            val a = (i * Math.PI / 5 - Math.PI / 2).toFloat()
            val pt = center + Offset(cos(a) * rr, sin(a) * rr)
            if (i == 0) p.moveTo(pt.x, pt.y) else p.lineTo(pt.x, pt.y)
        }
        p.close()
        if (filled) {
            drawPath(p, Brush.verticalGradient(listOf(Color(0xFFFFE680), FruviColors.Coin)))
            drawPath(p, FruviColors.CoinDark, style = Stroke(r * 0.12f))
        } else {
            drawPath(p, Color(0x33000000))
        }
    }
}

/** Game logo: rounded outlined wordmark with fruit accents. */
@Composable
fun FruviLogo(modifier: Modifier = Modifier, compact: Boolean = false) {
    val name = stringResource(R.string.app_name)
    Column(modifier.semantics(mergeDescendants = true) { contentDescription = name }, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FruitImage(FruitCatalog.require("strawberry").visual, null, Modifier.size(if (compact) 36.dp else 52.dp), rotation = -15f)
            OutlinedTitle(
                stringResource(R.string.logo_line_1),
                fontSize = if (compact) 34 else 52,
                fill = FruviColors.Strawberry,
            )
            FruitImage(FruitCatalog.require("orange").visual, null, Modifier.size(if (compact) 36.dp else 52.dp), rotation = 15f)
        }
        OutlinedTitle(stringResource(R.string.logo_line_2), fontSize = if (compact) 28 else 40, fill = FruviColors.Leaf)
    }
}

private val TitleLineHeight = androidx.compose.ui.text.style.LineHeightStyle(
    androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
    androidx.compose.ui.text.style.LineHeightStyle.Trim.Both,
)

@Composable
fun OutlinedTitle(text: String, fontSize: Int, fill: Color, modifier: Modifier = Modifier) {
    Box(modifier) {
        Text(
            text,
            style = TextStyle(
                fontFamily = BalooFamily, fontWeight = FontWeight.ExtraBold, fontSize = fontSize.sp,
                drawStyle = Stroke(width = fontSize / 4.5f), color = Color.White,
                lineHeight = (fontSize * 1.05f).sp, lineHeightStyle = TitleLineHeight,
            ),
        )
        Text(
            text,
            style = TextStyle(
                fontFamily = BalooFamily, fontWeight = FontWeight.ExtraBold, fontSize = fontSize.sp,
                brush = Brush.verticalGradient(listOf(fill.copy(alpha = 0.85f), fill)),
                lineHeight = (fontSize * 1.05f).sp, lineHeightStyle = TitleLineHeight,
            ),
        )
    }
}

@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier, fruitId: String = "pear", action: (@Composable () -> Unit)? = null) {
    Column(modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        FruitImage(FruitCatalog.require(fruitId).visual, null, Modifier.size(96.dp), rotation = -8f)
        Spacer(Modifier.height(12.dp))
        Text(message, style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.textMuted, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(12.dp))
            action()
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "loading")
    val bounce by transition.animateFloat(0.85f, 1.1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "b")
    val loading = stringResource(R.string.loading)
    Box(modifier.fillMaxSize().semantics { contentDescription = loading }, contentAlignment = Alignment.Center) {
        FruitImage(FruitCatalog.require("orange").visual, null, Modifier.size(72.dp).scale(bounce))
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleLarge, color = Fruvi.palette.text, modifier = modifier.padding(vertical = 6.dp))
}

/** Pill-shaped label used for rarity tags and statuses. */
@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier, textColor: Color = Color.White) {
    Text(
        text,
        modifier = modifier.clip(RoundedCornerShape(50)).background(color).padding(horizontal = 10.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelMedium,
        color = textColor,
        maxLines = 1,
    )
}
