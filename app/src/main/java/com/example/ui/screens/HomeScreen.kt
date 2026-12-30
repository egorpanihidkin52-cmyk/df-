package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.formatRub
import com.example.data.model.CategoryItem
import com.example.data.model.ProductItem
import com.example.data.model.RecentlyViewedItem
import com.example.data.model.RecommendationItem
import com.example.data.model.StoreStatus
import com.example.data.model.UiState
import com.example.network.stores.StoreHealthSnapshot
import com.example.ui.components.BrandHeaderLogo
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonSurfaceCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.SpBgPrimary
import com.example.ui.theme.SpPurpleDim
import com.example.ui.theme.SpPurpleGlow
import com.example.ui.theme.SpPurpleNeon
import com.example.ui.theme.SpPurplePrimary
import com.example.ui.theme.SpSuccess
import com.example.ui.theme.SpSurfaceBorder
import com.example.ui.theme.SpSurfaceCard
import com.example.ui.theme.SpSurfaceElevated
import com.example.ui.theme.SpTextSecondary

@Composable
fun HomeScreen(
    categoriesState: UiState<List<CategoryItem>>,
    productsState: UiState<List<ProductItem>>,
    recommendationsState: UiState<List<RecommendationItem>>,
    recentlyViewedState: UiState<List<RecentlyViewedItem>>,
    storesState: UiState<List<StoreHealthSnapshot>>,
    unreadNotifications: Int,
    onSearchSubmit: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onProductClick: (ProductItem) -> Unit,
    onOpenAiChat: (String?) -> Unit,
    onOpenReviewAnalysis: () -> Unit,
    onOpenStores: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val products = (productsState as? UiState.Success)?.data.orEmpty()
    val recommendations = (recommendationsState as? UiState.Success)?.data.orEmpty()
    val recentlyViewed = (recentlyViewedState as? UiState.Success)?.data.orEmpty()
    val stores = (storesState as? UiState.Success)?.data.orEmpty()
    val connectedStoresCount = stores.count { it.status == StoreStatus.CONNECTED }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SpBgPrimary)
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header: Brand Logo + Notifications
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrandHeaderLogo()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenStores,
                        modifier = Modifier.testTag("home_stores_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = "Интеграции магазинов",
                            tint = SpPurpleGlow
                        )
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifications > 0) {
                                    Badge(containerColor = SpPurpleNeon) {
                                        Text(
                                            text = unreadNotifications.coerceAtMost(99).toString(),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Уведомления",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Search bar + search button
        item {
            NeonSurfaceCard(glow = true, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                "Название, бренд, модель или характеристики...",
                                color = SpTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = SpPurpleGlow
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(query) }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SpPurpleNeon,
                            unfocusedBorderColor = SpSurfaceBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = SpPurpleGlow,
                            focusedContainerColor = SpBgPrimary.copy(alpha = 0.7f),
                            unfocusedContainerColor = SpBgPrimary.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )
                    NeonPrimaryButton(
                        text = "Найти и сравнить цены",
                        icon = Icons.Outlined.Search,
                        onClick = { onSearchSubmit(query) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_button")
                    )
                }
            }
        }

        // Store integration status banner (honest status, never fake prices)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SpSurfaceCard,
                border = BorderStroke(1.dp, SpSurfaceBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenStores)
                    .testTag("home_stores_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SpPurpleDim.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null,
                            tint = SpPurpleGlow,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (connectedStoresCount > 0)
                                "Подключено магазинов: $connectedStoresCount из 6"
                            else
                                "Интеграции магазинов не настроены",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                        Text(
                            text = "DNS • Эльдорадо • М.Видео • Ozon • Wildberries • Яндекс Маркет",
                            style = MaterialTheme.typography.bodySmall,
                            color = SpTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = "Открыть статус магазинов",
                        tint = SpPurpleGlow,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // SmartPrice AI quick hero block
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(SpPurpleNeon, SpPurplePrimary.copy(alpha = 0.4f)))
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(SpPurpleDim.copy(alpha = 0.65f), SpSurfaceCard)
                        ),
                        RoundedCornerShape(22.dp)
                    )
                    .testTag("home_ai_block")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = SpPurpleGlow,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "SmartPrice AI",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        StatusPill(label = "Gemini", isSuccess = false)
                    }
                    Text(
                        text = "Подбор техники под бюджет, сравнение характеристик и честный разбор реальных отзывов покупателей.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpTextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeonPrimaryButton(
                            text = "Открыть чат",
                            icon = Icons.Outlined.AutoAwesome,
                            onClick = { onOpenAiChat(null) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_open_ai_chat")
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SpSurfaceElevated,
                            border = BorderStroke(1.dp, SpSurfaceBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onOpenReviewAnalysis)
                                .testTag("home_open_reviews")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RateReview,
                                    contentDescription = "Анализ отзывов",
                                    tint = SpSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Отзывы",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    // Quick prompt chip matching user prompt example
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpBgPrimary.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, SpPurpleGlow.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenAiChat("Какой смартфон лучше купить за 30 000 рублей?") }
                    ) {
                        Text(
                            text = "Спросить: «Какой смартфон лучше купить за 30 000 рублей?»",
                            style = MaterialTheme.typography.bodySmall,
                            color = SpPurpleGlow,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Categories (8 core categories)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = "Категории товаров")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories, key = { it.id }) { cat ->
                        CategoryChipCard(
                            category = cat,
                            onClick = { onCategoryClick(cat.name) }
                        )
                    }
                }
            }
        }

        // Personal / Admin Recommendations
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Персональные рекомендации",
                    actionLabel = "AI-подбор",
                    onActionClick = { onOpenAiChat("Подбери оптимальную технику под мой бюджет") }
                )
                if (recommendations.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "Рекомендации пока не добавлены",
                        description = "Администратор может публиковать проверенные подборки в админ-панели, либо запросите подбор у SmartPrice AI.",
                        actionLabel = "Спросить SmartPrice AI",
                        onAction = { onOpenAiChat("Какой смартфон лучше купить за 30 000 рублей?") }
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recommendations, key = { it.id }) { rec ->
                            NeonSurfaceCard(
                                modifier = Modifier.width(260.dp),
                                glow = true
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StatusPill(label = rec.category, isSuccess = false)
                                    Text(
                                        text = rec.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (rec.subtitle.isNotBlank()) {
                                        Text(
                                            text = rec.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SpTextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = rec.reason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SpPurpleGlow,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (rec.targetBudgetRub > 0L) {
                                        Text(
                                            text = "Бюджет: до ${formatRub(rec.targetBudgetRub)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SpSuccess
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Popular products & Great deals
        val popular = products.filter { it.popular }
        val deals = products.filter { it.greatDeal }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Популярные товары",
                    actionLabel = "Все",
                    onActionClick = { onSearchSubmit("") }
                )
                if (popular.isEmpty() && products.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.Storefront,
                        title = "Каталог ожидает подключения магазинов",
                        description = "Мы не показываем вымышленные цены. Подключите партнёрские API магазинов или добавьте проверенные товары через панель администратора.",
                        actionLabel = "Статус магазинов",
                        onAction = onOpenStores
                    )
                } else {
                    val displayList = if (popular.isNotEmpty()) popular else products.take(6)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(displayList, key = { it.id }) { product ->
                            CompactProductCard(
                                product = product,
                                onClick = { onProductClick(product) }
                            )
                        }
                    }
                }
            }
        }

        if (deals.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Выгодные предложения")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(deals, key = { it.id }) { product ->
                            CompactProductCard(
                                product = product,
                                highlightDeal = true,
                                onClick = { onProductClick(product) }
                            )
                        }
                    }
                }
            }
        }

        // Recently viewed
        if (recentlyViewed.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Недавно просмотренные")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(recentlyViewed, key = { it.id }) { item ->
                            val match = products.firstOrNull { it.id == item.productId }
                            NeonSurfaceCard(
                                modifier = Modifier
                                    .width(200.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(enabled = match != null) {
                                        if (match != null) onProductClick(match)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SpPurpleGlow
                                    )
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (item.priceRub > 0L) formatRub(item.priceRub) else "Нет предложений",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (item.priceRub > 0L) SpSuccess else SpTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun CategoryChipCard(
    category: CategoryItem,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpSurfaceCard,
        border = BorderStroke(1.dp, SpSurfaceBorder),
        modifier = Modifier
            .width(112.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("category_${category.slug}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SpPurpleDim.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIconFor(category.iconKey),
                    contentDescription = category.name,
                    tint = SpPurpleGlow,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = category.name,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CompactProductCard(
    product: ProductItem,
    highlightDeal: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bestOffer = product.cheapestOffer
    NeonSurfaceCard(
        modifier = modifier
            .width(220.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        glow = highlightDeal
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    label = if (highlightDeal) "Выгодно" else product.brand.ifBlank { product.category },
                    isSuccess = highlightDeal
                )
                if (product.rating > 0.0) {
                    Text(
                        text = "★ ${"%.1f".format(product.rating)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpPurpleGlow
                    )
                }
            }
            Text(
                text = product.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (bestOffer != null) formatRub(bestOffer.priceRub) else "Нет проверенных цен",
                style = MaterialTheme.typography.titleLarge,
                color = if (bestOffer != null) SpSuccess else SpTextSecondary
            )
            Text(
                text = if (bestOffer != null) "Лучшая цена: ${bestOffer.storeName}" else "Ожидание API магазинов",
                style = MaterialTheme.typography.bodySmall,
                color = SpTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun categoryIconFor(key: String): ImageVector = when (key.lowercase()) {
    "smartphone" -> Icons.Outlined.Smartphone
    "desktop" -> Icons.Outlined.Computer
    "laptop" -> Icons.Outlined.LaptopMac
    "tv" -> Icons.Outlined.Tv
    "headphones" -> Icons.Outlined.Headphones
    "kitchen" -> Icons.Outlined.Kitchen
    "gamepad" -> Icons.Outlined.SportsEsports
    "cable" -> Icons.Outlined.Cable
    else -> Icons.Outlined.Devices
}
