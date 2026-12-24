package com.vitalis.protocols

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.vitalis.protocols.data.AntiInfectieuxAssets
import com.vitalis.protocols.ui.VitalisLoadState
import com.vitalis.protocols.ui.VitalisViewModel
import com.vitalis.protocols.ui.screens.AboutScreen
import com.vitalis.protocols.ui.screens.AntiInfectieuxHubScreen
import com.vitalis.protocols.ui.screens.AntiInfectieuxScreen
import com.vitalis.protocols.ui.screens.AntibioticsSpectrumScreen
import com.vitalis.protocols.ui.screens.ModularAntiInfectieuxScreen
import com.vitalis.protocols.ui.screens.BookmarksScreen
import com.vitalis.protocols.ui.screens.CalculatorsScreen
import com.vitalis.protocols.ui.screens.ChapterDetailScreen
import com.vitalis.protocols.ui.screens.DrugDetailScreen
import com.vitalis.protocols.ui.screens.DrugsScreen
import com.vitalis.protocols.ui.screens.HelpScreen
import com.vitalis.protocols.ui.screens.HistoryScreen
import com.vitalis.protocols.ui.screens.HomeScreen
import com.vitalis.protocols.ui.screens.IndexScreen
import com.vitalis.protocols.ui.screens.KeywordsScreen
import com.vitalis.protocols.ui.screens.ProtocolReaderScreen
import com.vitalis.protocols.ui.screens.TechniquesScreen
import com.vitalis.protocols.ui.theme.AzureBlue
import com.vitalis.protocols.ui.theme.isVitalisDark

@Composable
fun VitalisNavigation(viewModel: VitalisViewModel) {
  val loadState by viewModel.loadState.collectAsState()
  val prefs by viewModel.prefsState.collectAsState()
  val isDark = isVitalisDark(prefs.themeMode)
  val onToggleTheme = { viewModel.toggleLightDark(isDark) }

  when (val state = loadState) {
    VitalisLoadState.Loading -> {
      Surface(modifier = Modifier.fillMaxSize(), color = AzureBlue) {
        Column(
          modifier = Modifier.fillMaxSize().padding(32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            painter = painterResource(R.drawable.logo_vitalis_ecg),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(64.dp),
          )
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = "Vitalis",
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
          )
          Text(
            text = "By Dr MOUDENE Anas",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.85f),
          )
          Spacer(modifier = Modifier.height(24.dp))
          CircularProgressIndicator(
            color = Color.White,
            strokeWidth = 3.dp,
            modifier = Modifier.size(32.dp),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Préparation de la base clinique…",
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
          )
        }
      }
      return
    }
    is VitalisLoadState.Error -> {
      Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Impossible d’ouvrir la base Vitalis",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = state.message,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
            Button(onClick = viewModel::loadCatalog) { Text("Réessayer") }
          }
        }
      }
      return
    }
    is VitalisLoadState.Ready -> Unit
  }

  val catalog = (loadState as VitalisLoadState.Ready).catalog
  val backStack = rememberNavBackStack(HomeKey)

  val currentKey: NavKey = backStack.lastOrNull() ?: HomeKey

  fun navigateTab(target: NavKey) {
    if (currentKey == target) return
    backStack.clear()
    backStack.add(target)
  }

  val navItemColors =
    NavigationBarItemDefaults.colors(
      selectedIconColor = MaterialTheme.colorScheme.primary,
      selectedTextColor = MaterialTheme.colorScheme.primary,
      indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
      unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
      unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

  val bottomBar: @Composable () -> Unit = {
    Column {
      HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
      ) {
        NavigationBarItem(
          selected = currentKey == HomeKey,
          onClick = { navigateTab(HomeKey) },
          icon = { Icon(Icons.Rounded.Home, contentDescription = "Accueil") },
          label = { Text("Accueil", fontSize = 11.sp, maxLines = 1, softWrap = false) },
          colors = navItemColors,
        )
        NavigationBarItem(
          selected = currentKey == DrugsKey,
          onClick = { navigateTab(DrugsKey) },
          icon = { Icon(Icons.Rounded.Medication, contentDescription = "Médicaments") },
          label = { Text("Médicaments", fontSize = 11.sp, maxLines = 1, softWrap = false) },
          colors = navItemColors,
        )
        NavigationBarItem(
          selected = currentKey == KeywordsKey,
          onClick = { navigateTab(KeywordsKey) },
          icon = { Icon(Icons.AutoMirrored.Rounded.FormatListBulleted, contentDescription = "Mots-clés") },
          label = { Text("Mots-clés", fontSize = 11.sp, maxLines = 1, softWrap = false) },
          colors = navItemColors,
        )
        NavigationBarItem(
          selected =
            currentKey == AntiInfectieuxKey ||
              currentKey == AntiInfectieuxPosologiesKey ||
              currentKey == AntiInfectieuxSpectrumKey ||
              currentKey is AntiInfectieuxModuleKey,
          onClick = { navigateTab(AntiInfectieuxKey) },
          icon = { Icon(Icons.Rounded.Biotech, contentDescription = "Anti-infectieux") },
          label = { Text("Anti-inf.", fontSize = 11.sp, maxLines = 1, softWrap = false) },
          colors = navItemColors,
        )
      }
    }
  }

  NavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<HomeKey> {
          val counts =
            catalog.specialties.associate { s -> s.id to viewModel.protocolsForSpecialty(s.id).size }
          HomeScreen(
            specialties = catalog.specialties,
            protocolCountBySpecialty = counts,
            totalProtocolsCount = catalog.protocols.size,
            antiInfectieuxCount = viewModel.antiInfectieuxEntries().size,
            bookmarkedCount = prefs.bookmarkedProtocolIds.size,
            recentHistory = prefs.history,
            searchProtocols = viewModel::searchProtocols,
            searchDrugs = viewModel::searchDrugs,
            protocolById = viewModel::protocolById,
            specialtyById = viewModel::specialtyById,
            isDark = isDark,
            onToggleTheme = onToggleTheme,
            onOpenAllArticles = { backStack.add(IndexKey()) },
            onSelectSpecialty = { backStack.add(ChapterDetailKey(it)) },
            onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
            onOpenDrug = { backStack.add(DrugDetailKey(it)) },
            onOpenBookmarks = { backStack.add(BookmarksKey) },
            onOpenHistory = { backStack.add(HistoryKey) },
            onOpenAntiInfectieux = { backStack.add(AntiInfectieuxKey) },
            bottomBar = bottomBar,
          )
        }

        entry<DrugsKey> {
          DrugsScreen(
            searchDrugs = viewModel::searchDrugs,
            isDark = isDark,
            onToggleTheme = onToggleTheme,
            onOpenDrug = { backStack.add(DrugDetailKey(it)) },
            bottomBar = bottomBar,
          )
        }

        entry<KeywordsKey> {
          KeywordsScreen(
            searchKeywords = viewModel::searchKeywords,
            protocolById = viewModel::protocolById,
            specialtyById = viewModel::specialtyById,
            isDark = isDark,
            onToggleTheme = onToggleTheme,
            onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
            bottomBar = bottomBar,
          )
        }

        entry<AntiInfectieuxKey> {
          AntiInfectieuxHubScreen(
            moleculesCount = viewModel.antiInfectieuxEntries().size,
            showBack = backStack.size > 1,
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            isDark = isDark,
            onToggleTheme = onToggleTheme,
            onOpenPosologies = { backStack.add(AntiInfectieuxPosologiesKey) },
            onOpenSpectres = { backStack.add(AntiInfectieuxSpectrumKey) },
            onOpenModule = { moduleId -> backStack.add(AntiInfectieuxModuleKey(moduleId)) },
            bottomBar = bottomBar,
          )
        }

        entry<AntiInfectieuxPosologiesKey> {
          AntiInfectieuxScreen(
            entries = viewModel.antiInfectieuxEntries(),
            isDark = isDark,
            onToggleTheme = onToggleTheme,
            onBack = { backStack.removeLastOrNull() },
            onOpenDrug = { drugId -> backStack.add(DrugDetailKey(drugId)) },
          )
        }

        entry<AntiInfectieuxSpectrumKey> {
          AntibioticsSpectrumScreen(
            viewModel = viewModel,
            isDark = isDark,
            onToggleTheme = onToggleTheme,
            onBack = { backStack.removeLastOrNull() },
          )
        }

        entry<AntiInfectieuxModuleKey> { key ->
          val spec = AntiInfectieuxAssets.findModuleSpec(key.moduleId)
          if (spec == null) {
            LaunchedEffect(key.moduleId) { backStack.removeLastOrNull() }
          } else {
            ModularAntiInfectieuxScreen(
              spec = spec,
              viewModel = viewModel,
              isDark = isDark,
              onToggleTheme = onToggleTheme,
              onBack = { backStack.removeLastOrNull() },
            )
          }
        }

        entry<ChapterDetailKey> { key ->
          val specialty = viewModel.specialtyById(key.specialtyId) ?: catalog.specialties.firstOrNull()
          if (specialty == null) {
            LaunchedEffect(key.specialtyId) { backStack.removeLastOrNull() }
          } else {
            ChapterDetailScreen(
              specialty = specialty,
              protocols = viewModel.protocolsForSpecialty(specialty.id),
              bookmarkedIds = prefs.bookmarkedProtocolIds,
              isDark = isDark,
              onToggleTheme = onToggleTheme,
              onBack = { backStack.removeLastOrNull() },
              onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
              onToggleBookmark = viewModel::toggleBookmark,
            )
          }
        }

        entry<ProtocolDetailKey> { key ->
          val protocol = viewModel.protocolById(key.protocolId) ?: catalog.protocols.firstOrNull()
          if (protocol == null) {
            LaunchedEffect(key.protocolId) { backStack.removeLastOrNull() }
          } else {
            val specialty = viewModel.specialtyById(protocol.specialtyId)
            val linkedDrugs = protocol.linkedDrugIds.mapNotNull { viewModel.drugById(it) }
            ProtocolReaderScreen(
              protocol = protocol,
              specialty = specialty,
              linkedDrugs = linkedDrugs,
              disclaimer = catalog.disclaimer,
              isBookmarked = prefs.bookmarkedProtocolIds.contains(protocol.id),
              highlightedBlockIds = prefs.highlightsByProtocol[protocol.id].orEmpty(),
              fontScale = prefs.fontScale,
              isDark = isDark,
              onToggleTheme = onToggleTheme,
              onVisit = { viewModel.recordProtocolVisit(protocol) },
              onBack = { backStack.removeLastOrNull() },
              onToggleBookmark = { viewModel.toggleBookmark(protocol.id) },
              onToggleHighlight = { blockId -> viewModel.toggleHighlight(protocol.id, blockId) },
              onClearHighlights = { viewModel.clearHighlights(protocol.id) },
              onIncreaseFont = viewModel::increaseFontSize,
              onDecreaseFont = viewModel::decreaseFontSize,
              onOpenDrug = { drugId -> backStack.add(DrugDetailKey(drugId)) },
              viewModel = viewModel,
            )
          }
        }

        entry<IndexKey> { key ->
          IndexScreen(
            initialQuery = key.initialQuery,
            searchDrugs = viewModel::searchDrugs,
            searchProtocols = viewModel::searchProtocols,
            specialtyById = viewModel::specialtyById,
            isDark = isDark,
            onToggleTheme = onToggleTheme,
            onBack = { backStack.removeLastOrNull() },
            onOpenDrug = { backStack.add(DrugDetailKey(it)) },
            onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
          )
        }

        entry<DrugDetailKey> { key ->
          val drug = viewModel.drugById(key.drugId) ?: catalog.drugs.firstOrNull()
          if (drug == null) {
            LaunchedEffect(key.drugId) { backStack.removeLastOrNull() }
          } else {
            DrugDetailScreen(
              drug = drug,
              protocolById = viewModel::protocolById,
              isDark = isDark,
              onToggleTheme = onToggleTheme,
              onVisit = { viewModel.recordDrugVisit(drug) },
              onBack = { backStack.removeLastOrNull() },
              onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
              onOpenCrClCalculator = { backStack.add(CalculatorsKey(initialTab = 1)) },
            )
          }
        }

        entry<CalculatorsKey> { key ->
          CalculatorsScreen(
            initialTab = key.initialTab,
            onOpenDrawer = { backStack.removeLastOrNull() },
            onOpenDrugIndex = { navigateTab(DrugsKey) },
            bottomBar = bottomBar,
          )
        }

        entry<BookmarksKey> {
          val bookmarked =
            prefs.bookmarkedProtocolIds.mapNotNull { viewModel.protocolById(it) }
          BookmarksScreen(
            bookmarkedProtocols = bookmarked,
            specialtyById = viewModel::specialtyById,
            isDark = isDark,
            onToggleTheme = onToggleTheme,
            onBack = { backStack.removeLastOrNull() },
            onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
            onToggleBookmark = viewModel::toggleBookmark,
          )
        }

        entry<HistoryKey> {
          HistoryScreen(
            history = prefs.history,
            isDark = isDark,
            onToggleTheme = onToggleTheme,
            onBack = { backStack.removeLastOrNull() },
            onClearHistory = viewModel::clearHistory,
            onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
            onOpenDrug = { backStack.add(DrugDetailKey(it)) },
          )
        }

        entry<TechniquesKey> {
          TechniquesScreen(
            techniques = catalog.techniques,
            onOpenDrawer = { backStack.removeLastOrNull() },
            onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
          )
        }

        entry<HelpKey> {
          HelpScreen(
            topics = catalog.helpTopics,
            onOpenDrawer = { backStack.removeLastOrNull() },
          )
        }

        entry<AboutKey> {
          AboutScreen(
            edition = catalog.edition,
            disclaimer = catalog.disclaimer,
            protocolCount = catalog.protocols.size,
            drugCount = catalog.drugs.size,
            themeMode = prefs.themeMode,
            onSelectTheme = viewModel::setThemeMode,
            onOpenDrawer = { backStack.removeLastOrNull() },
          )
        }
      },
  )
}
