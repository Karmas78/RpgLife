package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.data.AudiobookEntity
import com.karmas.rpglife.data.BookEntity
import com.karmas.rpglife.data.CourseEntity
import com.karmas.rpglife.data.GameEntity
import com.karmas.rpglife.data.GameOutcome
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.OutcomeDialog
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.RetroTextField
import com.karmas.rpglife.ui.components.RpgDialog
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.Tag
import com.karmas.rpglife.ui.components.XpBar
import com.karmas.rpglife.ui.components.formatDate
import com.karmas.rpglife.ui.components.formatMinutes
import com.karmas.rpglife.ui.components.parseNumber
import com.karmas.rpglife.ui.theme.RpgColors

@Composable
fun LibraryScreen(vm: GameViewModel) {
    val books by vm.books.collectAsStateWithLifecycle()
    val audiobooks by vm.audiobooks.collectAsStateWithLifecycle()
    val games by vm.games.collectAsStateWithLifecycle()
    val courses by vm.courses.collectAsStateWithLifecycle()
    var tab by remember { mutableStateOf("BOOK") }
    var showAdd by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf<GameOutcome?>(null) }
    var pagesDialog by remember { mutableStateOf<BookEntity?>(null) }
    var minutesDialog by remember { mutableStateOf<AudiobookEntity?>(null) }
    var progressDialog by remember { mutableStateOf<CourseEntity?>(null) }

    val tabs = listOf("BOOK" to "Libros", "AUDIOBOOK" to "Audiolibros", "GAME" to "Videojuegos", "COURSE" to "Cursos")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Biblioteca", style = MaterialTheme.typography.titleLarge, color = RpgColors.Gold)
            RetroButton("+ Nuevo", onClick = { showAdd = true })
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEach { (key, label) -> ChoiceTag(label, tab == key) { tab = key } }
        }
        Spacer(Modifier.height(10.dp))
        RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = RpgColors.Cyan) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("¿Cómo marcar un libro, audiolibro, juego o curso como terminado?", style = MaterialTheme.typography.titleSmall, color = RpgColors.Cyan)
                Text(
                    "1) Pulsa «+ Nuevo» y elige la pestaña correcta (Libros, Audiolibros, Videojuegos o Cursos).\n" +
                        "2) Si quieres, avanza con «+ Páginas», «+ Minutos» o «+ Avance».\n" +
                        "3) Pulsa «Marcar terminado» (o «Marcar completado» en Videojuegos).\n" +
                        "Al hacerlo recibes XP, se cierra la fecha de fin y se completan las misiones especiales relacionadas. " +
                        "Solo se puede otorgar la recompensa una vez por elemento.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RpgColors.Text
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        when (tab) {
            "BOOK" -> {
                if (books.isEmpty()) Text("Aún no hay libros. Pulsa «+ Nuevo» para agregar el primero y luego podrás marcarlo como terminado.", style = MaterialTheme.typography.bodySmall)
                books.forEach { book ->
                    val completed = book.status == "COMPLETED"
                    RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = if (completed) RpgColors.Green else RpgColors.GoldDim) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(book.title, style = MaterialTheme.typography.titleSmall, color = RpgColors.Text, modifier = Modifier.weight(1f))
                                Tag(if (completed) "TERMINADO" else "LEYENDO", if (completed) RpgColors.Green else RpgColors.Cyan)
                            }
                            if (book.author.isNotBlank()) Text(book.author, style = MaterialTheme.typography.bodySmall, color = RpgColors.Gold)
                            Spacer(Modifier.height(6.dp))
                            XpBar(
                                current = book.pagesRead,
                                max = if (book.totalPages > 0) book.totalPages else (book.pagesRead.coerceAtLeast(1)),
                                height = 10.dp,
                                showLabel = true,
                                color = RpgColors.Green
                            )
                            Text(
                                "Páginas: ${book.pagesRead}/${if (book.totalPages > 0) book.totalPages else "?"}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (book.startDate != null) Text("Inicio: ${formatDate(book.startDate)}", style = MaterialTheme.typography.labelSmall)
                            if (book.finishDate != null) Text("Fin: ${formatDate(book.finishDate)}", style = MaterialTheme.typography.labelSmall, color = RpgColors.Green)
                            if (book.notes.isNotBlank()) Text("Notas: ${book.notes}", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!completed) {
                                    RetroOutlinedButton("+ Páginas", onClick = { pagesDialog = book }, modifier = Modifier.weight(1f))
                                    RetroButton("Marcar terminado", onClick = { vm.completeBook(book.id) { outcome = it } }, modifier = Modifier.weight(1f))
                                }
                                RetroOutlinedButton("Eliminar", onClick = { vm.deleteBook(book) }, color = RpgColors.Red)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            "AUDIOBOOK" -> {
                if (audiobooks.isEmpty()) Text("Aún no hay audiolibros. Pulsa «+ Nuevo» para agregar uno y luego podrás marcarlo como terminado.", style = MaterialTheme.typography.bodySmall)
                audiobooks.forEach { item ->
                    val completed = item.status == "COMPLETED"
                    RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = if (completed) RpgColors.Green else RpgColors.GoldDim) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, color = RpgColors.Text, modifier = Modifier.weight(1f))
                                Tag(if (completed) "TERMINADO" else "ESCUCHANDO", if (completed) RpgColors.Green else RpgColors.Cyan)
                            }
                            Spacer(Modifier.height(6.dp))
                            XpBar(
                                current = item.listenedMinutes,
                                max = if (item.totalMinutes > 0) item.totalMinutes else item.listenedMinutes.coerceAtLeast(1),
                                height = 10.dp,
                                showLabel = true,
                                color = RpgColors.Green
                            )
                            Text("Tiempo: ${formatMinutes(item.listenedMinutes)} / ${if (item.totalMinutes > 0) formatMinutes(item.totalMinutes) else "?"}", style = MaterialTheme.typography.bodySmall)
                            if (item.finishDate != null) Text("Fin: ${formatDate(item.finishDate)}", style = MaterialTheme.typography.labelSmall, color = RpgColors.Green)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!completed) {
                                    RetroOutlinedButton("+ Minutos", onClick = { minutesDialog = item }, modifier = Modifier.weight(1f))
                                    RetroButton("Marcar terminado", onClick = { vm.completeAudiobook(item.id) { outcome = it } }, modifier = Modifier.weight(1f))
                                }
                                RetroOutlinedButton("Eliminar", onClick = { vm.deleteAudiobook(item) }, color = RpgColors.Red)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            "GAME" -> {
                if (games.isEmpty()) Text("Aún no hay videojuegos. Pulsa «+ Nuevo» para agregar uno y luego podrás marcarlo como completado.", style = MaterialTheme.typography.bodySmall)
                games.forEach { game ->
                    val completed = game.status == "COMPLETED"
                    RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = if (completed) RpgColors.Green else RpgColors.GoldDim) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(game.title, style = MaterialTheme.typography.titleSmall, color = RpgColors.Text, modifier = Modifier.weight(1f))
                                Tag(if (completed) "COMPLETADO" else "JUGANDO", if (completed) RpgColors.Green else RpgColors.Cyan)
                            }
                            if (game.platform.isNotBlank()) Text(game.platform, style = MaterialTheme.typography.bodySmall, color = RpgColors.Gold)
                            if (game.startDate != null) Text("Inicio: ${formatDate(game.startDate)}", style = MaterialTheme.typography.labelSmall)
                            if (game.finishDate != null) Text("Fin: ${formatDate(game.finishDate)}", style = MaterialTheme.typography.labelSmall, color = RpgColors.Green)
                            if (game.notes.isNotBlank()) Text("Notas: ${game.notes}", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!completed) {
                                    RetroButton("Marcar completado", onClick = { vm.completeGame(game.id) { outcome = it } }, modifier = Modifier.weight(1f))
                                }
                                RetroOutlinedButton("Eliminar", onClick = { vm.deleteGame(game) }, color = RpgColors.Red)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            "COURSE" -> {
                if (courses.isEmpty()) Text("Aún no hay cursos o proyectos. Pulsa «+ Nuevo» para agregar uno y luego podrás marcarlo como terminado.", style = MaterialTheme.typography.bodySmall)
                courses.forEach { course ->
                    val completed = course.status == "COMPLETED"
                    RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = if (completed) RpgColors.Green else RpgColors.GoldDim) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(course.title, style = MaterialTheme.typography.titleSmall, color = RpgColors.Text, modifier = Modifier.weight(1f))
                                Tag(if (completed) "TERMINADO" else "EN CURSO", if (completed) RpgColors.Green else RpgColors.Cyan)
                            }
                            if (course.description.isNotBlank()) Text(course.description, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(6.dp))
                            XpBar(current = course.progress, max = 100, height = 10.dp, showLabel = true, color = RpgColors.Green)
                            if (course.startDate != null) Text("Inicio: ${formatDate(course.startDate)}", style = MaterialTheme.typography.labelSmall)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!completed) {
                                    RetroOutlinedButton("+ Avance", onClick = { progressDialog = course }, modifier = Modifier.weight(1f))
                                    RetroButton("Marcar terminado", onClick = { vm.completeCourse(course.id) { outcome = it } }, modifier = Modifier.weight(1f))
                                }
                                RetroOutlinedButton("Eliminar", onClick = { vm.deleteCourse(course) }, color = RpgColors.Red)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    if (showAdd) {
        AddLibraryDialog(
            kind = tab,
            onDismiss = { showAdd = false },
            onSave = { title, extra, number ->
                when (tab) {
                    "BOOK" -> vm.addBook(title, extra, number, "")
                    "AUDIOBOOK" -> vm.addAudiobook(title, number)
                    "GAME" -> vm.addGame(title, extra, "")
                    "COURSE" -> vm.addCourse(title, extra)
                }
                showAdd = false
            }
        )
    }

    pagesDialog?.let { book ->
        NumberDialog(
            title = "Páginas leídas de ${book.title}",
            label = "Páginas leídas",
            initial = book.pagesRead,
            onDismiss = { pagesDialog = null },
            onConfirm = { value ->
                vm.updateBook(book.copy(pagesRead = value))
                pagesDialog = null
            }
        )
    }
    minutesDialog?.let { item ->
        NumberDialog(
            title = "Minutos escuchados de ${item.title}",
            label = "Minutos escuchados",
            initial = item.listenedMinutes,
            onDismiss = { minutesDialog = null },
            onConfirm = { value ->
                vm.updateAudiobook(item.copy(listenedMinutes = value))
                minutesDialog = null
            }
        )
    }
    progressDialog?.let { course ->
        NumberDialog(
            title = "Avance de ${course.title}",
            label = "Progreso (%)",
            initial = course.progress,
            max = 100,
            onDismiss = { progressDialog = null },
            onConfirm = { value ->
                vm.updateCourse(course.copy(progress = value.coerceIn(0, 100)))
                progressDialog = null
            }
        )
    }

    OutcomeDialog(outcome, onDismiss = { outcome = null })
}

@Composable
private fun AddLibraryDialog(
    kind: String,
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }
    var numberText by remember { mutableStateOf("") }
    val titleLabel = when (kind) {
        "BOOK" -> "Título del libro"
        "AUDIOBOOK" -> "Título del audiolibro"
        "GAME" -> "Nombre del videojuego"
        else -> "Nombre del curso o proyecto"
    }
    val extraLabel = when (kind) {
        "BOOK" -> "Autor"
        "GAME" -> "Plataforma"
        "COURSE" -> "Descripción"
        else -> ""
    }
    val numberLabel = when (kind) {
        "BOOK" -> "Páginas totales"
        "AUDIOBOOK" -> "Duración total (minutos)"
        else -> ""
    }
    RpgDialog(title = "Nuevo registro", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RetroTextField(title, { if (it.length <= 60) title = it }, titleLabel, Modifier.fillMaxWidth())
            if (extraLabel.isNotBlank()) {
                RetroTextField(extra, { if (it.length <= 120) extra = it }, extraLabel, Modifier.fillMaxWidth())
            }
            if (numberLabel.isNotBlank()) {
                RetroTextField(numberText, { numberText = it.filter(Char::isDigit) }, numberLabel, Modifier.fillMaxWidth())
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RetroOutlinedButton("Cancelar", onClick = onDismiss, modifier = Modifier.weight(1f))
                RetroButton(
                    "Guardar",
                    onClick = { onSave(title, extra, parseNumber(numberText, 0)) },
                    modifier = Modifier.weight(1f),
                    enabled = title.isNotBlank()
                )
            }
        }
    }
}

@Composable
private fun NumberDialog(
    title: String,
    label: String,
    initial: Int,
    max: Int? = null,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var text by remember { mutableStateOf(initial.toString()) }
    RpgDialog(title = title, onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RetroTextField(text, { text = it.filter(Char::isDigit) }, label, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RetroOutlinedButton("Cancelar", onClick = onDismiss, modifier = Modifier.weight(1f))
                RetroButton(
                    "Guardar",
                    onClick = {
                        var value = parseNumber(text, initial)
                        if (max != null) value = value.coerceIn(0, max)
                        onConfirm(value)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
