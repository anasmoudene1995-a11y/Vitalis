package com.vitalis.protocols

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object HomeKey : NavKey

@Serializable data object DrugsKey : NavKey

@Serializable data object KeywordsKey : NavKey

@Serializable data object AntiInfectieuxKey : NavKey

@Serializable data object AntiInfectieuxPosologiesKey : NavKey

@Serializable data object AntiInfectieuxSpectrumKey : NavKey

@Serializable data class AntiInfectieuxModuleKey(val moduleId: String) : NavKey

@Serializable data object TechniquesKey : NavKey

@Serializable data class ChapterDetailKey(val specialtyId: String) : NavKey

@Serializable data class ProtocolDetailKey(val protocolId: String) : NavKey

@Serializable data class IndexKey(val initialQuery: String = "") : NavKey

@Serializable data class DrugDetailKey(val drugId: String) : NavKey

@Serializable data class CalculatorsKey(val initialTab: Int = 0) : NavKey

@Serializable data object BookmarksKey : NavKey

@Serializable data object HistoryKey : NavKey

@Serializable data object HelpKey : NavKey

@Serializable data object AboutKey : NavKey
