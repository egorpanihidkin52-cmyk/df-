package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.core.PriceNotificationHelper
import com.example.core.formatTimestampRu
import com.example.data.model.AppNotification
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonSurfaceCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.SpBgPrimary
import com.example.ui.theme.SpBgSecondary
import com.example.ui.theme.SpPurpleGlow
import com.example.ui.theme.SpTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<AppNotification>>,
    onMarkRead: (String) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(PriceNotificationHelper.hasNotificationPermission(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }
    val items = (notificationsState as? UiState.Success)?.data.orEmpty()

    Scaffold(
        containerColor = SpBgPrimary,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SpBgSecondary),
                title = { Text("Уведомления", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад", tint = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SpBgPrimary)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item {
                    NeonSurfaceCard(glow = true, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Разрешите push-уведомления", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(
                                "Чтобы получать сигналы о снижении цен, новых предложениях и обновлениях рекомендаций.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SpTextSecondary
                            )
                            NeonPrimaryButton(
                                text = "Включить уведомления",
                                icon = Icons.Outlined.NotificationsActive,
                                onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            if (items.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.NotificationsNone,
                        title = "Уведомлений пока нет",
                        description = "Здесь появятся сообщения о снижении цены на избранные товары, новых предложениях и обновлениях рекомендаций."
                    )
                }
            } else {
                items(items, key = { it.id }) { notif ->
                    NeonSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { if (!notif.read) onMarkRead(notif.id) },
                        glow = !notif.read
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(
                                    label = when (notif.type) {
                                        "price_drop" -> "Снижение цены"
                                        "new_offer" -> "Новое предложение"
                                        "recommendation" -> "Рекомендация"
                                        else -> "Система"
                                    },
                                    isSuccess = notif.type == "price_drop"
                                )
                                Text(notif.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = SpTextSecondary)
                                Text(formatTimestampRu(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = SpPurpleGlow)
                            }
                            IconButton(onClick = { onDelete(notif.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, "Удалить уведомление", tint = SpTextSecondary)
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
