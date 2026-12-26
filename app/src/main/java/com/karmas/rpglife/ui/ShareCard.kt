package com.karmas.rpglife.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.karmas.rpglife.data.CharacterClass
import com.karmas.rpglife.data.CharacterEntity
import com.karmas.rpglife.domain.StatsSnapshot
import com.karmas.rpglife.ui.components.evolutionTierName
import com.karmas.rpglife.ui.components.evolutionTier
import com.karmas.rpglife.ui.components.formatMinutes
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ShareCard {

    fun shareWeekly(context: Context, character: CharacterEntity, stats: StatsSnapshot): Result<Unit> {
        return try {
            val bitmap = render(context, character, stats)
            val dir = File(context.filesDir, "share").apply { mkdirs() }
            val file = File(dir, "rpg-life-resumen-semanal.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Compartir resumen semanal").apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun render(context: Context, character: CharacterEntity, stats: StatsSnapshot): Bitmap {
        val w = 1080
        val h = 1350
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bg = Color.parseColor("#0E0C18")
        val panel = Color.parseColor("#1A1730")
        val panel2 = Color.parseColor("#241F38")
        val gold = Color.parseColor("#F0C060")
        val goldDim = Color.parseColor("#B98A35")
        val text = Color.parseColor("#F4F0E6")
        val muted = Color.parseColor("#A9A3C2")
        val green = Color.parseColor("#6FD08C")
        val cyan = Color.parseColor("#57D8D0")
        val purple = Color.parseColor("#8B5FD6")
        canvas.drawColor(bg)

        fun paint(color: Int, size: Float, bold: Boolean = false): Paint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                textSize = size
                typeface = if (bold) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }

        // marco
        val frame = Paint().apply { style = Paint.Style.STROKE; strokeWidth = 10f; color = gold }
        canvas.drawRect(24f, 24f, w - 24f, h - 24f, frame)
        val inner = Paint().apply { style = Paint.Style.STROKE; strokeWidth = 3f; color = goldDim }
        canvas.drawRect(44f, 44f, w - 44f, h - 44f, inner)

        var y = 130f
        val center = Paint.Align.CENTER
        val title = paint(gold, 64f, true).apply { textAlign = center }
        canvas.drawText("RPG LIFE", w / 2f, y, title)
        y += 60f
        val subtitle = paint(text, 36f, false).apply { textAlign = center }
        canvas.drawText("Resumen semanal", w / 2f, y, subtitle)
        y += 70f

        // Personaje
        val rounded = Paint().apply { color = panel }
        canvas.drawRoundRect(RectF(80f, y, w - 80f, y + 170f), 0f, 0f, rounded)
        val border = Paint().apply { style = Paint.Style.STROKE; strokeWidth = 4f; color = goldDim }
        canvas.drawRect(80f, y, w - 80f, y + 170f, border)
        val name = paint(text, 48f, true)
        canvas.drawText(character.name, 120f, y + 70f, name)
        val tier = evolutionTier(character.level)
        val identity = paint(gold, 30f, false)
        canvas.drawText(
            "${CharacterClass.displayName(character.characterClass)} · Nivel ${character.level} · ${evolutionTierName(tier)}",
            120f, y + 125f, identity
        )
        val xpLabel = paint(muted, 26f, false).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("XP total ${character.totalXp}", w - 120f, y + 125f, xpLabel)
        y += 220f

        // Estadísticas principales
        val currentWeek = stats.weeks.last()
        val boxes = listOf(
            Triple("MINUTOS", formatMinutes(currentWeek.minutes), cyan),
            Triple("SESIONES", currentWeek.sessions.toString(), gold),
            Triple("XP", currentWeek.xp.toString(), green),
            Triple("RACHA", "${stats.currentStreak} días", purple)
        )
        val boxW = (w - 160f - 3 * 20f) / 4f
        boxes.forEachIndexed { idx, (label, value, color) ->
            val x = 80f + idx * (boxW + 20f)
            canvas.drawRect(x, y, x + boxW, y + 150f, Paint().apply { this.color = panel2 })
            canvas.drawRect(x, y, x + boxW, y + 150f, border)
            val p = paint(color, 34f, true).apply { textAlign = center }
            canvas.drawText(value, x + boxW / 2f, y + 85f, p)
            val lp = paint(muted, 20f, false).apply { textAlign = center }
            canvas.drawText(label, x + boxW / 2f, y + 125f, lp)
        }
        y += 215f

        // Semana: 7 barras
        val weekLabel = paint(gold, 30f, true)
        canvas.drawText("ÚLTIMOS 7 DÍAS", 100f, y, weekLabel)
        y += 35f
        val days = stats.days.takeLast(7)
        val maxMinutes = days.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
        val chartTop = y + 40f
        val chartBottom = y + 330f
        val barAreaW = w - 200f
        val slot = barAreaW / 7f
        days.forEachIndexed { idx, day ->
            val cx = 100f + slot * idx + slot / 2f
            val fraction = if (day.minutes <= 0) 0.04f else (day.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.08f, 1f)
            val barH = (chartBottom - chartTop) * fraction
            val left = cx - 34f
            val top = chartBottom - barH
            canvas.drawRect(left, top, cx + 34f, chartBottom, Paint().apply { color = if (day.minutes > 0) cyan else panel2 })
            canvas.drawRect(left, top, cx + 34f, chartBottom, border)
            val valuePaint = paint(text, 24f, false).apply { textAlign = center }
            canvas.drawText(day.minutes.toString(), cx, top - 12f, valuePaint)
            val dayLabel = paint(muted, 22f, false).apply { textAlign = center }
            canvas.drawText(
                SimpleDateFormat("EEE", Locale("es")).format(Date(day.date.toEpochDay() * 86400000L)),
                cx, chartBottom + 34f, dayLabel
            )
        }
        y = chartBottom + 90f

        // Detalles
        val bestDay = days.maxByOrNull { it.minutes }
        val detail = paint(text, 28f, false)
        canvas.drawText(
            "Mejor día de la semana: ${bestDay?.let { "${it.minutes} min" } ?: "—"}",
            100f, y, detail
        )
        y += 46f
        val topCategory = stats.categories.firstOrNull()
        canvas.drawText(
            "Categoría favorita: ${topCategory?.category ?: "—"} (${topCategory?.minutes ?: 0} min)",
            100f, y, detail
        )
        y += 46f
        canvas.drawText("Mejor racha: ${stats.bestStreak} días · Sesiones totales: ${stats.totalSessions}", 100f, y, detail)
        y += 46f
        canvas.drawText("Días activos: ${stats.activeDays} · Promedio por sesión: ${stats.avgSessionMinutes.toInt()} min", 100f, y, detail)

        // Pie
        val footer = paint(muted, 26f, false).apply { textAlign = center }
        canvas.drawText("Tu vida real es la aventura", w / 2f, h - 90f, footer)
        val footer2 = paint(gold, 22f, true).apply { textAlign = center }
        canvas.drawText("RPG LIFE", w / 2f, h - 55f, footer2)
        return bitmap
    }
}
