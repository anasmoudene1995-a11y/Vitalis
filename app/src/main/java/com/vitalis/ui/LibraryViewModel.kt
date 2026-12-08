package com.vitalis.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalis.data.ImportOutcome
import com.vitalis.data.LibraryRepository
import com.vitalis.data.PackOutcome
import com.vitalis.data.db.DocumentEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ImportProgress(
    val current: Int,
    val total: Int,
    val fileName: String,
)

class LibraryViewModel(
    context: Context,
    private val library: LibraryRepository,
) : ViewModel() {

    val context: Context = context.applicationContext

    val documents: StateFlow<List<DocumentEntity>> =
        library.documents.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val documentCount: StateFlow<Int> =
        library.documentCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val favorites: StateFlow<List<DocumentEntity>> =
        library.favorites.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _importing = MutableStateFlow(false)
    val importing: StateFlow<Boolean> = _importing.asStateFlow()

    private val _progress = MutableStateFlow<ImportProgress?>(null)
    val progress: StateFlow<ImportProgress?> = _progress.asStateFlow()

    private val _outcomes = MutableStateFlow<List<ImportOutcome>>(emptyList())
    val outcomes: StateFlow<List<ImportOutcome>> = _outcomes.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    fun import(uris: List<Uri>) {
        if (uris.isEmpty() || _importing.value) return
        viewModelScope.launch {
            _importing.value = true
            _outcomes.value = emptyList()
            try {
                _outcomes.value = library.import(uris) { index, total, fileName ->
                    _progress.value = ImportProgress(index + 1, total, fileName)
                }
            } finally {
                _progress.value = null
                _importing.value = false
            }
        }
    }

    fun dismissOutcomes() {
        _outcomes.value = emptyList()
    }

    fun delete(documentId: String) {
        viewModelScope.launch { library.delete(documentId) }
    }

    fun toggleFavorite(documentId: String) {
        viewModelScope.launch { library.toggleFavorite(documentId) }
    }

    fun updateMetadata(documentId: String, title: String, source: String, category: String) {
        viewModelScope.launch { library.updateMetadata(documentId, title, source, category) }
    }

    fun importPack(uri: Uri) {
        if (_importing.value) return
        viewModelScope.launch {
            _importing.value = true
            _outcomes.value = emptyList()
            try {
                val outcome = library.importPack(uri) { current, total, label ->
                    _progress.value = ImportProgress(current, total, label)
                }
                _outcomes.value = when (outcome) {
                    is PackOutcome.Imported -> listOf(
                        ImportOutcome.Imported(
                            documentId = "pack-${outcome.edition}",
                            title = "Protocoles ${outcome.edition} · ${outcome.documents} chapitres · ${outcome.figures} figures",
                            passages = outcome.passages,
                        ),
                    )
                    is PackOutcome.AlreadyImported -> listOf(
                        ImportOutcome.Duplicate("Protocoles ${outcome.source} (déjà importé)"),
                    )
                    is PackOutcome.Failed -> listOf(
                        ImportOutcome.Failed("Protocoles.zip", outcome.message ?: "échec"),
                    )
                }
            } finally {
                _progress.value = null
                _importing.value = false
            }
        }
    }
}
