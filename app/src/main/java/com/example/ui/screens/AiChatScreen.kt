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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.core.formatTimestampRu
import com.example.data.model.ChatMessage
import com.example.data.model.ProductItem
import com.example.data.model.UiState
import com.example.ui.components.EfMonogramBadge
import com.example.ui.components.NeonSurfaceCard
import com.example.ui.theme.SpBgPrimary
import com.example.ui.theme.SpBgSecondary
import com.example.ui.theme.SpError
import com.example.ui.theme.SpErrorContainer
import com.example.ui.theme.SpPurpleDim
import com.example.ui.theme.SpPurpleGlow
import com.example.ui.theme.SpPurpleNeon
import com.example.ui.theme.SpPurplePrimary
import com.example.ui.theme.SpSurfaceBorder
import com.example.ui.theme.SpSurfaceCard
import com.example.ui.theme.SpTextSecondary
import com.example.ui.viewmodel.AiStreamState

@Composable
fun AiChatScreen(
    chatHistoryState: UiState<List<ChatMessage>>,
    streamState: AiStreamState,
    catalogProducts: List<ProductItem>,
    initialPrompt: String? = null,
    onConsumeInitialPrompt: () -> Unit = {},
    onSendMessage: (String, List<ProductItem>) -> Unit,
    onDismissError: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    val messages = (chatHistoryState as? UiState.Success)?.data.orEmpty()
    val listState = rememberLazyListState()
    val isBusy = streamState is AiStreamState.Loading || streamState is AiStreamState.Streaming

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            onSendMessage(initialPrompt, catalogProducts)
            onConsumeInitialPrompt()
        }
    }

    LaunchedEffect(messages.size, streamState) {
        val total = messages.size + if (streamState !is AiStreamState.Idle) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    val quickPrompts = remember {
        listOf(
            "Какой смартфон лучше купить за 30 000 рублей?",
            "Как выбрать ноутбук для работы и учёбы?",
            "На что смотреть при сравнении наушников с ANC?",
            "Что проверить в отзывах перед покупкой ТВ?"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpBgPrimary)
            .imePadding()
            .testTag("ai_chat_screen")
    ) {
        // Header
        Surface(color = SpBgSecondary, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EfMonogramBadge(size = 36.dp)
                    Column {
                        Text("SmartPrice AI", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(
                            text = if (isBusy) "Анализирует запрос..." else "Помощник покупателя • Firebase AI",
                            style = MaterialTheme.typography.bodySmall,
                            color = SpPurpleGlow
                        )
                    }
                }
                if (messages.isNotEmpty()) {
                    IconButton(onClick = onClearHistory, modifier = Modifier.testTag("ai_clear_history_button")) {
                        Icon(Icons.Outlined.DeleteOutline, "Очистить историю", tint = SpTextSecondary)
                    }
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty() && streamState is AiStreamState.Idle) {
                item {
                    NeonSurfaceCard(glow = true, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, null, tint = SpPurpleGlow)
                                Text("Чем помочь с выбором?", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                            Text(
                                "Задайте вопрос о характеристиках, бюджете или сравнении моделей. AI опирается на проверенный каталог и честно предупреждает, если цены магазинов ещё не подключены.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SpTextSecondary
                            )
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Примеры запросов:", style = MaterialTheme.typography.labelMedium, color = SpPurpleGlow)
                        quickPrompts.forEach { sample ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SpSurfaceCard,
                                border = BorderStroke(1.dp, SpSurfaceBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSendMessage(sample, catalogProducts) }
                            ) {
                                Text(
                                    text = sample,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id.ifBlank { it.hashCode().toString() } }) { msg ->
                ChatBubble(msg = msg)
            }

            when (streamState) {
                is AiStreamState.Loading -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SpSurfaceCard,
                            border = BorderStroke(1.dp, SpPurpleGlow.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = SpPurpleGlow,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("SmartPrice AI формирует ответ...", style = MaterialTheme.typography.bodyMedium, color = SpPurpleGlow)
                            }
                        }
                    }
                }
                is AiStreamState.Streaming -> {
                    item {
                        AiReplyCard(text = streamState.text, isStreaming = true)
                    }
                }
                is AiStreamState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SpErrorContainer,
                            border = BorderStroke(1.dp, SpError.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Outlined.ErrorOutline, null, tint = SpError)
                                Text(streamState.message, style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.weight(1f))
                                TextButton(onClick = onDismissError) { Text("ОК", color = SpError) }
                            }
                        }
                    }
                }
                AiStreamState.Idle -> Unit
            }
        }

        // Quick suggestions strip when conversation already started
        if (messages.isNotEmpty() && !isBusy) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickPrompts) { prompt ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SpSurfaceCard,
                        border = BorderStroke(1.dp, SpSurfaceBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onSendMessage(prompt, catalogProducts) }
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = SpPurpleGlow,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Input bar
        Surface(color = SpBgSecondary, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Спросите про товар, бюджет или отзывы...", color = SpTextSecondary) },
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (input.isNotBlank() && !isBusy) {
                                onSendMessage(input, catalogProducts)
                                input = ""
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SpPurpleNeon,
                        unfocusedBorderColor = SpSurfaceBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = SpPurpleGlow
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            if (input.isNotBlank() && !isBusy) {
                                Brush.linearGradient(listOf(SpPurplePrimary, SpPurpleNeon))
                            } else {
                                Brush.linearGradient(listOf(SpSurfaceCard, SpSurfaceCard))
                            }
                        )
                        .clickable(enabled = input.isNotBlank() && !isBusy) {
                            onSendMessage(input, catalogProducts)
                            input = ""
                        }
                        .testTag("ai_chat_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = "Отправить сообщение",
                        tint = if (input.isNotBlank() && !isBusy) Color.White else SpTextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(msg: ChatMessage) {
    val isUser = msg.sender == "user"
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        if (isUser) {
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .background(
                        Brush.horizontalGradient(listOf(SpPurplePrimary, SpPurpleNeon)),
                        RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
                    )
            ) {
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        } else {
            AiReplyCard(text = msg.text, isStreaming = false)
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = formatTimestampRu(msg.createdAt),
            style = MaterialTheme.typography.labelSmall,
            color = SpTextSecondary.copy(alpha = 0.7f),
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }
}

@Composable
private fun AiReplyCard(text: String, isStreaming: Boolean) {
    Surface(
        shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
        color = SpSurfaceCard,
        border = BorderStroke(1.dp, if (isStreaming) SpPurpleNeon else SpPurpleDim),
        modifier = Modifier.widthIn(max = 340.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.AutoAwesome, null, tint = SpPurpleGlow, modifier = Modifier.size(16.dp))
                Text(
                    text = if (isStreaming) "SmartPrice AI • печатает..." else "SmartPrice AI",
                    style = MaterialTheme.typography.labelSmall,
                    color = SpPurpleGlow
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }
}
