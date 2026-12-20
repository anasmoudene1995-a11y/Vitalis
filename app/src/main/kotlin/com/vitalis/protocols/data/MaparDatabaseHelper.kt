package com.vitalis.protocols.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File

/**
 * Ouvre la base SQLite MAPAR (protoc2022.db par défaut) embarquée dans les assets.
 *
 * Les assets sont en lecture seule : on copie le fichier .db dans le dossier privé de l'application
 * (files/) au premier lancement, puis on l'ouvre directement en lecture seule.
 */
class MaparDatabaseHelper private constructor(
  context: Context,
  private val dbFileName: String,
) {
  private val appContext: Context = context.applicationContext

  /** Copie la base depuis les assets vers files/ si absente ou vide. */
  fun ensureDatabase(): File {
    val target = File(appContext.filesDir, dbFileName)
    if (!target.exists() || target.length() == 0L) {
      appContext.assets.open("databases/$dbFileName").use { input ->
        target.outputStream().use { output ->
          input.copyTo(output)
        }
      }
    }
    return target
  }

  /** Ouvre la base copiée dans files/ en lecture seule. */
  fun openReadOnly(): SQLiteDatabase {
    val target = ensureDatabase()
    return SQLiteDatabase.openDatabase(target.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
  }

  companion object {
    @Volatile private var instance: MaparDatabaseHelper? = null

    fun getInstance(context: Context, dbFileName: String = "protoc2022.db"): MaparDatabaseHelper {
      return instance ?: synchronized(this) {
        instance ?: MaparDatabaseHelper(context.applicationContext, dbFileName).also { instance = it }
      }
    }
  }
}
