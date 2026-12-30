package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.safeOpenHttpsUrl
import com.example.data.model.StoreStatus
import com.example.data.model.UiState
import com.example.network.stores.StoreHealthSnapshot
import com.example.ui.components.NeonSurfaceCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.SpBgPrimary
import com.example.ui.theme.SpBgSecondary
import com.example.ui.theme.SpPurpleGlow
import com.example.ui.theme.SpTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreIntegrationsScreen(
    storesState: UiState<List<StoreHealthSnapshot>>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val stores = (storesState as? UiState.Success)?.data.orEmpty()

    Scaffold(
        containerColor = SpBgPrimary,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SpBgSecondary),
                title = { Text("Интеграции магазинов", color = Color.White) },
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
                .padding(innerPadding)
                .testTag("stores_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NeonSurfaceCard(glow = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Outlined.Info, null, tint = SpPurpleGlow)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Только реальные данные", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(
                                "SmartPrice by EF не использует вымышленные цены и не хранит партнёрские API-ключи в APK. Если магазин не подключён на сервере, отображается статус «Интеграция не настроена».",
                                style = MaterialTheme.typography.bodySmall,
                                color = SpTextSecondary
                            )
                        }
                    }
                }
            }

            items(stores, key = { it.storeKey }) { store ->
                NeonSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(store.displayName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                            IconButton(onClick = { safeOpenHttpsUrl(context, store.officialSiteUrl) }) {
                                Icon(Icons.AutoMirrored.Outlined.OpenInNew, "Открыть сайт ${store.displayName}", tint = SpPurpleGlow)
                            }
                        }
                        StatusPill(
                            label = store.status.labelRu,
                            isSuccess = store.status == StoreStatus.CONNECTED,
                            isError = store.status == StoreStatus.ERROR || store.status == StoreStatus.RATE_LIMITED
                        )
                        Text(store.statusMessage, style = MaterialTheme.typography.bodySmall, color = SpTextSecondary)
                        Text(store.partnerDocsNote, style = MaterialTheme.typography.labelSmall, color = SpPurpleGlow.copy(alpha = 0.85f))
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
