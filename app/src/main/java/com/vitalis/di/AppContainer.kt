package com.vitalis.di

import android.content.Context
import com.vitalis.core.settings.SettingsStore
import com.vitalis.data.LibraryRepository
import com.vitalis.data.db.VitalisDatabase
import com.vitalis.tools.ToolRegistry

/**
 * Injection de dépendances manuelle : suffisant pour cette taille de projet,
 * et instantané au démarrage (pas de génération de code).
 */
class AppContainer(val context: Context) {

    val database: VitalisDatabase = VitalisDatabase.get(context)
    val settings: SettingsStore = SettingsStore(context)
    val library: LibraryRepository = LibraryRepository(context, database)
    val tools: ToolRegistry = ToolRegistry.default()
}
