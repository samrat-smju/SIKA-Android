package com.samrat.sika

import android.app.Application
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.samrat.sika.data.AppSettings
import com.samrat.sika.data.NoteEntity
import com.samrat.sika.data.SikaRepository
import com.samrat.sika.domain.AssistantResponse
import com.samrat.sika.domain.LocalAssistant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val Application.sikaDataStore by preferencesDataStore(name = "sika_preferences")

class SikaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SikaRepository(application)
    private val chatTurnMutex = Mutex()

    val notes = repository.notes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList(),
    )

    val messages = repository.messages.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList(),
    )

    val settings = application.sikaDataStore.data.map { preferences ->
        AppSettings(
            themeMode = preferences[stringPreferencesKey("theme_mode")] ?: "system",
            accent = preferences[stringPreferencesKey("accent")] ?: "violet",
            speechLanguage = preferences[stringPreferencesKey("speech_language")] ?: "en-US",
            onboardingComplete = preferences[booleanPreferencesKey("onboarding_complete")] ?: false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun sendMessage(text: String): AssistantResponse {
        val response = LocalAssistant.respond(text)
        viewModelScope.launch {
            chatTurnMutex.withLock {
                withContext(Dispatchers.IO) {
                    repository.addTurn(text.trim(), response.message)
                }
            }
        }
        return response
    }

    fun saveNote(id: Long?, title: String, content: String) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveNote(id, title.ifBlank { "Untitled note" }, content)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch(Dispatchers.IO) { repository.deleteNote(note) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            chatTurnMutex.withLock {
                withContext(Dispatchers.IO) { repository.clearMessages() }
            }
        }
    }

    fun setThemeMode(value: String) = updatePreference("theme_mode", value)
    fun setAccent(value: String) = updatePreference("accent", value)
    fun setSpeechLanguage(value: String) = updatePreference("speech_language", value)

    fun finishOnboarding() {
        viewModelScope.launch {
            getApplication<Application>().sikaDataStore.edit {
                it[booleanPreferencesKey("onboarding_complete")] = true
            }
        }
    }

    private fun updatePreference(key: String, value: String) {
        viewModelScope.launch {
            getApplication<Application>().sikaDataStore.edit {
                it[stringPreferencesKey(key)] = value
            }
        }
    }
}
