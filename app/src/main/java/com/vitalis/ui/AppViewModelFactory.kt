package com.vitalis.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vitalis.di.AppContainer

class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(container.library, container.tools)
        modelClass.isAssignableFrom(LibraryViewModel::class.java) -> LibraryViewModel(
            context = container.context,
            library = container.library,
        )
        modelClass.isAssignableFrom(DocumentViewModel::class.java) -> DocumentViewModel(container.library)
        modelClass.isAssignableFrom(ToolsViewModel::class.java) -> ToolsViewModel(container.tools)
        else -> throw IllegalArgumentException("ViewModel inconnue : ${modelClass.name}")
    } as T
}
