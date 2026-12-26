package com.karmas.rpglife.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.karmas.rpglife.R
import com.karmas.rpglife.data.Categories
import com.karmas.rpglife.data.GameOutcome
import com.karmas.rpglife.data.ItemType
import com.karmas.rpglife.domain.JobSystem
import com.karmas.rpglife.data.Rarity
import com.karmas.rpglife.ui.SoundHelper
import com.karmas.rpglife.ui.theme.PressStartFamily
import com.karmas.rpglife.ui.theme.RpgColors
import com.karmas.rpglife.ui.theme.VT323Family
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun PixelSprite(resId: Int, modifier: Modifier = Modifier, contentDescription: String? = null) {
    Image(
        painter = painterResource(resId),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

@Composable
fun RetroPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = RpgColors.GoldDim,
    padding: Dp = 12.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(RpgColors.Panel)
            .border(2.dp, borderColor)
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, RpgColors.Panel3)
                .padding(padding)
        ) {
            content()
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(top = 6.dp, bottom = 6.dp),
        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
        color = RpgColors.Gold
    )
}

@Composable
fun RetroButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = RpgColors.Gold,
    textColor: Color = RpgColors.Ink
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(0.dp),
        border = BorderStroke(2.dp, if (enabled) RpgColors.Ink.copy(alpha = 0.45f) else RpgColors.Panel3),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = textColor,
            disabledContainerColor = RpgColors.Panel3,
            disabledContentColor = RpgColors.Muted
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            color = if (enabled) textColor else RpgColors.Muted,
            fontFamily = PressStartFamily,
            fontSize = 10.sp,
            lineHeight = 15.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun RetroOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = RpgColors.Gold
) {
    // Color de texto aclarado para rojo: sobre fondo oscuro el rojo puro pierde contraste.
    val labelColor = if (color == RpgColors.Red) Color(0xFFFF9B9B) else color
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(0.dp),
        border = BorderStroke(2.dp, if (enabled) color else RpgColors.Panel3),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = RpgColors.Panel2,
            contentColor = labelColor,
            disabledContainerColor = RpgColors.Panel,
            disabledContentColor = RpgColors.Muted
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = if (enabled) labelColor else RpgColors.Muted,
            fontFamily = PressStartFamily,
            fontSize = 9.sp,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun XpBar(
    current: Int,
    max: Int,
    modifier: Modifier = Modifier,
    color: Color = RpgColors.Green,
    height: Dp = 12.dp,
    showLabel: Boolean = false
) {
    val fraction = if (max <= 0) 0f else (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .background(RpgColors.Panel3)
                .border(1.dp, RpgColors.GoldDim)
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(height - 4.dp)
                    .background(color)
            )
        }
        if (showLabel) {
            Text(
                text = "$current / $max",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = RpgColors.Muted,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun RetroTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontFamily = VT323Family, fontSize = 18.sp) },
        modifier = modifier,
        singleLine = singleLine,
        enabled = enabled,
        textStyle = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(0.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = RpgColors.Text,
            unfocusedTextColor = RpgColors.Text,
            focusedBorderColor = RpgColors.Gold,
            unfocusedBorderColor = RpgColors.GoldDim,
            focusedLabelColor = RpgColors.Gold,
            unfocusedLabelColor = RpgColors.Muted,
            cursorColor = RpgColors.Gold,
            disabledTextColor = RpgColors.Muted,
            disabledBorderColor = RpgColors.Panel3
        )
    )
}

@Composable
fun RpgDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = RpgColors.Gold) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = title,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = RpgColors.Gold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                content()
            }
        }
    }
}

@Composable
fun OutcomeDialog(outcome: GameOutcome?, onDismiss: () -> Unit, onUndo: (() -> Unit)? = null) {
    if (outcome == null) return
    val context = LocalContext.current
    var appeared by remember(outcome) { mutableStateOf(false) }
    LaunchedEffect(outcome) {
        SoundHelper.playOutcome(context, outcome)
        appeared = false
        delay(30)
        appeared = true
    }
    val scale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.55f,
        animationSpec = tween(durationMillis = 450),
        label = "levelUpScale"
    )
    RpgDialog(title = "Resultado de la aventura", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(outcome.message, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
            if (outcome.xpAwarded > 0) {
                Text("+${outcome.xpAwarded} XP", fontFamily = PressStartFamily, fontSize = 15.sp, color = RpgColors.Green)
            } else if (outcome.xpAwarded < 0) {
                Text("${outcome.xpAwarded} XP", fontFamily = PressStartFamily, fontSize = 15.sp, color = RpgColors.Orange)
            }
            if (outcome.breakdown.isNotBlank()) {
                Text(outcome.breakdown, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
            }
            if (outcome.leveledUp) {
                Text(
                    "¡SUBISTE AL NIVEL ${outcome.newLevel}!",
                    fontFamily = PressStartFamily,
                    fontSize = 13.sp,
                    color = RpgColors.Gold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            alpha = scale.coerceIn(0f, 1f)
                        }
                        .padding(vertical = 6.dp),
                    textAlign = TextAlign.Center
                )
            }
            if (outcome.jobChangedTo != null) {
                Text(
                    "¡CAMBIO DE PROFESIÓN!",
                    fontFamily = PressStartFamily,
                    fontSize = 12.sp,
                    color = RpgColors.Cyan,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    "Ahora eres ${outcome.jobChangedTo}",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                    color = RpgColors.Gold
                )
            }
            if (outcome.questsCompleted.isNotEmpty()) {
                Text("Misiones completadas:", style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
                outcome.questsCompleted.forEach {
                    Text("• $it", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = RpgColors.Cyan)
                }
            }
            if (outcome.achievementsUnlocked.isNotEmpty()) {
                Text("Logros desbloqueados:", style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
                outcome.achievementsUnlocked.forEach {
                    Text("• $it", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = RpgColors.Gold)
                }
            }
            if (outcome.surpriseItem != null) {
                Text("¡Recompensa sorpresa!", style = androidx.compose.material3.MaterialTheme.typography.titleSmall, color = RpgColors.Purple)
                Text("• ${outcome.surpriseItem}", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = RpgColors.Purple)
            }
            Spacer(Modifier.height(6.dp))
            if (onUndo != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RetroButton(
                        "Deshacer registro",
                        onClick = onUndo,
                        modifier = Modifier.weight(1f),
                        color = RpgColors.Red,
                        textColor = RpgColors.Text
                    )
                    RetroButton("Continuar", onClick = onDismiss, modifier = Modifier.weight(1f))
                }
            } else {
                RetroButton("Continuar", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = RpgColors.Muted)
        Text(value, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge, color = RpgColors.Text)
    }
}

@Composable
fun Tag(text: String, color: Color = RpgColors.Gold) {
    Text(
        text = text,
        color = color,
        fontFamily = PressStartFamily,
        fontSize = 8.sp,
        lineHeight = 12.sp,
        modifier = Modifier
            .border(1.dp, color)
            .padding(horizontal = 5.dp, vertical = 3.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

fun categoryIcon(category: String): Int = when (category) {
    Categories.FISICA -> R.drawable.ic_skill_vitalidad
    Categories.APRENDIZAJE -> R.drawable.ic_skill_intelecto
    Categories.LECTURA -> R.drawable.ic_book
    Categories.AUDIOLIBROS -> R.drawable.ic_audio
    Categories.ENTRETENIMIENTO -> R.drawable.ic_game
    Categories.CREATIVIDAD -> R.drawable.ic_skill_creatividad
    Categories.EXPLORACION -> R.drawable.ic_skill_exploracion
    Categories.DESCANSO -> R.drawable.ic_category_rest
    else -> R.drawable.ic_skill_disciplina
}

fun itemIcon(type: String): Int = when (type) {
    ItemType.TITLE -> R.drawable.ic_title
    ItemType.COSMETIC -> R.drawable.ic_cosmetic
    ItemType.MEDAL -> R.drawable.ic_medal
    ItemType.RELIC -> R.drawable.ic_relic
    ItemType.BOOK -> R.drawable.ic_book
    ItemType.EQUIPMENT -> R.drawable.ic_activity
    else -> R.drawable.ic_collectible
}

fun rarityColor(rarity: String): Color = when (rarity) {
    Rarity.COMUN -> RpgColors.Muted
    Rarity.RARO -> RpgColors.Blue
    Rarity.EPICO -> RpgColors.Purple
    Rarity.LEGENDARIO -> RpgColors.Orange
    else -> RpgColors.Muted
}

fun formatDateTime(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(millis))

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(millis))

fun formatMinutes(total: Int): String {
    if (total < 60) return "$total min"
    val h = total / 60
    val m = total % 60
    return if (m == 0) "${h}h" else "${h}h ${m}m"
}

fun parseNumber(text: String, default: Int = 0): Int = text.filter { it.isDigit() }.toIntOrNull() ?: default

fun appearanceSprite(index: Int): Int = when (index.coerceIn(0, 3)) {
    0 -> R.drawable.sprite_warrior
    1 -> R.drawable.sprite_mage
    2 -> R.drawable.sprite_rogue
    else -> R.drawable.sprite_priest
}

fun portraitSprite(index: Int): Int = when (index.coerceIn(0, 3)) {
    0 -> R.drawable.portrait_warrior
    1 -> R.drawable.portrait_mage
    2 -> R.drawable.portrait_rogue
    else -> R.drawable.portrait_priest
}


// ---------------- Evolución visual del personaje ----------------
fun evolutionTier(level: Int): Int = when {
    level >= 75 -> 4
    level >= 50 -> 3
    level >= 25 -> 2
    level >= 10 -> 1
    else -> 0
}

fun evolutionTierName(tier: Int): String = when (tier.coerceIn(0, 4)) {
    0 -> "Aprendiz"
    1 -> "Veterano"
    2 -> "Leyenda"
    3 -> "Mítico"
    else -> "Eterno"
}

fun evolutionTierColor(tier: Int): Color = when (tier.coerceIn(0, 4)) {
    0 -> RpgColors.Muted
    1 -> RpgColors.Gold
    2 -> RpgColors.Cyan
    3 -> RpgColors.Purple
    else -> RpgColors.Orange
}

@Composable
fun HeroSprite(characterClass: String, level: Int, rebirths: Int = 0, modifier: Modifier = Modifier) {
    val job = JobSystem.jobFor(characterClass, level, rebirths)
    val prestigeTier = when {
        rebirths >= 2 -> 4
        rebirths >= 1 -> 2
        else -> 0
    }
    val tier = maxOf(evolutionTier(level), prestigeTier)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (tier >= 1) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(evolutionTierColor(tier).copy(alpha = 0.30f), Color.Transparent)
                        )
                    )
            )
        }
        PixelSprite(jobSpriteRes(job.spriteKey), Modifier.fillMaxSize())
        if (tier >= 2) PixelSprite(R.drawable.sprite_aura, Modifier.fillMaxSize())
        if (tier >= 4) PixelSprite(R.drawable.sprite_wings, Modifier.fillMaxSize())
        if (tier >= 3) PixelSprite(R.drawable.sprite_crown, Modifier.fillMaxSize())
    }
}

fun jobSpriteRes(key: String): Int = when (key) {
    "novice" -> R.drawable.sprite_novice
    "high_novice" -> R.drawable.sprite_high_novice
    "warrior" -> R.drawable.sprite_warrior
    "mage" -> R.drawable.sprite_mage
    "rogue" -> R.drawable.sprite_rogue
    "priest" -> R.drawable.sprite_priest
    "warrior_s2" -> R.drawable.sprite_warrior_s2
    "warrior_s3" -> R.drawable.sprite_warrior_s3
    "mage_s2" -> R.drawable.sprite_mage_s2
    "mage_s3" -> R.drawable.sprite_mage_s3
    "rogue_s2" -> R.drawable.sprite_rogue_s2
    "rogue_s3" -> R.drawable.sprite_rogue_s3
    "priest_s2" -> R.drawable.sprite_priest_s2
    "priest_s3" -> R.drawable.sprite_priest_s3
    else -> R.drawable.sprite_warrior
}

// ---------------- Aldea progresiva ----------------
fun villageThresholds(): List<Long> = listOf(0L, 200L, 500L, 1000L, 2000L, 3500L, 5000L, 8000L, 12000L, 20000L)

fun villageLevelFor(totalXp: Long): Int {
    val thresholds = villageThresholds()
    var level = 1
    for (i in thresholds.indices) {
        if (totalXp >= thresholds[i]) level = i + 1
    }
    return level.coerceIn(1, 10)
}

fun villageNextThreshold(totalXp: Long): Long? {
    val thresholds = villageThresholds()
    return thresholds.firstOrNull { it > totalXp }
}

fun villageSprite(level: Int): Int = when (level.coerceIn(1, 10)) {
    1 -> R.drawable.village_1
    2 -> R.drawable.village_2
    3 -> R.drawable.village_3
    4 -> R.drawable.village_4
    5 -> R.drawable.village_5
    6 -> R.drawable.village_6
    7 -> R.drawable.village_7
    8 -> R.drawable.village_8
    9 -> R.drawable.village_9
    else -> R.drawable.village_10
}
