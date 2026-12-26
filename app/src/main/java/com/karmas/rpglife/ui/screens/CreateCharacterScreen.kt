package com.karmas.rpglife.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.karmas.rpglife.R
import com.karmas.rpglife.data.CharacterClass
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.PixelSprite
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.RetroTextField
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.appearanceSprite
import com.karmas.rpglife.ui.components.portraitSprite
import com.karmas.rpglife.ui.theme.RpgColors

@Composable
fun CreateCharacterScreen(vm: GameViewModel) {
    var name by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf(CharacterClass.WARRIOR) }
    var appearance by remember { mutableIntStateOf(0) }
    val classes = CharacterClass.all

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .border(2.dp, RpgColors.GoldDim)
        ) {
            Image(
                painter = painterResource(R.drawable.bg_scene),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(RpgColors.Background.copy(alpha = 0.35f))
            )
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("RPG LIFE", style = MaterialTheme.typography.displaySmall, color = RpgColors.Gold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Tu vida real es la aventura",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RpgColors.Text
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        SectionTitle("1. Elige tu clase")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            classes.take(2).forEachIndexed { index, cls ->
                ClassCard(
                    cls = cls,
                    selected = selectedClass == cls,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectedClass = cls
                        appearance = index
                    }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            classes.drop(2).forEachIndexed { index, cls ->
                ClassCard(
                    cls = cls,
                    selected = selectedClass == cls,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectedClass = cls
                        appearance = index + 2
                    }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionTitle("2. Apariencia")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 0..3) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(RpgColors.Panel)
                        .border(if (appearance == i) 2.dp else 1.dp, if (appearance == i) RpgColors.Gold else RpgColors.Panel3)
                        .clickable { appearance = i }
                        .padding(4.dp)
                ) {
                    PixelSprite(
                        resId = appearanceSprite(i),
                        modifier = Modifier.fillMaxSize(),
                        contentDescription = "Apariencia ${i + 1}"
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionTitle("3. Tu nombre de héroe")
        RetroTextField(
            value = name,
            onValueChange = { if (it.length <= 20) name = it },
            label = "Nombre (máx. 20)",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "El personaje no avanza combatiendo monstruos: avanza contigo. " +
                    "Cada actividad real te da experiencia, sube tu nivel y desarrolla tus habilidades. " +
                    "Funciona sin conexión y tus datos se guardan solo en este dispositivo.",
                style = MaterialTheme.typography.bodySmall,
                color = RpgColors.Muted
            )
        }
        Spacer(Modifier.height(16.dp))
        RetroButton(
            text = "Comenzar aventura",
            onClick = { vm.createCharacter(name, selectedClass, appearance) },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ClassCard(
    cls: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .background(RpgColors.Panel)
            .border(if (selected) 2.dp else 1.dp, if (selected) RpgColors.Gold else RpgColors.Panel3)
            .clickable { onClick() }
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val portrait = when (cls) {
            CharacterClass.WARRIOR -> portraitSprite(0)
            CharacterClass.MAGE -> portraitSprite(1)
            CharacterClass.ROGUE -> portraitSprite(2)
            else -> portraitSprite(3)
        }
        PixelSprite(
            resId = portrait,
            modifier = Modifier
                .size(88.dp)
                .border(1.dp, if (selected) RpgColors.Gold else RpgColors.GoldDim),
            contentDescription = CharacterClass.displayName(cls)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            CharacterClass.displayName(cls),
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) RpgColors.Gold else RpgColors.Text,
            textAlign = TextAlign.Center
        )
        Text(
            CharacterClass.description(cls),
            style = MaterialTheme.typography.labelMedium,
            color = RpgColors.Muted,
            textAlign = TextAlign.Center
        )
    }
}
