package com.vitalis.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalis.data.LibraryRepository
import com.vitalis.data.db.DocumentEntity
import com.vitalis.data.db.PassageEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DocumentViewModel(private val library: LibraryRepository) : ViewModel() {

    private val _document = MutableStateFlow<DocumentEntity?>(null)
    val document: StateFlow<DocumentEntity?> = _document.asStateFlow()

    private val _passages = MutableStateFlow<List<PassageEntity>>(emptyList())
    val passages: StateFlow<List<PassageEntity>> = _passages.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted.asStateFlow()

    fun open(documentId: String) {
        if (_document.value?.id == documentId) return
        viewModelScope.launch {
            _loading.value = true
            _document.value = library.document(documentId)
            _passages.value = library.passages(documentId)
            if (_document.value != null) library.markOpened(documentId)
            _loading.value = false
        }
    }

    fun toggleFavorite() {
        val id = _document.value?.id ?: return
        viewModelScope.launch {
            library.toggleFavorite(id)
            _document.value = library.document(id)
        }
    }

    fun delete(onDone: () -> Unit) {
        val id = _document.value?.id ?: return
        viewModelScope.launch {
            library.delete(id)
            _deleted.value = true
            onDone()
        }
    }

    fun updateMetadata(title: String, source: String, category: String) {
        val id = _document.value?.id ?: return
        viewModelScope.launch {
            library.updateMetadata(id, title, source, category)
            _document.value = library.document(id)
        }
    }
}
