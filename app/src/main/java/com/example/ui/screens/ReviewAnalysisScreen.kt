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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.formatTimestampRu
import com.example.data.model.ReviewAnalysisRecord
import com.example.data.model.UiState
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonSurfaceCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.SpBgPrimary
import com.example.ui.theme.SpBgSecondary
import com.example.ui.theme.SpError
import com.example.ui.theme.SpErrorContainer
import com.example.ui.theme.SpPurpleGlow
import com.example.ui.theme.SpPurpleNeon
import com.example.ui.theme.SpSuccess
import com.example.ui.theme.SpSurfaceBorder
import com.example.ui.theme.SpTextSecondary
import com.example.ui.theme.SpWarning
import com.example.ui.viewmodel.ReviewAnalysisState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewAnalysisScreen(
    initialProductTitle: String = "",
    reviewState: ReviewAnalysisState,
    savedReviewsState: UiState<List<ReviewAnalysisRecord>>,
    onAnalyze: (String, String, String) -> Unit,
    onDeleteSaved: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var productTitle by remember(initialProductTitle) { mutableStateOf(initialProductTitle) }
    var sourceName by remember { mutableStateOf("") }
    var rawReviews by remember { mutableStateOf("") }
    val saved = (savedReviewsState as? UiState.Success)?.data.orEmpty()
    val isLoading = reviewState is ReviewAnalysisState.Loading

    Scaffold(
        containerColor = SpBgPrimary,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SpBgSecondary),
                title = { Text("Анализ отзывов", color = Color.White) },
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
                .testTag("review_analysis_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                NeonSurfaceCard(glow = true, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Анализ реальных отзывов покупателей", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(
                            "Вставьте реальные отзывы с площадки. SmartPrice AI проанализирует ТОЛЬКО переданный текст и отделит исходные отзывы от собственных выводов.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SpTextSecondary
                        )
                        OutlinedTextField(
                            value = productTitle,
                            onValueChange = { productTitle = it },
                            label = { Text("Название товара") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SpPurpleNeon,
                                unfocusedBorderColor = SpSurfaceBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = sourceName,
                            onValueChange = { sourceName = it },
                            label = { Text("Источник (например: DNS, Ozon, Яндекс Маркет)") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SpPurpleNeon,
                                unfocusedBorderColor = SpSurfaceBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = rawReviews,
                            onValueChange = { rawReviews = it },
                            label = { Text("Реальные отзывы покупателей") },
                            placeholder = { Text("Вставьте один или несколько отзывов для анализа...", color = SpTextSecondary) },
                            minLines = 4,
                            maxLines = 8,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SpPurpleNeon,
                                unfocusedBorderColor = SpSurfaceBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("review_raw_input")
                        )
                        if (isLoading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(color = SpPurpleGlow, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                                Text("SmartPrice AI обрабатывает отзывы...", color = SpPurpleGlow)
                            }
                        } else {
                            NeonPrimaryButton(
                                text = "Проанализировать отзывы",
                                icon = Icons.Outlined.AutoAwesome,
                                onClick = { onAnalyze(productTitle, sourceName, rawReviews) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("analyze_reviews_button")
                            )
                        }
                    }
                }
            }

            if (reviewState is ReviewAnalysisState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SpErrorContainer,
                        border = BorderStroke(1.dp, SpError.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.ErrorOutline, null, tint = SpError)
                            Text(reviewState.message, style = MaterialTheme.typography.bodySmall, color = Color.White)
                        }
                    }
                }
            }

            if (reviewState is ReviewAnalysisState.Success) {
                item {
                    ReviewResultCard(record = reviewState.record, onDelete = null)
                }
            }

            if (saved.isNotEmpty()) {
                item {
                    Text(
                        text = "История анализов (${saved.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
                items(saved, key = { it.id }) { item ->
                    ReviewResultCard(record = item, onDelete = { onDeleteSaved(item.id) })
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ReviewResultCard(
    record: ReviewAnalysisRecord,
    onDelete: (() -> Unit)?
) {
    NeonSurfaceCard(modifier = Modifier.fillMaxWidth(), glow = onDelete == null) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(record.productTitle, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        text = "Источник: ${record.sourceName} • Дата анализа: ${formatTimestampRu(record.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SpTextSecondary
                    )
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Outlined.DeleteOutline, "Удалить анализ", tint = SpTextSecondary)
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(label = "Оценка: ★ ${"%.1f".format(record.overallRating)}", isSuccess = record.overallRating >= 4.0)
                StatusPill(label = "Отзывов: ${record.reviewsCount}")
            }
            Text(
                text = "Надёжность источника: ${record.sourceReliability}",
                style = MaterialTheme.typography.labelSmall,
                color = SpWarning
            )

            HorizontalDivider(color = SpSurfaceBorder)

            // AI Conclusions section (clearly separated)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.AutoAwesome, null, tint = SpPurpleGlow, modifier = Modifier.size(18.dp))
                Text("Выводы искусственного интеллекта", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SpPurpleGlow)
            }
            Text(record.aiSummary, style = MaterialTheme.typography.bodyMedium, color = Color.White)

            if (record.pros.isNotEmpty()) {
                Text("Частые плюсы:", style = MaterialTheme.typography.labelLarge, color = SpSuccess)
                record.pros.forEach { pro ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.CheckCircle, null, tint = SpSuccess, modifier = Modifier.size(16.dp))
                        Text(pro, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
            }

            if (record.cons.isNotEmpty()) {
                Text("Частые минусы:", style = MaterialTheme.typography.labelLarge, color = SpError)
                record.cons.forEach { con ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.WarningAmber, null, tint = SpError, modifier = Modifier.size(16.dp))
                        Text(con, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
            }

            if (record.verdict.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpBgSecondary,
                    border = BorderStroke(1.dp, SpPurpleGlow.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Итог AI: ${record.verdict}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SpPurpleGlow,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            HorizontalDivider(color = SpSurfaceBorder)

            // Real customer reviews section (clearly separated)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Forum, null, tint = SpTextSecondary, modifier = Modifier.size(18.dp))
                Text("Исходные отзывы покупателей", style = MaterialTheme.typography.titleSmall, color = SpTextSecondary)
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SpBgPrimary,
                border = BorderStroke(1.dp, SpSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = record.rawReviewsText,
                    style = MaterialTheme.typography.bodySmall,
                    color = SpTextSecondary,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}
