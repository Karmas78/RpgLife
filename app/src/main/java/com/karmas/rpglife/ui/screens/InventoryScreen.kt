package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.data.InventoryItemEntity
import com.karmas.rpglife.data.ItemType
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.PixelSprite
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RpgDialog
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.Tag
import com.karmas.rpglife.ui.components.itemIcon
import com.karmas.rpglife.ui.components.rarityColor
import com.karmas.rpglife.ui.theme.RpgColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InventoryScreen(vm: GameViewModel) {
    val inventory by vm.inventory.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<InventoryItemEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .padding(12.dp)
    ) {
        SectionTitle("Inventario")
        Text(
            "Objetos desbloqueados: ${inventory.count { it.unlocked }} / ${inventory.size}. " +
                "Los títulos y cosméticos se pueden equipar.",
            style = MaterialTheme.typography.bodySmall,
            color = RpgColors.Muted
        )
        Spacer(Modifier.height(10.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(inventory, key = { it.id }) { item ->
                val borderColor = if (item.equipped) RpgColors.Gold else rarityColor(item.rarity)
                Column(
                    modifier = Modifier
                        .background(RpgColors.Panel)
                        .border(if (item.equipped) 2.dp else 1.dp, borderColor)
                        .clickable { selected = item }
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PixelSprite(
                        resId = itemIcon(item.type),
                        modifier = Modifier.size(50.dp),
                        contentDescription = item.name
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        item.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (item.unlocked) RpgColors.Text else RpgColors.Muted,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (item.unlocked) item.rarity else "BLOQUEADO",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.unlocked) rarityColor(item.rarity) else RpgColors.Muted
                    )
                }
            }
        }
    }

    selected?.let { item ->
        val current = inventory.firstOrNull { it.id == item.id } ?: item
        RpgDialog(title = current.name, onDismiss = { selected = null }) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                PixelSprite(
                    resId = itemIcon(current.type),
                    modifier = Modifier.size(84.dp),
                    contentDescription = current.name
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Tag(current.type, RpgColors.Cyan)
                    Tag(current.rarity, rarityColor(current.rarity))
                }
                Spacer(Modifier.height(8.dp))
                Text(current.description, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (current.unlocked) "Desbloqueado" else "Cómo desbloquearlo: ${current.unlockCondition}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (current.unlocked) RpgColors.Green else RpgColors.Orange
                )
                Spacer(Modifier.height(12.dp))
                if (current.unlocked && (current.type == ItemType.TITLE || current.type == ItemType.COSMETIC)) {
                    if (current.equipped) {
                        RetroOutlinedButton(
                            "Desequipar",
                            onClick = { vm.unequipItem(current.id); selected = null },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        RetroButton(
                            "Equipar",
                            onClick = { vm.equipItem(current.id); selected = null },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                RetroOutlinedButton("Cerrar", onClick = { selected = null }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
