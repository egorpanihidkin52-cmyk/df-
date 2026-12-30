package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.formatRub
import com.example.core.formatTimestampRu
import com.example.core.safeOpenHttpsUrl
import com.example.data.model.FavoriteItem
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NeonSurfaceCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.SpBgPrimary
import com.example.ui.theme.SpBgSecondary
import com.example.ui.theme.SpPurpleGlow
import com.example.ui.theme.SpPurplePrimary
import com.example.ui.theme.SpSuccess
import com.example.ui.theme.SpTextSecondary

@Composable
fun FavoritesScreen(
    favoritesState: UiState<List<FavoriteItem>>,
    onToggleAlert: (FavoriteItem, Boolean) -> Unit,
    onRemove: (String) -> Unit,
    onAddManual: (String, String, String, String, Long, Long, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    val items = (favoritesState as? UiState.Success)?.data.orEmpty()

    Scaffold(
        containerColor = SpBgPrimary,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = SpPurplePrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("favorites_add_fab")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Добавить товар в отслеживание")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(SpBgPrimary)
                .padding(innerPadding)
                .testTag("favorites_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Избранное и отслеживание цен", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Сохраняйте товары и включайте уведомления о снижении стоимости.", style = MaterialTheme.typography.bodySmall, color = SpTextSecondary)
                }
            }

            if (items.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.FavoriteBorder,
                        title = "Список избранного пуст",
                        description = "Добавьте товар из каталога или сохраните интересующую модель вручную для отслеживания целевой цены.",
                        actionLabel = "Добавить товар вручную",
                        onAction = { showAddDialog = true }
                    )
                }
            } else {
                items(items, key = { it.id }) { fav ->
                    val reachedTarget = fav.trackedPriceRub > 0L && fav.targetPriceRub > 0L && fav.trackedPriceRub <= fav.targetPriceRub
                    NeonSurfaceCard(modifier = Modifier.fillMaxWidth(), glow = reachedTarget) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StatusPill(label = fav.category.ifBlank { "Товар" })
                                        if (reachedTarget) {
                                            StatusPill(label = "Цена достигнута!", isSuccess = true)
                                        }
                                    }
                                    Text(fav.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text(
                                        text = listOf(fav.brand, fav.storeName).filter { it.isNotBlank() }.joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SpPurpleGlow
                                    )
                                }
                                IconButton(onClick = { onRemove(fav.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, "Удалить из избранного", tint = SpTextSecondary)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Текущая цена", style = MaterialTheme.typography.labelSmall, color = SpTextSecondary)
                                    Text(formatRub(fav.trackedPriceRub), style = MaterialTheme.typography.titleMedium, color = SpSuccess)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Целевая цена", style = MaterialTheme.typography.labelSmall, color = SpTextSecondary)
                                    Text(formatRub(fav.targetPriceRub), style = MaterialTheme.typography.titleMedium, color = SpPurpleGlow)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(
                                        imageVector = if (fav.alertEnabled) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                                        contentDescription = null,
                                        tint = if (fav.alertEnabled) SpPurpleGlow else SpTextSecondary
                                    )
                                    Text("Уведомление о снижении", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                }
                                Switch(
                                    checked = fav.alertEnabled,
                                    onCheckedChange = { onToggleAlert(fav, it) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SpPurplePrimary)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Обновлено: ${formatTimestampRu(fav.updatedAt)}", style = MaterialTheme.typography.labelSmall, color = SpTextSecondary)
                                if (!fav.productUrl.isNullOrBlank()) {
                                    IconButton(onClick = { safeOpenHttpsUrl(context, fav.productUrl) }) {
                                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, "Открыть ссылку", tint = SpPurpleGlow)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var brand by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Смартфоны") }
        var store by remember { mutableStateOf("") }
        var currentPrice by remember { mutableStateOf("") }
        var targetPrice by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SpBgSecondary,
            title = { Text("Добавить в отслеживание", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название товара *") }, singleLine = true)
                    OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Бренд") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Категория") }, singleLine = true)
                    OutlinedTextField(value = store, onValueChange = { store = it }, label = { Text("Магазин") }, singleLine = true)
                    OutlinedTextField(
                        value = currentPrice,
                        onValueChange = { currentPrice = it.filter(Char::isDigit) },
                        label = { Text("Текущая цена (₽)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = targetPrice,
                        onValueChange = { targetPrice = it.filter(Char::isDigit) },
                        label = { Text("Целевая цена (₽)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("HTTPS-ссылка (необязательно)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddManual(
                            title,
                            brand,
                            category,
                            store,
                            currentPrice.toLongOrNull() ?: 0L,
                            targetPrice.toLongOrNull() ?: 0L,
                            url.takeIf { it.isNotBlank() }
                        )
                        showAddDialog = false
                    }
                ) {
                    Text("Сохранить", color = SpPurpleGlow)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Отмена", color = SpTextSecondary) }
            }
        )
    }
}
