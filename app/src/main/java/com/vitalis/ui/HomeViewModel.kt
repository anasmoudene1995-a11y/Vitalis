package com.vitalis.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalis.data.LibraryRepository
import com.vitalis.data.SearchHit
import com.vitalis.data.db.DocumentEntity
import com.vitalis.tools.ClinicalTool
import com.vitalis.tools.ToolRegistry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class HomeViewModel(
    private val library: LibraryRepository,
    private val registry: ToolRegistry,
) : ViewModel() {

    val tools: List<ClinicalTool> = registry.tools

    val documents: StateFlow<List<DocumentEntity>> =
        library.documents.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favorites: StateFlow<List<DocumentEntity>> =
        library.favorites.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recent: StateFlow<List<DocumentEntity>> =
        library.recent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categories: StateFlow<List<String>> =
        library.categories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val documentCount: StateFlow<Int> =
        library.documentCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _hits = MutableStateFlow<List<SearchHit>>(emptyList())
    val hits: StateFlow<List<SearchHit>> = _hits.asStateFlow()

    private val _searching = MutableStateFlow(false)
    val searching: StateFlow<Boolean> = _searching.asStateFlow()

    init {
        viewModelScope.launch {
            _query
                .debounce(250)
                .distinctUntilChanged()
                .collectLatest { value ->
                    if (value.isBlank()) {
                        _hits.value = emptyList()
                        _searching.value = false
                        return@collectLatest
                    }
                    _searching.value = true
                    _hits.value = runCatching { library.search(value) }.getOrDefault(emptyList())
                    _searching.value = false
                }
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun clearQuery() {
        _query.value = ""
    }

    fun toggleFavorite(documentId: String) {
        viewModelScope.launch { library.toggleFavorite(documentId) }
    }
}
