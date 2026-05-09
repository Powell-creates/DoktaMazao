package com.example.doktamazao.ui.viewmodel

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.doktamazao.util.dataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class NotesViewModel : ViewModel() {
    private val NOTES_KEY = stringPreferencesKey("farmer_notes")
    private val IMAGE_URI_KEY = stringPreferencesKey("note_image_uri")

    private val _notesText = MutableStateFlow("")
    val notesText: StateFlow<String> = _notesText.asStateFlow()

    private val _imageUri = MutableStateFlow<String?>(null)
    val imageUri: StateFlow<String?> = _imageUri.asStateFlow()

    private lateinit var context: Context

    fun init(context: Context) {
        this.context = context
    }

    fun loadNotes() {
        viewModelScope.launch {
            context.dataStore.data.map { prefs ->
                Pair(
                    prefs[NOTES_KEY] ?: "",
                    prefs[IMAGE_URI_KEY]
                )
            }.collect { (text, imageUri) ->
                _notesText.value = text
                _imageUri.value = imageUri
            }
        }
    }

    fun saveNotes(text: String, imageUri: String? = _imageUri.value) {
        viewModelScope.launch {
            context.dataStore.edit { prefs ->
                prefs[NOTES_KEY] = text
                if (imageUri != null) {
                    prefs[IMAGE_URI_KEY] = imageUri
                } else {
                    prefs.remove(IMAGE_URI_KEY)
                }
            }
            _notesText.value = text
            _imageUri.value = imageUri
        }
    }

    fun setImageUri(uri: String?) {
        _imageUri.value = uri
    }

    fun clearNotes() {
        viewModelScope.launch {
            context.dataStore.edit { prefs ->
                prefs.remove(NOTES_KEY)
                prefs.remove(IMAGE_URI_KEY)
            }
            _notesText.value = ""
            _imageUri.value = null
        }
    }
}