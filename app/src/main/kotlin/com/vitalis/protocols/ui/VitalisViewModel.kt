package com.vitalis.protocols.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vitalis.protocols.data.AllergieBetalactaminesData
import com.vitalis.protocols.data.AntiInfectieuxAssets
import com.vitalis.protocols.data.AntiInfectieuxEntry
import com.vitalis.protocols.data.AntiInfectieuxModuleSpec
import com.vitalis.protocols.data.AntibioprophylaxieSfarData
import com.vitalis.protocols.data.AntibioticsSpectrumData
import com.vitalis.protocols.data.AtbProbabilisteReaData
import com.vitalis.protocols.data.DrugMonograph
import com.vitalis.protocols.data.HistoryItemKind
import com.vitalis.protocols.data.KeywordIndexEntry
import com.vitalis.protocols.data.Protocol
import com.vitalis.protocols.data.StpPerfusionsAtbData
import com.vitalis.protocols.data.ProtocolDiagram
import com.vitalis.protocols.data.Specialty
import com.vitalis.protocols.data.ThemeMode
import com.vitalis.protocols.data.UserPrefsState
import com.vitalis.protocols.data.VitalisCatalog
import com.vitalis.protocols.data.VitalisPreferences
import com.vitalis.protocols.data.VitalisRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface VitalisLoadState {
  data object Loading : VitalisLoadState

  data class Ready(val catalog: VitalisCatalog) : VitalisLoadState

  data class Error(val message: String) : VitalisLoadState
}

class VitalisViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = VitalisRepository(application.applicationContext)
  private val preferences = VitalisPreferences(application.applicationContext)

  private val _loadState = MutableStateFlow<VitalisLoadState>(VitalisLoadState.Loading)
  val loadState: StateFlow<VitalisLoadState> = _loadState.asStateFlow()

  val catalog: VitalisCatalog
    get() = repository.catalog

  val prefsState: StateFlow<UserPrefsState> = preferences.state

  init {
    loadCatalog()
  }

  fun loadCatalog() {
    _loadState.value = VitalisLoadState.Loading
    viewModelScope.launch(Dispatchers.IO) {
      runCatching { repository.catalog }
        .onSuccess { cat -> _loadState.value = VitalisLoadState.Ready(cat) }
        .onFailure { err ->
          _loadState.value =
            VitalisLoadState.Error(err.localizedMessage ?: err::class.java.simpleName)
        }
    }
  }

  fun specialtyById(id: String): Specialty? = repository.specialtyById(id)

  fun protocolsForSpecialty(specialtyId: String): List<Protocol> =
    repository.protocolsForSpecialty(specialtyId)

  fun protocolById(id: String): Protocol? = repository.protocolById(id)

  fun drugById(id: String): DrugMonograph? = repository.drugById(id)

  fun articleHtml(articleId: Int): String? = repository.articleHtml(articleId)

  fun articleHtmlResolved(articleId: Int): String? = repository.articleHtmlResolved(articleId)

  suspend fun loadArticleDetails(articleId: Int): Pair<String?, List<ProtocolDiagram>> =
    withContext(Dispatchers.IO) {
      val html = repository.articleHtmlResolved(articleId)
      val diagrams = repository.diagramsForHtml(html)
      html to diagrams
    }

  suspend fun loadFigureSvg(nom: String): String? =
    withContext(Dispatchers.IO) { repository.figureByNom(nom)?.contenu }

  suspend fun loadTableHtml(nom: String): String? =
    withContext(Dispatchers.IO) { repository.tableByNom(nom)?.contenu }

  suspend fun loadSpectrumData(): AntibioticsSpectrumData? =
    withContext(Dispatchers.IO) { AntiInfectieuxAssets.loadSpectrum(getApplication()) }

  suspend fun loadSfarData(): AntibioprophylaxieSfarData? =
    withContext(Dispatchers.IO) { AntiInfectieuxAssets.loadSfar(getApplication()) }

  suspend fun loadReaData(): AtbProbabilisteReaData? =
    withContext(Dispatchers.IO) { AntiInfectieuxAssets.loadRea(getApplication()) }

  suspend fun loadAllergieData(): AllergieBetalactaminesData? =
    withContext(Dispatchers.IO) { AntiInfectieuxAssets.loadAllergie(getApplication()) }

  suspend fun loadStpData(): StpPerfusionsAtbData? =
    withContext(Dispatchers.IO) { AntiInfectieuxAssets.loadStp(getApplication()) }

  fun figureSvgByName(nom: String): String? = repository.figureByNom(nom)?.contenu

  fun tableHtmlByName(nom: String): String? = repository.tableByNom(nom)?.contenu

  fun searchProtocols(query: String): List<Protocol> = repository.searchProtocols(query)

  fun searchDrugs(query: String): List<DrugMonograph> = repository.searchDrugs(query)

  fun searchKeywords(query: String): List<KeywordIndexEntry> = repository.searchKeywords(query)

  fun antiInfectieuxEntries(): List<AntiInfectieuxEntry> = repository.antiInfectieuxEntries()

  fun toggleBookmark(protocolId: String) = preferences.toggleBookmark(protocolId)

  fun toggleHighlight(protocolId: String, blockId: String) =
    preferences.toggleHighlight(protocolId, blockId)

  fun clearHighlights(protocolId: String) = preferences.clearHighlights(protocolId)

  fun increaseFontSize() = preferences.adjustFontScale(0.10f)

  fun decreaseFontSize() = preferences.adjustFontScale(-0.10f)

  fun recordProtocolVisit(protocol: Protocol) {
    val specialtyName = specialtyById(protocol.specialtyId)?.shortName ?: ""
    preferences.recordVisit(
      kind = HistoryItemKind.PROTOCOL,
      itemId = protocol.id,
      title = protocol.title,
      subtitle = specialtyName,
    )
  }

  fun recordDrugVisit(drug: DrugMonograph) {
    preferences.recordVisit(
      kind = HistoryItemKind.DRUG,
      itemId = drug.id,
      title = drug.dci,
      subtitle = drug.therapeuticClass,
    )
  }

  fun markNewsRead(newsId: String) = preferences.markNewsRead(newsId)

  fun clearHistory() = preferences.clearHistory()

  fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)

  fun toggleLightDark(isCurrentlyDark: Boolean) {
    preferences.setThemeMode(if (isCurrentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
  }
}
