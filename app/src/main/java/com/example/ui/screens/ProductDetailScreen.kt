package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.formatRub
import com.example.core.safeOpenHttpsUrl
import com.example.data.model.ProductItem
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonSurfaceCard
import com.example.ui.components.PriceHistoryChart
import com.example.ui.components.StatusPill
import com.example.ui.theme.SpBgPrimary
import com.example.ui.theme.SpBgSecondary
import com.example.ui.theme.SpPurpleGlow
import com.example.ui.theme.SpSuccess
import com.example.ui.theme.SpSuccessContainer
import com.example.ui.theme.SpSurfaceBorder
import com.example.ui.theme.SpTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: ProductItem,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAskAiAboutProduct: (String) -> Unit,
    onOpenReviewAnalysis: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val bestOffer = product.cheapestOffer

    Scaffold(
        containerColor = SpBgPrimary,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SpBgSecondary),
                title = {
                    Text(
                        text = product.brand.ifBlank { "Карточка товара" },
                        color = Color.White,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "Удалить из избранного" else "В избранное",
                            tint = if (isFavorite) SpPurpleGlow else Color.White
                        )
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                NeonSurfaceCard(glow = true, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(label = product.category)
                            if (product.rating > 0.0) {
                                StatusPill(label = "★ ${"%.1f".format(product.rating)} • ${product.reviewsCount} отз.", isSuccess = true)
                            }
                        }
                        Text(
                            text = product.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        if (product.model.isNotBlank()) {
                            Text(
                                text = "Производитель: ${product.brand} • Модель: ${product.model}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SpTextSecondary
                            )
                        }
                        if (bestOffer != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SpSuccessContainer,
                                border = BorderStroke(1.dp, SpSuccess.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Лучшая проверенная цена", style = MaterialTheme.typography.labelSmall, color = SpSuccess)
                                        Text(
                                            text = formatRub(bestOffer.priceRub),
                                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = SpSuccess
                                        )
                                    }
                                    Text(bestOffer.storeName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Specs
            item {
                NeonSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Характеристики", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(
                            text = product.specs.ifBlank { "Подробные характеристики пока не заполнены." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = SpTextSecondary
                        )
                    }
                }
            }

            // Price history chart
            item {
                NeonSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("История изменения цены", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        PriceHistoryChart(points = product.priceHistory)
                    }
                }
            }

            // Store offers comparison
            item {
                Text("Сравнение предложений магазинов", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }

            if (product.offers.isEmpty()) {
                item {
                    NeonSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Storefront, null, tint = SpPurpleGlow)
                            Text(
                                "Интеграции магазинов ещё не передали проверенные предложения для этого товара.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SpTextSecondary
                            )
                        }
                    }
                }
            } else {
                items(product.offers.sortedBy { if (it.priceRub > 0L) it.priceRub else Long.MAX_VALUE }) { offer ->
                    val isCheapest = bestOffer != null && offer == bestOffer
                    NeonSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (isCheapest) SpSuccess else SpSurfaceBorder,
                        glow = isCheapest
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(offer.storeName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    if (isCheapest) {
                                        StatusPill(label = "Минимум", isSuccess = true)
                                    }
                                }
                                Text(
                                    text = formatRub(offer.priceRub),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (isCheapest) SpSuccess else Color.White
                                )
                                if (offer.updatedLabel.isNotBlank()) {
                                    Text("Обновлено: ${offer.updatedLabel}", style = MaterialTheme.typography.bodySmall, color = SpTextSecondary)
                                }
                            }
                            if (offer.productUrl.startsWith("https://")) {
                                IconButton(onClick = { safeOpenHttpsUrl(context, offer.productUrl) }) {
                                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, "Открыть в магазине", tint = SpPurpleGlow)
                                }
                            }
                        }
                    }
                }
            }

            // AI Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonPrimaryButton(
                        text = "Разобрать товар с SmartPrice AI",
                        icon = Icons.Outlined.AutoAwesome,
                        onClick = {
                            onAskAiAboutProduct(
                                "Разбери товар «${product.title}» (${product.brand} ${product.model}). Характеристики: ${product.specs}. Выдели сильные и слабые стороны и кому он подойдёт."
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SpBgSecondary,
                        border = BorderStroke(1.dp, SpSurfaceBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        androidx.compose.material3.TextButton(
                            onClick = { onOpenReviewAnalysis(product.title) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Icon(Icons.Outlined.RateReview, null, tint = SpSuccess, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text("Перейти к анализу отзывов", color = Color.White)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
