package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.formatRub
import com.example.data.model.CategoryItem
import com.example.data.model.ProductItem
import com.example.data.model.SearchHistoryEntry
import com.example.data.model.SortOption
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonSurfaceCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.SpBgPrimary
import com.example.ui.theme.SpBgSecondary
import com.example.ui.theme.SpPurpleDim
import com.example.ui.theme.SpPurpleGlow
import com.example.ui.theme.SpPurpleNeon
import com.example.ui.theme.SpPurplePrimary
import com.example.ui.theme.SpSuccess
import com.example.ui.theme.SpSurfaceBorder
import com.example.ui.theme.SpSurfaceCard
import com.example.ui.theme.SpTextSecondary
import com.example.ui.viewmodel.SearchFilterState

@Composable
fun SearchScreen(
    filter: SearchFilterState,
    filteredProducts: List<ProductItem>,
    allProductsState: UiState<List<ProductItem>>,
    categoriesState: UiState<List<CategoryItem>>,
    searchHistoryState: UiState<List<SearchHistoryEntry>>,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onUpdatePriceRange: (String, String) -> Unit,
    onUpdateSort: (SortOption) -> Unit,
    onResetFilters: () -> Unit,
    onToggleCompare: (String) -> Unit,
    onClearCompare: () -> Unit,
    onProductClick: (ProductItem) -> Unit,
    onAskAi: (String) -> Unit,
    onOpenStores: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFilterDialog by remember { mutableStateOf(false) }
    var showCompareDialog by remember { mutableStateOf(false) }

    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val history = (searchHistoryState as? UiState.Success)?.data.orEmpty()
    val allProducts = (allProductsState as? UiState.Success)?.data.orEmpty()
    val comparedProducts = allProducts.filter { it.id in filter.selectedForCompare }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpBgPrimary)
            .testTag("search_screen")
    ) {
        // Sticky search header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SpBgSecondary)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Поиск и сравнение",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = filter.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Модель, бренд, характеристики", color = SpTextSecondary) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null, tint = SpPurpleGlow) },
                    trailingIcon = {
                        if (filter.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Outlined.Close, "Очистить", tint = SpTextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(filter.query) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SpPurpleNeon,
                        unfocusedBorderColor = SpSurfaceBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = SpPurpleGlow
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_query_input")
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SpSurfaceCard,
                    border = BorderStroke(1.dp, if (filter.minPriceRub.isNotEmpty() || filter.maxPriceRub.isNotEmpty()) SpPurpleNeon else SpSurfaceBorder),
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showFilterDialog = true }
                        .testTag("search_filter_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FilterList,
                        contentDescription = "Фильтр и сортировка",
                        tint = SpPurpleGlow,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Categories row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filter.selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("Все") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SpPurplePrimary,
                            selectedLabelColor = Color.White,
                            containerColor = SpSurfaceCard,
                            labelColor = SpTextSecondary
                        )
                    )
                }
                items(categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = filter.selectedCategory.equals(cat.name, ignoreCase = true),
                        onClick = {
                            onSelectCategory(
                                if (filter.selectedCategory.equals(cat.name, ignoreCase = true)) null else cat.name
                            )
                        },
                        label = { Text(cat.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SpPurplePrimary,
                            selectedLabelColor = Color.White,
                            containerColor = SpSurfaceCard,
                            labelColor = SpTextSecondary
                        )
                    )
                }
            }
        }

        // Compare sticky bar when >= 1 model selected
        if (comparedProducts.isNotEmpty()) {
            Surface(
                color = SpPurpleDim.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.CompareArrows, null, tint = SpPurpleGlow)
                        Text(
                            text = "К сравнению: ${comparedProducts.size}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = onClearCompare) {
                            Text("Сброс", color = SpTextSecondary)
                        }
                        NeonPrimaryButton(
                            text = "Сравнить",
                            onClick = { showCompareDialog = true },
                            modifier = Modifier.testTag("open_compare_button")
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sort info row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Найдено: ${filteredProducts.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SpTextSecondary
                    )
                    Text(
                        text = "Сортировка: ${filter.sortOption.labelRu}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpPurpleGlow
                    )
                }
            }

            // Recent searches
            if (filter.query.isBlank() && history.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.History, null, tint = SpTextSecondary, modifier = Modifier.size(16.dp))
                            Text("Недавние запросы", style = MaterialTheme.typography.labelMedium, color = SpTextSecondary)
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(history.take(8), key = { it.id }) { entry ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SpSurfaceCard,
                                    border = BorderStroke(1.dp, SpSurfaceBorder),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onSubmitSearch(entry.query) }
                                ) {
                                    Text(
                                        text = entry.query,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (allProductsState is UiState.Error) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.Storefront,
                        title = "Ошибка загрузки каталога",
                        description = allProductsState.message,
                        actionLabel = "Спросить SmartPrice AI",
                        onAction = { onAskAi(filter.query.ifBlank { "Помоги выбрать товар" }) }
                    )
                }
            } else if (filteredProducts.isEmpty()) {
                item {
                    val emptyMsg = if (allProducts.isEmpty()) {
                        "Интеграции магазинов (DNS, Эльдорадо, М.Видео, Ozon, Wildberries, Яндекс Маркет) ещё не настроены. Вы можете спросить SmartPrice AI или проверить статус подключений."
                    } else {
                        "По текущим фильтрам ничего не найдено. Попробуйте сбросить фильтры или изменить запрос."
                    }
                    EmptyStateCard(
                        icon = Icons.Outlined.Search,
                        title = if (allProducts.isEmpty()) "Каталог пока пуст" else "Ничего не найдено",
                        description = emptyMsg,
                        actionLabel = if (allProducts.isEmpty()) "Статус магазинов" else "Сбросить фильтры",
                        onAction = { if (allProducts.isEmpty()) onOpenStores() else onResetFilters() }
                    )
                }
                item {
                    NeonSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                val prompt = if (filter.query.isNotBlank()) {
                                    "Помоги подобрать и сравнить варианты по запросу: «${filter.query}». Не выдумывай актуальные цены магазинов."
                                } else {
                                    "Какой смартфон лучше купить за 30 000 рублей?"
                                }
                                onAskAi(prompt)
                            },
                        glow = true
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, null, tint = SpPurpleGlow)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Подобрать через SmartPrice AI", style = MaterialTheme.typography.titleSmall, color = Color.White)
                                Text("Сравнение характеристик, плюсов, минусов и критериев выбора", style = MaterialTheme.typography.bodySmall, color = SpTextSecondary)
                            }
                        }
                    }
                }
            } else {
                items(filteredProducts, key = { it.id }) { product ->
                    val best = product.cheapestOffer
                    val isSelected = product.id in filter.selectedForCompare
                    NeonSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onProductClick(product) },
                        glow = isSelected
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StatusPill(label = product.category)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Сравнить", style = MaterialTheme.typography.labelSmall, color = SpTextSecondary)
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { onToggleCompare(product.id) },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = SpPurplePrimary,
                                            uncheckedColor = SpSurfaceBorder,
                                            checkmarkColor = Color.White
                                        )
                                    )
                                }
                            }
                            Text(
                                text = product.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = listOf(product.brand, product.model).filter { it.isNotBlank() }.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = SpPurpleGlow
                            )
                            if (product.specs.isNotBlank()) {
                                Text(
                                    text = product.specs,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SpTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            HorizontalDivider(color = SpSurfaceBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (best != null) formatRub(best.priceRub) else "Нет проверенных цен",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (best != null) SpSuccess else SpTextSecondary
                                    )
                                    Text(
                                        text = if (best != null) "Мин. цена: ${best.storeName} (${product.offers.size} предл.)" else "Интеграция не настроена",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SpTextSecondary
                                    )
                                }
                                if (product.rating > 0.0) {
                                    StatusPill(label = "★ ${"%.1f".format(product.rating)} (${product.reviewsCount})")
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showFilterDialog) {
        var minDraft by remember(filter.minPriceRub) { mutableStateOf(filter.minPriceRub) }
        var maxDraft by remember(filter.maxPriceRub) { mutableStateOf(filter.maxPriceRub) }
        var sortDraft by remember(filter.sortOption) { mutableStateOf(filter.sortOption) }

        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            containerColor = SpBgSecondary,
            title = { Text("Фильтры и сортировка", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Диапазон цены (₽)", style = MaterialTheme.typography.labelLarge, color = SpPurpleGlow)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minDraft,
                            onValueChange = { minDraft = it.filter(Char::isDigit) },
                            label = { Text("От") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxDraft,
                            onValueChange = { maxDraft = it.filter(Char::isDigit) },
                            label = { Text("До") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text("Сортировка", style = MaterialTheme.typography.labelLarge, color = SpPurpleGlow)
                    SortOption.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (sortDraft == option) SpPurpleDim.copy(alpha = 0.5f) else Color.Transparent)
                                .clickable { sortDraft = option }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(option.labelRu, color = Color.White)
                            if (sortDraft == option) {
                                Text("✓", color = SpSuccess, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdatePriceRange(minDraft, maxDraft)
                        onUpdateSort(sortDraft)
                        showFilterDialog = false
                    }
                ) {
                    Text("Применить", color = SpPurpleGlow)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onResetFilters()
                    showFilterDialog = false
                }) {
                    Text("Сбросить", color = SpTextSecondary)
                }
            }
        )
    }

    if (showCompareDialog && comparedProducts.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showCompareDialog = false },
            containerColor = SpBgSecondary,
            title = { Text("Сравнение моделей (${comparedProducts.size})", color = Color.White) },
            text = {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    comparedProducts.forEach { product ->
                        NeonSurfaceCard(modifier = Modifier.width(190.dp)) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(product.title, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 2)
                                Text(product.brand, style = MaterialTheme.typography.labelSmall, color = SpPurpleGlow)
                                Text(
                                    text = product.cheapestOffer?.let { formatRub(it.priceRub) } ?: "Нет цен",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SpSuccess
                                )
                                Text("Рейтинг: ${if (product.rating > 0.0) "%.1f".format(product.rating) else "—"}", style = MaterialTheme.typography.bodySmall, color = SpTextSecondary)
                                HorizontalDivider(color = SpSurfaceBorder)
                                Text(product.specs.ifBlank { "Характеристики не указаны" }, style = MaterialTheme.typography.bodySmall, color = SpTextSecondary, maxLines = 6)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val names = comparedProducts.joinToString(", ") { "${it.title} (${it.specs.take(80)})" }
                        showCompareDialog = false
                        onAskAi("Сравни эти модели по характеристикам и сценариям использования: $names. Не выдумывай отсутствующие данные.")
                    }
                ) {
                    Text("Сравнить через AI", color = SpPurpleGlow)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCompareDialog = false }) {
                    Text("Закрыть", color = SpTextSecondary)
                }
            }
        )
    }
}
