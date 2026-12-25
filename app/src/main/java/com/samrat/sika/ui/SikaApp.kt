package com.samrat.sika.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.samrat.sika.SikaViewModel
import com.samrat.sika.data.AppSettings
import com.samrat.sika.data.ChatMessageEntity
import com.samrat.sika.data.NoteEntity
import com.samrat.sika.domain.AssistantAction
import java.text.DateFormat
import java.util.Date

private enum class Destination(val label: String, val marker: String) {
    Home("Home", "⌂"),
    Chat("Chat", "✦"),
    Notes("Notes", "▤"),
    History("History", "◷"),
    Settings("Settings", "⚙"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SikaApp(
    viewModel: SikaViewModel,
    settings: AppSettings,
    onSpeak: (String) -> Unit,
) {
    val context = LocalContext.current
    val notes by viewModel.notes.collectAsState()
    val messages by viewModel.messages.collectAsState()
    var destination by rememberSaveable { mutableStateOf(Destination.Home) }
    var listening by remember { mutableStateOf(false) }
    var voiceStatus by remember { mutableStateOf<String?>(null) }
    var pendingAction by remember { mutableStateOf<AssistantAction?>(null) }
    var clearHistoryPrompt by remember { mutableStateOf(false) }

    val speechIntent = remember(settings.speechLanguage) {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, settings.speechLanguage)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to SIKA")
        }
    }
    val voiceCallback = remember { mutableStateOf<((String?) -> Unit)?>(null) }
    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        listening = false
        val recognized = if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        } else null
        voiceCallback.value?.invoke(recognized)
        voiceCallback.value = null
        if (recognized.isNullOrBlank()) voiceStatus = "No speech captured. Try again when ready."
    }
    val microphonePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            speechLauncher.launch(speechIntent)
        } else {
            listening = false
            voiceCallback.value?.invoke(null)
            voiceCallback.value = null
            voiceStatus = "Microphone permission is needed for voice input. Text chat and notes remain available."
        }
    }

    val startVoice: ((String?) -> Unit) -> Unit = { callback ->
        voiceCallback.value = callback
        listening = true
        voiceStatus = "Listening… speech recognition is provided by your Android speech service."
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            try {
                speechLauncher.launch(speechIntent)
            } catch (_: Exception) {
                listening = false
                voiceCallback.value?.invoke(null)
                voiceCallback.value = null
                voiceStatus = "No compatible speech-recognition app or service was found."
            }
        } else {
            microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val sendMessage: (String) -> Unit = { raw ->
        val text = raw.trim()
        if (text.isNotEmpty()) {
            val response = viewModel.sendMessage(text)
            response.action?.let { pendingAction = it }
            onSpeak(response.message)
            destination = Destination.Chat
        }
    }

    if (!settings.onboardingComplete) {
        AlertDialog(
            onDismissRequest = { viewModel.finishOnboarding() },
            title = { Text("Welcome to SIKA") },
            text = {
                Text("Your personal Android assistant. Notes and settings stay on this device. Voice recognition uses your Android speech service and may require internet. Cloud AI is not connected in this build.")
            },
            confirmButton = {
                Button(onClick = { viewModel.finishOnboarding() }) { Text("Get started") }
            },
        )
    }

    pendingAction?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = { Text("Confirm device action") },
            text = {
                Text("SIKA will open another Android app or system screen. It will not make calls or change protected settings automatically.")
            },
            confirmButton = {
                Button(onClick = {
                    val opened = DeviceActionLauncher.launch(context, action)
                    voiceStatus = if (opened) "Opened successfully." else "No supported Android app was found for this action."
                    pendingAction = null
                }) { Text("Continue") }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) { Text("Cancel") }
            },
        )
    }

    if (clearHistoryPrompt) {
        AlertDialog(
            onDismissRequest = { clearHistoryPrompt = false },
            title = { Text("Clear conversation history?") },
            text = { Text("This permanently deletes the saved conversation history on this device.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.clearHistory()
                    clearHistoryPrompt = false
                }) { Text("Clear history") }
            },
            dismissButton = {
                TextButton(onClick = { clearHistoryPrompt = false }) { Text("Cancel") }
            },
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SIKA", fontWeight = FontWeight.Bold)
                        Text(
                            if (listening) "LISTENING" else "LOCAL MODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (listening) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { item ->
                    NavigationBarItem(
                        selected = destination == item,
                        onClick = { destination = item },
                        icon = { Text(item.marker) },
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
        ) {
            when (destination) {
                Destination.Home -> HomeScreen(
                    noteCount = notes.size,
                    messageCount = messages.size,
                    listening = listening,
                    voiceStatus = voiceStatus,
                    onVoice = { startVoice { transcript -> if (!transcript.isNullOrBlank()) sendMessage(transcript) } },
                    onNavigate = { destination = it },
                )
                Destination.Chat -> ChatScreen(
                    messages = messages,
                    onSend = sendMessage,
                    onVoice = { startVoice { transcript -> if (!transcript.isNullOrBlank()) sendMessage(transcript) } },
                    voiceStatus = voiceStatus,
                )
                Destination.Notes -> NotesScreen(
                    notes = notes,
                    onSave = viewModel::saveNote,
                    onDelete = viewModel::deleteNote,
                )
                Destination.History -> HistoryScreen(
                    messages = messages,
                    onClear = { clearHistoryPrompt = true },
                )
                Destination.Settings -> SettingsScreen(
                    settings = settings,
                    onTheme = viewModel::setThemeMode,
                    onAccent = viewModel::setAccent,
                    onLanguage = viewModel::setSpeechLanguage,
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    noteCount: Int,
    messageCount: Int,
    listening: Boolean,
    voiceStatus: String?,
    onVoice: () -> Unit,
    onNavigate: (Destination) -> Unit,
) {
    val scale by animateFloatAsState(if (listening) 1.08f else 1f, label = "voiceButtonScale")
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Spacer(Modifier.height(6.dp))
            Text("Good day", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("What can I help you with?", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(if (listening) "I'm listening" else "Talk to SIKA", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onVoice,
                        modifier = Modifier.size(112.dp).scale(scale),
                        shape = CircleShape,
                    ) {
                        Text(if (listening) "•••" else "MIC", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Tap to speak · English and Bangla where supported", style = MaterialTheme.typography.bodySmall)
                    voiceStatus?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Saved notes", noteCount.toString(), Modifier.weight(1f))
                StatCard("Chat messages", messageCount.toString(), Modifier.weight(1f))
            }
        }
        item { Text("Quick actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onNavigate(Destination.Chat) }, modifier = Modifier.fillMaxWidth()) {
                    Text("✦  Start a conversation")
                }
                OutlinedButton(onClick = { onNavigate(Destination.Notes) }, modifier = Modifier.fillMaxWidth()) {
                    Text("▤  Open my notes")
                }
                OutlinedButton(onClick = { onNavigate(Destination.Settings) }, modifier = Modifier.fillMaxWidth()) {
                    Text("⚙  Personalize SIKA")
                }
            }
        }
        item {
            Text(
                "Local-first privacy · Speech service may use online recognition · Cloud AI not configured",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ChatScreen(
    messages: List<ChatMessageEntity>,
    onSend: (String) -> Unit,
    onVoice: () -> Unit,
    voiceStatus: String?,
) {
    var text by rememberSaveable { mutableStateOf("") }
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (messages.isEmpty()) {
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Text(
                            "Hello! Try 'what time is it', 'open Wi-Fi settings', or 'search for Android Compose'.",
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
            items(messages, key = { it.id }) { message ->
                val user = message.role == "user"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (user) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(if (user) "YOU" else "SIKA", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text(message.content)
                        TextButton(onClick = {
                            clipboard.setText(androidx.compose.ui.text.AnnotatedString(message.content))
                        }) { Text("Copy") }
                    }
                }
            }
        }
        voiceStatus?.let {
            Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onVoice) { Text("MIC") }
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message SIKA…") },
                maxLines = 3,
            )
            Button(
                onClick = {
                    val message = text
                    text = ""
                    onSend(message)
                },
                enabled = text.isNotBlank(),
            ) { Text("Send") }
        }
    }
}

@Composable
private fun NotesScreen(
    notes: List<NoteEntity>,
    onSave: (Long?, String, String) -> Unit,
    onDelete: (NoteEntity) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<NoteEntity?>(null) }
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<NoteEntity?>(null) }
    val filtered = notes.filter {
        it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("My notes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Button(onClick = { editing = null; showEditor = true }) { Text("New note") }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search notes") },
            singleLine = true,
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (filtered.isEmpty()) {
                item { Text("No notes yet. Create one to save it on this device.", modifier = Modifier.padding(12.dp)) }
            }
            items(filtered, key = { it.id }) { note ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(note.title, fontWeight = FontWeight.Bold)
                        Text(note.content, maxLines = 4)
                        Text(
                            "Updated " + DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(note.updatedAt)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { editing = note; showEditor = true }) { Text("Edit") }
                            TextButton(onClick = { pendingDelete = note }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        NoteEditorDialog(
            note = editing,
            onDismiss = { showEditor = false },
            onSave = { title, body ->
                onSave(editing?.id, title, body)
                showEditor = false
            },
        )
    }
    pendingDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete note?") },
            text = { Text("This note will be permanently removed from this device.") },
            confirmButton = {
                Button(onClick = { onDelete(note); pendingDelete = null }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun NoteEditorDialog(
    note: NoteEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var title by remember(note?.id) { mutableStateOf(note?.title.orEmpty()) }
    var body by remember(note?.id) { mutableStateOf(note?.content.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (note == null) "New note" else "Edit note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Note") }, minLines = 4)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(title, body) }, enabled = title.isNotBlank() || body.isNotBlank()) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun HistoryScreen(messages: List<ChatMessageEntity>, onClear: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Conversation history", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            TextButton(onClick = onClear, enabled = messages.isNotEmpty()) { Text("Clear") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (messages.isEmpty()) item { Text("Your saved conversations will appear here.") }
            items(messages, key = { it.id }) { message ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(if (message.role == "user") "YOU" else "SIKA", style = MaterialTheme.typography.labelSmall)
                        Text(message.content)
                        Text(
                            DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(message.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    settings: AppSettings,
    onTheme: (String) -> Unit,
    onAccent: (String) -> Unit,
    onLanguage: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item {
            SettingsGroup("Appearance") {
                Text("Theme")
                ChoiceRow(
                    values = listOf("system" to "System", "light" to "Light", "dark" to "Dark"),
                    selected = settings.themeMode,
                    onSelect = onTheme,
                )
                Text("Accent color")
                ChoiceRow(
                    values = listOf("violet" to "Violet", "blue" to "Blue", "mint" to "Mint"),
                    selected = settings.accent,
                    onSelect = onAccent,
                )
            }
        }
        item {
            SettingsGroup("Voice") {
                Text("Speech recognition language")
                ChoiceRow(
                    values = listOf("en-US" to "English", "bn-BD" to "বাংলা"),
                    selected = settings.speechLanguage,
                    onSelect = onLanguage,
                )
                Text(
                    "Text-to-speech and recognition depend on language packs and services installed on your phone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            SettingsGroup("Privacy and availability") {
                Text("Notes and chat history are stored locally in the app database.")
                Text("Microphone permission is requested only when you start voice input.")
                Text("Speech recognition may send audio to the device's selected speech provider. Check that provider's privacy policy.")
                Text("Cloud AI, cloud sync and background reminders are not enabled in this initial build.")
            }
        }
        item {
            SettingsGroup("About SIKA") {
                Text("SIKA AI Assistant")
                Text("Android application · com.samrat.sika")
                Text("A native Android companion to the SIKA Windows assistant.")
                Text("Version 0.1.0 · Development build")
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun ChoiceRow(
    values: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        values.forEach { (value, label) ->
            FilterChip(
                selected = selected == value,
                onClick = { onSelect(value) },
                label = { Text(label) },
            )
        }
    }
}
