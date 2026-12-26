package com.seekdeep.app.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seekdeep.app.data.DeepSeekClient
import com.seekdeep.app.data.PreferencesManager
import com.seekdeep.app.model.ChatMessage
import com.seekdeep.app.ui.theme.SeekDeepColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeekDeepScreen() {
    val context = LocalContext.current
    val prefs = remember { PreferencesManager(context) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var apiKey by remember { mutableStateOf(prefs.getApiKey()) }
    var model by remember { mutableStateOf(prefs.getModel()) }
    var systemPrompt by remember { mutableStateOf(prefs.getSystemPrompt()) }
    var showSettings by remember { mutableStateOf(apiKey.isBlank()) }

    val messages = remember { mutableStateListOf<ChatMessage>() }
    var input by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    fun sendPrompt(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || isLoading) return
        if (apiKey.isBlank()) {
            showSettings = true
            Toast.makeText(context, "يرجى حفظ مفتاح API أولاً", Toast.LENGTH_SHORT).show()
            return
        }

        input = ""
        messages.add(ChatMessage(role = "user", content = trimmed))
        isLoading = true

        scope.launch {
            val result = DeepSeekClient.sendMessage(
                apiKey = apiKey,
                model = model,
                systemPrompt = systemPrompt,
                history = messages.toList()
            )
            messages.add(
                ChatMessage(
                    role = "assistant",
                    content = result.content,
                    reasoning = result.reasoning,
                    isError = result.isError
                )
            )
            isLoading = false
        }
    }

    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            val target = if (isLoading) messages.size else messages.lastIndex
            listState.animateScrollToItem(target.coerceAtLeast(0))
        }
    }

    Scaffold(
        containerColor = SeekDeepColors.Background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SeekDeepColors.Surface,
                    titleContentColor = SeekDeepColors.TextPrimary
                ),
                navigationIcon = {
                    if (showSettings && apiKey.isNotBlank()) {
                        IconButton(onClick = { showSettings = false }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "رجوع",
                                tint = SeekDeepColors.TextPrimary
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF4D6BFE), Color(0xFF7B9BFF))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                title = {
                    Column(modifier = Modifier.padding(start = 6.dp)) {
                        Text(
                            text = if (showSettings) "إعدادات SeekDeep" else "SeekDeep",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (!showSettings) {
                            val badgeLabel = if (model == PreferencesManager.MODEL_REASONER) {
                                "DeepSeek Reasoner (R1)"
                            } else {
                                "DeepSeek Chat (V3)"
                            }
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = SeekDeepColors.Primary
                            )
                        }
                    }
                },
                actions = {
                    if (!showSettings && messages.isNotEmpty()) {
                        IconButton(onClick = { messages.clear() }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "مسح المحادثة",
                                tint = SeekDeepColors.TextSecondary
                            )
                        }
                    }
                    if (!showSettings) {
                        IconButton(onClick = { showSettings = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "الإعدادات",
                                tint = SeekDeepColors.TextSecondary
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HorizontalDivider(color = SeekDeepColors.Border, thickness = 1.dp)

            if (showSettings) {
                SettingsView(
                    initialApiKey = apiKey,
                    initialModel = model,
                    initialSystemPrompt = systemPrompt,
                    onSave = { newKey, newModel, newPrompt ->
                        apiKey = newKey.trim()
                        model = newModel
                        systemPrompt = newPrompt.trim()
                        prefs.setApiKey(apiKey)
                        prefs.setModel(model)
                        prefs.setSystemPrompt(systemPrompt)
                        showSettings = false
                        Toast.makeText(context, "تم حفظ الإعدادات", Toast.LENGTH_SHORT).show()
                    }
                )
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (messages.isEmpty()) {
                        WelcomeView(onSuggestionClick = { sendPrompt(it) })
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                horizontal = 14.dp,
                                vertical = 16.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                MessageBubble(message = msg)
                            }
                            if (isLoading) {
                                item(key = "typing_indicator") {
                                    TypingIndicator()
                                }
                            }
                        }
                    }
                }

                ComposerBar(
                    value = input,
                    onValueChange = { input = it },
                    isLoading = isLoading,
                    onSend = { sendPrompt(input) }
                )
            }
        }
    }
}

@Composable
private fun SettingsView(
    initialApiKey: String,
    initialModel: String,
    initialSystemPrompt: String,
    onSave: (String, String, String) -> Unit
) {
    var apiKey by remember(initialApiKey) { mutableStateOf(initialApiKey) }
    var selectedModel by remember(initialModel) { mutableStateOf(initialModel) }
    var systemPrompt by remember(initialSystemPrompt) { mutableStateOf(initialSystemPrompt) }
    var showKey by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .imePadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Surface(
            color = SeekDeepColors.Surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, SeekDeepColors.Border)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        tint = SeekDeepColors.Primary
                    )
                    Text(
                        text = "مفتاح DeepSeek API",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Text(
                    text = "يُحفظ المفتاح محلياً على جهازك فقط. يمكنك الحصول عليه من platform.deepseek.com",
                    style = MaterialTheme.typography.bodyMedium
                )

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("sk-...", color = SeekDeepColors.TextSecondary) },
                    visualTransformation = if (showKey) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                imageVector = if (showKey) {
                                    Icons.Rounded.VisibilityOff
                                } else {
                                    Icons.Rounded.Visibility
                                },
                                contentDescription = "إظهار أو إخفاء المفتاح",
                                tint = SeekDeepColors.TextSecondary
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SeekDeepColors.Primary,
                        unfocusedBorderColor = SeekDeepColors.Border,
                        focusedContainerColor = SeekDeepColors.SurfaceVariant,
                        unfocusedContainerColor = SeekDeepColors.SurfaceVariant,
                        focusedTextColor = SeekDeepColors.TextPrimary,
                        unfocusedTextColor = SeekDeepColors.TextPrimary
                    )
                )
            }
        }

        Surface(
            color = SeekDeepColors.Surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, SeekDeepColors.Border)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Psychology,
                        contentDescription = null,
                        tint = SeekDeepColors.Primary
                    )
                    Text(
                        text = "النموذج المستخدم",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = selectedModel == PreferencesManager.MODEL_CHAT,
                        onClick = { selectedModel = PreferencesManager.MODEL_CHAT },
                        label = { Text("DeepSeek Chat") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SeekDeepColors.PrimarySoft,
                            selectedLabelColor = SeekDeepColors.TextPrimary
                        )
                    )
                    FilterChip(
                        selected = selectedModel == PreferencesManager.MODEL_REASONER,
                        onClick = { selectedModel = PreferencesManager.MODEL_REASONER },
                        label = { Text("Reasoner R1") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SeekDeepColors.PrimarySoft,
                            selectedLabelColor = SeekDeepColors.TextPrimary
                        )
                    )
                }

                Text(
                    text = if (selectedModel == PreferencesManager.MODEL_REASONER) {
                        "مناسب للمسائل المنطقية والبرمجية المعقدة مع عرض خطوات التفكير."
                    } else {
                        "سريع ومتوازن للمحادثات اليومية والترجمة والكتابة."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Surface(
            color = SeekDeepColors.Surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, SeekDeepColors.Border)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "توجيه المساعد (System Prompt)",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedTextField(
                    value = systemPrompt,
                    onValueChange = { systemPrompt = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SeekDeepColors.Primary,
                        unfocusedBorderColor = SeekDeepColors.Border,
                        focusedContainerColor = SeekDeepColors.SurfaceVariant,
                        unfocusedContainerColor = SeekDeepColors.SurfaceVariant,
                        focusedTextColor = SeekDeepColors.TextPrimary,
                        unfocusedTextColor = SeekDeepColors.TextPrimary
                    )
                )
            }
        }

        Button(
            onClick = { onSave(apiKey, selectedModel, systemPrompt) },
            enabled = apiKey.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SeekDeepColors.Primary,
                contentColor = Color.White,
                disabledContainerColor = SeekDeepColors.SurfaceVariant
            )
        ) {
            Text(
                text = "حفظ والبدء",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun WelcomeView(onSuggestionClick: (String) -> Unit) {
    val suggestions = listOf(
        "اشرح لي كيف يعمل الذكاء الاصطناعي ببساطة",
        "اكتب لي دالة Kotlin لفرز قائمة",
        "اقترح علي خطة لتعلّم البرمجة في 30 يوماً",
        "لخّص أهم النصائح لزيادة التركيز"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF4D6BFE), Color(0xFF7B9BFF))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "مرحباً بك في SeekDeep",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "اكتب سؤالك أو اختر أحد الاقتراحات السريعة للبدء",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            suggestions.forEach { prompt ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSuggestionClick(prompt) },
                    shape = RoundedCornerShape(14.dp),
                    color = SeekDeepColors.Surface,
                    border = BorderStroke(1.dp, SeekDeepColors.Border)
                ) {
                    Text(
                        text = prompt,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val isUser = message.role == "user"
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var showReasoning by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.Start else Arrangement.End
    ) {
        if (isUser) {
            Surface(
                modifier = Modifier.widthIn(max = 310.dp),
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomEnd = 18.dp,
                    bottomStart = 6.dp
                ),
                color = SeekDeepColors.UserBubble
            ) {
                Text(
                    text = message.content,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(0.95f),
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = 18.dp,
                    bottomEnd = 6.dp
                ),
                color = if (message.isError) SeekDeepColors.ErrorBg else SeekDeepColors.Surface,
                border = BorderStroke(
                    1.dp,
                    if (message.isError) SeekDeepColors.ErrorBorder else SeekDeepColors.Border
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (message.isError) {
                                    SeekDeepColors.ErrorText
                                } else {
                                    SeekDeepColors.Primary
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (message.isError) "تنبيه" else "SeekDeep",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (message.isError) {
                                    SeekDeepColors.ErrorText
                                } else {
                                    SeekDeepColors.Primary
                                }
                            )
                        }

                        if (!message.isError) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(message.content))
                                    Toast.makeText(
                                        context,
                                        "تم النسخ إلى الحافظة",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "نسخ",
                                    tint = SeekDeepColors.TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (!message.reasoning.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showReasoning = !showReasoning },
                            shape = RoundedCornerShape(10.dp),
                            color = SeekDeepColors.SurfaceVariant
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "خطوات التفكير",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SeekDeepColors.TextSecondary
                                    )
                                    Icon(
                                        imageVector = if (showReasoning) {
                                            Icons.Rounded.ExpandLess
                                        } else {
                                            Icons.Rounded.ExpandMore
                                        },
                                        contentDescription = null,
                                        tint = SeekDeepColors.TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                AnimatedVisibility(visible = showReasoning) {
                                    Text(
                                        text = message.reasoning,
                                        modifier = Modifier.padding(top = 6.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SeekDeepColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (message.isError) {
                            SeekDeepColors.ErrorText
                        } else {
                            SeekDeepColors.TextPrimary
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TypingIndicator() {
    val transition = rememberInfiniteTransition(label = "typing")
    val dot1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "d1"
    )
    val dot2 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 180, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "d2"
    )
    val dot3 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 360, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "d3"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SeekDeepColors.Surface,
            border = BorderStroke(1.dp, SeekDeepColors.Border)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "جاري التفكير",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SeekDeepColors.TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(dot1, dot2, dot3).forEach { alpha ->
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .alpha(alpha)
                                .clip(CircleShape)
                                .background(SeekDeepColors.Primary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposerBar(
    value: String,
    onValueChange: (String) -> Unit,
    isLoading: Boolean,
    onSend: () -> Unit
) {
    Surface(
        color = SeekDeepColors.Surface,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            HorizontalDivider(color = SeekDeepColors.Border, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.weight(1f),
                    maxLines = 5,
                    placeholder = {
                        Text(
                            text = "اكتب رسالتك هنا...",
                            color = SeekDeepColors.TextSecondary
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SeekDeepColors.Primary,
                        unfocusedBorderColor = SeekDeepColors.Border,
                        focusedContainerColor = SeekDeepColors.SurfaceVariant,
                        unfocusedContainerColor = SeekDeepColors.SurfaceVariant,
                        focusedTextColor = SeekDeepColors.TextPrimary,
                        unfocusedTextColor = SeekDeepColors.TextPrimary
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                val canSend = value.isNotBlank() && !isLoading
                Surface(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .clickable(enabled = canSend) { onSend() },
                    shape = CircleShape,
                    color = if (canSend) {
                        SeekDeepColors.Primary
                    } else {
                        SeekDeepColors.SurfaceVariant
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "إرسال",
                            tint = if (canSend) Color.White else SeekDeepColors.TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
