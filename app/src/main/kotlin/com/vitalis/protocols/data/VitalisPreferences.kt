package com.vitalis.protocols.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class UserPrefsState(
  val bookmarkedProtocolIds: Set<String> = emptySet(),
  val highlightsByProtocol: Map<String, Set<String>> = emptyMap(),
  val fontScale: Float = 1.0f,
  val history: List<HistoryEntry> = emptyList(),
  val readNewsIds: Set<String> = emptySet(),
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

class VitalisPreferences(context: Context) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  private val json = Json { ignoreUnknownKeys = true }

  private val _state = MutableStateFlow(loadInitialState())
  val state: StateFlow<UserPrefsState> = _state.asStateFlow()

  private fun loadInitialState(): UserPrefsState {
    val bookmarks = prefs.getStringSet(KEY_BOOKMARKS, emptySet())?.toSet() ?: emptySet()
    val readNews = prefs.getStringSet(KEY_READ_NEWS, emptySet())?.toSet() ?: emptySet()
    val fontScale = prefs.getFloat(KEY_FONT_SCALE, 1.0f).coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
    val themeMode =
      runCatching {
          ThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
        }
        .getOrDefault(ThemeMode.SYSTEM)
    val highlights: Map<String, Set<String>> =
      prefs.getString(KEY_HIGHLIGHTS, null)?.let { raw ->
        runCatching { json.decodeFromString<Map<String, List<String>>>(raw).mapValues { it.value.toSet() } }
          .getOrDefault(emptyMap())
      } ?: emptyMap()
    val history: List<HistoryEntry> =
      prefs.getString(KEY_HISTORY, null)?.let { raw ->
        runCatching { json.decodeFromString<List<HistoryEntry>>(raw) }.getOrDefault(emptyList())
      } ?: emptyList()

    return UserPrefsState(
      bookmarkedProtocolIds = bookmarks,
      highlightsByProtocol = highlights,
      fontScale = fontScale,
      history = history,
      readNewsIds = readNews,
      themeMode = themeMode,
    )
  }

  fun markNewsRead(newsId: String) {
    if (_state.value.readNewsIds.contains(newsId)) return
    val updated = _state.value.readNewsIds + newsId
    prefs.edit().putStringSet(KEY_READ_NEWS, updated).apply()
    _state.value = _state.value.copy(readNewsIds = updated)
  }

  fun toggleBookmark(protocolId: String) {
    val updated =
      _state.value.bookmarkedProtocolIds.toMutableSet().apply {
        if (!add(protocolId)) remove(protocolId)
      }
    prefs.edit().putStringSet(KEY_BOOKMARKS, updated).apply()
    _state.value = _state.value.copy(bookmarkedProtocolIds = updated)
  }

  fun toggleHighlight(protocolId: String, blockId: String) {
    val map = _state.value.highlightsByProtocol.toMutableMap()
    val set = (map[protocolId] ?: emptySet()).toMutableSet()
    if (!set.add(blockId)) set.remove(blockId)
    if (set.isEmpty()) map.remove(protocolId) else map[protocolId] = set
    persistHighlights(map)
  }

  fun clearHighlights(protocolId: String) {
    val map = _state.value.highlightsByProtocol.toMutableMap()
    if (map.remove(protocolId) != null) {
      persistHighlights(map)
    }
  }

  private fun persistHighlights(map: Map<String, Set<String>>) {
    val serializable = map.mapValues { it.value.toList() }
    prefs.edit().putString(KEY_HIGHLIGHTS, json.encodeToString(serializable)).apply()
    _state.value = _state.value.copy(highlightsByProtocol = map)
  }

  fun adjustFontScale(delta: Float) {
    val next = (_state.value.fontScale + delta).coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
    prefs.edit().putFloat(KEY_FONT_SCALE, next).apply()
    _state.value = _state.value.copy(fontScale = next)
  }

  fun recordVisit(kind: HistoryItemKind, itemId: String, title: String, subtitle: String) {
    val now = System.currentTimeMillis()
    val filtered =
      _state.value.history.filterNot { it.kind == kind && it.itemId == itemId }
    val updated = (listOf(HistoryEntry(kind, itemId, title, subtitle, now)) + filtered).take(MAX_HISTORY)
    prefs.edit().putString(KEY_HISTORY, json.encodeToString(updated)).apply()
    _state.value = _state.value.copy(history = updated)
  }

  fun clearHistory() {
    prefs.edit().remove(KEY_HISTORY).apply()
    _state.value = _state.value.copy(history = emptyList())
  }

  fun setThemeMode(mode: ThemeMode) {
    prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    _state.value = _state.value.copy(themeMode = mode)
  }

  companion object {
    private const val PREFS_NAME = "vitalis_user_prefs"
    private const val KEY_BOOKMARKS = "bookmarks"
    private const val KEY_HIGHLIGHTS = "highlights_json"
    private const val KEY_FONT_SCALE = "font_scale"
    private const val KEY_HISTORY = "history_json"
    private const val KEY_READ_NEWS = "read_news"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val MAX_HISTORY = 30
    const val MIN_FONT_SCALE = 0.85f
    const val MAX_FONT_SCALE = 1.45f
  }
}
