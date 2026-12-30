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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.formatRub
import com.example.core.formatTimestampRu
import com.example.data.model.CategoryItem
import com.example.data.model.ProductItem
import com.example.data.model.RecommendationItem
import com.example.data.model.ServerLogEntry
import com.example.data.model.StoreStatus
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.network.stores.StoreHealthSnapshot
import com.example.ui.components.NeonSurfaceCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.SpBgPrimary
import com.example.ui.theme.SpBgSecondary
import com.example.ui.theme.SpPurpleGlow
import com.example.ui.theme.SpPurplePrimary
import com.example.ui.theme.SpSuccess
import com.example.ui.theme.SpTextSecondary
import com.example.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    adminVm: AdminViewModel,
    categoriesState: UiState<List<CategoryItem>>,
    recommendationsState: UiState<List<RecommendationItem>>,
    productsState: UiState<List<ProductItem>>,
    storesState: UiState<List<StoreHealthSnapshot>>,
    usersState: UiState<List<UserProfile>>,
    logsState: UiState<List<ServerLogEntry>>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val tabs = listOf("Рекомендации", "Категории", "Товары", "Интеграции", "Пользователи", "Ошибки")
    var selectedTab by remember { mutableIntStateOf(0) }

    var editingRec by remember { mutableStateOf<RecommendationItem?>(null) }
    var showRecDialog by remember { mutableStateOf(false) }

    var editingCat by remember { mutableStateOf<CategoryItem?>(null) }
    var showCatDialog by remember { mutableStateOf(false) }

    var editingProd by remember { mutableStateOf<ProductItem?>(null) }
    var showProdDialog by remember { mutableStateOf(false) }

    var editingStore by remember { mutableStateOf<StoreHealthSnapshot?>(null) }

    val recs = (recommendationsState as? UiState.Success)?.data.orEmpty()
    val cats = (categoriesState as? UiState.Success)?.data.orEmpty()
    val prods = (productsState as? UiState.Success)?.data.orEmpty()
    val stores = (storesState as? UiState.Success)?.data.orEmpty()
    val users = (usersState as? UiState.Success)?.data.orEmpty()
    val logs = (logsState as? UiState.Success)?.data.orEmpty()

    Scaffold(
        containerColor = SpBgPrimary,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SpBgSecondary),
                title = { Text("Админ-панель EF", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад", tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab in 0..2) {
                FloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            0 -> { editingRec = null; showRecDialog = true }
                            1 -> { editingCat = null; showCatDialog = true }
                            2 -> { editingProd = null; showProdDialog = true }
                        }
                    },
                    containerColor = SpPurplePrimary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_fab")
                ) {
                    Icon(Icons.Outlined.Add, "Добавить запись")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SpBgPrimary)
                .padding(innerPadding)
                .testTag("admin_screen")
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = SpBgSecondary,
                contentColor = SpPurpleGlow,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, color = if (selectedTab == idx) Color.White else SpTextSecondary) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        if (recs.isEmpty()) item { Text("Рекомендаций пока нет. Нажмите + чтобы добавить.", color = SpTextSecondary) }
                        items(recs, key = { it.id }) { rec ->
                            NeonSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        StatusPill(label = rec.category, isSuccess = rec.active)
                                        Text(rec.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        Text(rec.reason, style = MaterialTheme.typography.bodySmall, color = SpTextSecondary)
                                        if (rec.targetBudgetRub > 0L) Text("До ${formatRub(rec.targetBudgetRub)}", style = MaterialTheme.typography.labelSmall, color = SpSuccess)
                                    }
                                    IconButton(onClick = { editingRec = rec; showRecDialog = true }) {
                                        Icon(Icons.Outlined.Edit, "Редактировать", tint = SpPurpleGlow)
                                    }
                                    IconButton(onClick = { adminVm.deleteRecommendation(rec.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, "Удалить", tint = SpTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        items(cats, key = { it.id }) { cat ->
                            NeonSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cat.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        Text("slug: ${cat.slug} • порядок: ${cat.sortOrder}", style = MaterialTheme.typography.bodySmall, color = SpTextSecondary)
                                    }
                                    IconButton(onClick = { editingCat = cat; showCatDialog = true }) {
                                        Icon(Icons.Outlined.Edit, "Редактировать", tint = SpPurpleGlow)
                                    }
                                    IconButton(onClick = { adminVm.deleteCategory(cat.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, "Удалить", tint = SpTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        if (prods.isEmpty()) item { Text("Каталог товаров пуст. Нажмите + чтобы добавить проверенный товар.", color = SpTextSecondary) }
                        items(prods, key = { it.id }) { prod ->
                            NeonSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        StatusPill(label = prod.category)
                                        Text(prod.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        Text(
                                            prod.cheapestOffer?.let { "${it.storeName}: ${formatRub(it.priceRub)}" } ?: "Без цен",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SpSuccess
                                        )
                                    }
                                    IconButton(onClick = { editingProd = prod; showProdDialog = true }) {
                                        Icon(Icons.Outlined.Edit, "Редактировать", tint = SpPurpleGlow)
                                    }
                                    IconButton(onClick = { adminVm.deleteProduct(prod.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, "Удалить", tint = SpTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        items(stores, key = { it.storeKey }) { st ->
                            NeonSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(st.displayName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        StatusPill(
                                            label = st.status.labelRu,
                                            isSuccess = st.status == StoreStatus.CONNECTED,
                                            isError = st.status == StoreStatus.ERROR
                                        )
                                        Text(st.statusMessage, style = MaterialTheme.typography.bodySmall, color = SpTextSecondary)
                                    }
                                    IconButton(onClick = { editingStore = st }) {
                                        Icon(Icons.Outlined.Edit, "Настроить", tint = SpPurpleGlow)
                                    }
                                }
                            }
                        }
                    }
                    4 -> {
                        if (usersState is UiState.Error) item { Text(usersState.message, color = SpTextSecondary) }
                        items(users, key = { it.id }) { u ->
                            NeonSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.displayName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        Text(u.email, style = MaterialTheme.typography.bodySmall, color = SpTextSecondary)
                                    }
                                    StatusPill(label = if (u.role == "admin") "Админ" else "Пользователь", isSuccess = u.role == "admin")
                                }
                            }
                        }
                    }
                    5 -> {
                        if (logs.isEmpty()) item { Text("Локальных ошибок не зафиксировано.", color = SpTextSecondary) }
                        items(logs, key = { it.id }) { log ->
                            NeonSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        StatusPill(label = "${log.severity.uppercase()} • ${log.source}", isError = log.severity == "error")
                                        Text(log.message, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                        Text(formatTimestampRu(log.createdAt), style = MaterialTheme.typography.labelSmall, color = SpTextSecondary)
                                    }
                                    IconButton(onClick = { adminVm.deleteLog(log.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, "Удалить лог", tint = SpTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    if (showRecDialog) {
        var title by remember { mutableStateOf(editingRec?.title.orEmpty()) }
        var subtitle by remember { mutableStateOf(editingRec?.subtitle.orEmpty()) }
        var category by remember { mutableStateOf(editingRec?.category ?: "Смартфоны") }
        var reason by remember { mutableStateOf(editingRec?.reason.orEmpty()) }
        var budget by remember { mutableStateOf(editingRec?.targetBudgetRub?.takeIf { it > 0 }?.toString().orEmpty()) }
        var url by remember { mutableStateOf(editingRec?.productUrl.orEmpty()) }
        var active by remember { mutableStateOf(editingRec?.active ?: true) }

        AlertDialog(
            onDismissRequest = { showRecDialog = false },
            containerColor = SpBgSecondary,
            title = { Text(if (editingRec == null) "Новая рекомендация" else "Редактировать", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Заголовок *") }, singleLine = true)
                    OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Подзаголовок") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Категория") }, singleLine = true)
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Обоснование *") }, maxLines = 3)
                    OutlinedTextField(value = budget, onValueChange = { budget = it.filter(Char::isDigit) }, label = { Text("Бюджет (₽)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("HTTPS-ссылка") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Активна", color = Color.White)
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    adminVm.saveRecommendation(editingRec?.id, title, subtitle, category, reason, budget.toLongOrNull() ?: 0L, url.takeIf { it.isNotBlank() }, active)
                    showRecDialog = false
                }) { Text("Сохранить", color = SpPurpleGlow) }
            },
            dismissButton = { TextButton(onClick = { showRecDialog = false }) { Text("Отмена", color = SpTextSecondary) } }
        )
    }

    if (showCatDialog) {
        var name by remember { mutableStateOf(editingCat?.name.orEmpty()) }
        var slug by remember { mutableStateOf(editingCat?.slug.orEmpty()) }
        var iconKey by remember { mutableStateOf(editingCat?.iconKey ?: "devices") }
        var order by remember { mutableStateOf(editingCat?.sortOrder?.toString() ?: "10") }
        var active by remember { mutableStateOf(editingCat?.active ?: true) }

        AlertDialog(
            onDismissRequest = { showCatDialog = false },
            containerColor = SpBgSecondary,
            title = { Text(if (editingCat == null) "Новая категория" else "Редактировать категорию", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Название *") }, singleLine = true)
                    OutlinedTextField(value = slug, onValueChange = { slug = it }, label = { Text("Slug (латиница)") }, singleLine = true)
                    OutlinedTextField(value = iconKey, onValueChange = { iconKey = it }, label = { Text("Ключ иконки (smartphone/laptop/tv/...)") }, singleLine = true)
                    OutlinedTextField(value = order, onValueChange = { order = it.filter(Char::isDigit) }, label = { Text("Порядок") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Активна", color = Color.White)
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    adminVm.saveCategory(editingCat?.id, name, slug, iconKey, order.toLongOrNull() ?: 10L, active)
                    showCatDialog = false
                }) { Text("Сохранить", color = SpPurpleGlow) }
            },
            dismissButton = { TextButton(onClick = { showCatDialog = false }) { Text("Отмена", color = SpTextSecondary) } }
        )
    }

    if (showProdDialog) {
        var title by remember { mutableStateOf(editingProd?.title.orEmpty()) }
        var brand by remember { mutableStateOf(editingProd?.brand.orEmpty()) }
        var model by remember { mutableStateOf(editingProd?.model.orEmpty()) }
        var category by remember { mutableStateOf(editingProd?.category ?: "Смартфоны") }
        var specs by remember { mutableStateOf(editingProd?.specs.orEmpty()) }
        var store by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        var popular by remember { mutableStateOf(editingProd?.popular ?: true) }
        var deal by remember { mutableStateOf(editingProd?.greatDeal ?: false) }

        AlertDialog(
            onDismissRequest = { showProdDialog = false },
            containerColor = SpBgSecondary,
            title = { Text(if (editingProd == null) "Новый товар" else "Редактировать товар", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название *") }, singleLine = true)
                    OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Бренд *") }, singleLine = true)
                    OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Модель") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Категория") }, singleLine = true)
                    OutlinedTextField(value = specs, onValueChange = { specs = it }, label = { Text("Характеристики") }, maxLines = 3)
                    OutlinedTextField(value = store, onValueChange = { store = it }, label = { Text("Добавить/обновить магазин") }, singleLine = true)
                    OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Проверенная цена (₽)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("HTTPS-ссылка") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Популярный", color = Color.White)
                        Switch(checked = popular, onCheckedChange = { popular = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Выгодное предложение", color = Color.White)
                        Switch(checked = deal, onCheckedChange = { deal = it })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    adminVm.saveProduct(
                        existingId = editingProd?.id,
                        title = title,
                        brand = brand,
                        model = model,
                        category = category,
                        specs = specs,
                        rating = editingProd?.rating ?: 0.0,
                        reviewsCount = editingProd?.reviewsCount ?: 0L,
                        storeName = store,
                        priceRub = price.toLongOrNull() ?: 0L,
                        productUrl = url,
                        popular = popular,
                        greatDeal = deal,
                        existingOffers = editingProd?.offers.orEmpty(),
                        existingHistory = editingProd?.priceHistory.orEmpty()
                    )
                    showProdDialog = false
                }) { Text("Сохранить", color = SpPurpleGlow) }
            },
            dismissButton = { TextButton(onClick = { showProdDialog = false }) { Text("Отмена", color = SpTextSecondary) } }
        )
    }

    if (editingStore != null) {
        val st = editingStore!!
        var endpoint by remember(st.storeKey) { mutableStateOf(st.apiEndpoint.orEmpty()) }
        var notes by remember(st.storeKey) { mutableStateOf(st.statusMessage) }
        var statusKey by remember(st.storeKey) { mutableStateOf(st.status.key) }

        AlertDialog(
            onDismissRequest = { editingStore = null },
            containerColor = SpBgSecondary,
            title = { Text("Интеграция: ${st.displayName}", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = endpoint, onValueChange = { endpoint = it }, label = { Text("HTTPS endpoint шлюза") }, singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Комментарий / статус") }, maxLines = 3)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { statusKey = "not_configured" }) { Text("Не настр.", color = if (statusKey == "not_configured") SpPurpleGlow else SpTextSecondary) }
                        TextButton(onClick = { statusKey = "connected" }) { Text("Подкл.", color = if (statusKey == "connected") SpSuccess else SpTextSecondary) }
                        TextButton(onClick = { statusKey = "error" }) { Text("Ошибка", color = if (statusKey == "error") SpPurpleGlow else SpTextSecondary) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    adminVm.updateStoreIntegration(st.storeKey, st.displayName, statusKey, endpoint.takeIf { it.isNotBlank() }, notes)
                    editingStore = null
                }) { Text("Сохранить", color = SpPurpleGlow) }
            },
            dismissButton = { TextButton(onClick = { editingStore = null }) { Text("Отмена", color = SpTextSecondary) } }
        )
    }
}
