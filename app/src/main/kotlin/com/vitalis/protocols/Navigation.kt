package com.vitalis.protocols

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.vitalis.protocols.ui.VitalisViewModel
import com.vitalis.protocols.ui.screens.AboutScreen
import com.vitalis.protocols.ui.screens.AntiInfectieuxScreen
import com.vitalis.protocols.ui.screens.BookmarksScreen
import com.vitalis.protocols.ui.screens.CalculatorsScreen
import com.vitalis.protocols.ui.screens.ChapterDetailScreen
import com.vitalis.protocols.ui.screens.DrugDetailScreen
import com.vitalis.protocols.ui.screens.HelpScreen
import com.vitalis.protocols.ui.screens.HistoryScreen
import com.vitalis.protocols.ui.screens.HomeScreen
import com.vitalis.protocols.ui.screens.IndexScreen
import com.vitalis.protocols.ui.screens.ProtocolReaderScreen
import com.vitalis.protocols.ui.screens.TechniquesScreen
import com.vitalis.protocols.ui.theme.CyanBright
import com.vitalis.protocols.ui.theme.NavyBorder
import com.vitalis.protocols.ui.theme.NavyDeep
import com.vitalis.protocols.ui.theme.NavySurface
import kotlinx.coroutines.launch

@Composable
fun VitalisNavigation(viewModel: VitalisViewModel) {
  val backStack = rememberNavBackStack(HomeKey)
  val prefs by viewModel.prefsState.collectAsState()
  val catalog = viewModel.catalog
  val drawerState = rememberDrawerState(DrawerValue.Closed)
  val scope = rememberCoroutineScope()

  val currentKey: NavKey = backStack.lastOrNull() ?: HomeKey

  fun navigateTopLevel(target: NavKey) {
    scope.launch { drawerState.close() }
    if (backStack.lastOrNull() == target) return
    backStack.clear()
    backStack.add(target)
  }

  val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }

  val bottomBar: @Composable () -> Unit = {
    VitalisBottomBar(
      currentKey = currentKey,
      onNavigate = ::navigateTopLevel,
    )
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
      ModalDrawerSheet(
        modifier = Modifier.width(300.dp),
        drawerContainerColor = NavyDeep,
        drawerContentColor = Color.White,
      ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(
          modifier = Modifier.padding(horizontal = 20.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Image(
            painter = painterResource(id = R.drawable.vitalis_logo),
            contentDescription = "Logo Vitalis",
            modifier =
              Modifier.size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(10.dp)),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Vitalis",
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = catalog.edition,
              style = MaterialTheme.typography.bodySmall,
              color = CyanBright,
            )
          }
        }
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = NavyBorder)
        Spacer(modifier = Modifier.height(8.dp))

        DrawerItem("Index", Icons.Rounded.Search, currentKey is IndexKey) { navigateTopLevel(IndexKey()) }
        DrawerItem("Accueil", Icons.Rounded.Home, currentKey == HomeKey) { navigateTopLevel(HomeKey) }
        DrawerItem(
          label = "Mon sommaire",
          icon = Icons.Rounded.Bookmark,
          selected = currentKey == BookmarksKey,
          badge = prefs.bookmarkedProtocolIds.size.takeIf { it > 0 }?.toString(),
        ) { navigateTopLevel(BookmarksKey) }
        DrawerItem("Medi-Calculs", Icons.Rounded.Calculate, currentKey is CalculatorsKey) {
          navigateTopLevel(CalculatorsKey())
        }
        DrawerItem("Historique", Icons.Rounded.History, currentKey == HistoryKey) {
          navigateTopLevel(HistoryKey)
        }
        DrawerItem("Techniques", Icons.Rounded.MedicalServices, currentKey == TechniquesKey) {
          navigateTopLevel(TechniquesKey)
        }
        DrawerItem("Anti-infectieux", Icons.Rounded.Vaccines, currentKey == AntiInfectieuxKey) {
          navigateTopLevel(AntiInfectieuxKey)
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = NavyBorder)
        Spacer(modifier = Modifier.height(8.dp))

        DrawerItem("Aide", Icons.AutoMirrored.Rounded.HelpOutline, currentKey == HelpKey) {
          navigateTopLevel(HelpKey)
        }
        DrawerItem("Crédits & Réglages", Icons.Rounded.Info, currentKey == AboutKey) {
          navigateTopLevel(AboutKey)
        }
      }
    },
  ) {
    NavDisplay(
      backStack = backStack,
      onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
      entryProvider =
        entryProvider {
          entry<HomeKey> {
            val counts = catalog.specialties.associate { s -> s.id to viewModel.protocolsForSpecialty(s.id).size }
            HomeScreen(
              editionTitle = catalog.edition,
              specialties = catalog.specialties,
              protocolCountBySpecialty = counts,
              techniquesCount = catalog.techniques.size,
              recentHistory = prefs.history,
              onOpenDrawer = openDrawer,
              onOpenSearch = { navigateTopLevel(IndexKey()) },
              onSelectSpecialty = { backStack.add(ChapterDetailKey(it)) },
              onOpenTechniques = { navigateTopLevel(TechniquesKey) },
              onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
              onOpenDrug = { backStack.add(DrugDetailKey(it)) },
              bottomBar = bottomBar,
            )
          }

          entry<TechniquesKey> {
            TechniquesScreen(
              techniques = catalog.techniques,
              onOpenDrawer = openDrawer,
              onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
            )
          }

          entry<ChapterDetailKey> { key ->
            val specialty = viewModel.specialtyById(key.specialtyId) ?: catalog.specialties.first()
            ChapterDetailScreen(
              specialty = specialty,
              protocols = viewModel.protocolsForSpecialty(specialty.id),
              bookmarkedIds = prefs.bookmarkedProtocolIds,
              onBack = { backStack.removeLastOrNull() },
              onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
              onToggleBookmark = viewModel::toggleBookmark,
            )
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
                themeMode = prefs.themeMode,
                onVisit = { viewModel.recordProtocolVisit(protocol) },
                onBack = { backStack.removeLastOrNull() },
                onToggleBookmark = { viewModel.toggleBookmark(protocol.id) },
                onToggleHighlight = { blockId -> viewModel.toggleHighlight(protocol.id, blockId) },
                onClearHighlights = { viewModel.clearHighlights(protocol.id) },
                onIncreaseFont = viewModel::increaseFontSize,
                onDecreaseFont = viewModel::decreaseFontSize,
                onOpenDrug = { drugId -> backStack.add(DrugDetailKey(drugId)) },
              )
            }
          }

          entry<IndexKey> { key ->
            IndexScreen(
              initialQuery = key.initialQuery,
              searchDrugs = viewModel::searchDrugs,
              searchProtocols = viewModel::searchProtocols,
              specialtyById = viewModel::specialtyById,
              onOpenDrawer = openDrawer,
              onOpenDrug = { backStack.add(DrugDetailKey(it)) },
              onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
              bottomBar = bottomBar,
            )
          }

          entry<DrugDetailKey> { key ->
            val drug = viewModel.drugById(key.drugId) ?: catalog.drugs.firstOrNull()
            if (drug == null) {
              LaunchedEffect(key.drugId) { backStack.removeLastOrNull() }
            } else {
              DrugDetailScreen(
                drug = drug,
                onVisit = { viewModel.recordDrugVisit(drug) },
                onBack = { backStack.removeLastOrNull() },
                onOpenCrClCalculator = { backStack.add(CalculatorsKey(initialTab = 1)) },
              )
            }
          }

          entry<CalculatorsKey> { key ->
            CalculatorsScreen(
              initialTab = key.initialTab,
              onOpenDrawer = openDrawer,
              onOpenDrugIndex = { navigateTopLevel(IndexKey()) },
              bottomBar = bottomBar,
            )
          }

          entry<BookmarksKey> {
            val bookmarked = catalog.protocols.filter { prefs.bookmarkedProtocolIds.contains(it.id) }
            BookmarksScreen(
              bookmarkedProtocols = bookmarked,
              specialtyById = viewModel::specialtyById,
              onOpenDrawer = openDrawer,
              onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
              onToggleBookmark = viewModel::toggleBookmark,
              bottomBar = bottomBar,
            )
          }

          entry<HistoryKey> {
            HistoryScreen(
              history = prefs.history,
              onOpenDrawer = openDrawer,
              onClearHistory = viewModel::clearHistory,
              onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
              onOpenDrug = { backStack.add(DrugDetailKey(it)) },
            )
          }

          entry<AntiInfectieuxKey> {
            AntiInfectieuxScreen(
              protocols = catalog.antiInfectieux,
              onOpenDrawer = openDrawer,
              onOpenProtocol = { backStack.add(ProtocolDetailKey(it)) },
            )
          }

          entry<HelpKey> {
            HelpScreen(
              topics = catalog.helpTopics,
              onOpenDrawer = openDrawer,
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
              onOpenDrawer = openDrawer,
            )
          }
        },
    )
  }
}

@Composable
private fun DrawerItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  badge: String? = null,
  onClick: () -> Unit,
) {
  NavigationDrawerItem(
    label = { Text(label) },
    selected = selected,
    onClick = onClick,
    icon = { Icon(icon, contentDescription = null) },
    badge = badge?.let { { Text(it, color = CyanBright, fontWeight = FontWeight.Bold) } },
    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
    colors =
      NavigationDrawerItemDefaults.colors(
        selectedContainerColor = NavySurface,
        unselectedContainerColor = Color.Transparent,
        selectedIconColor = CyanBright,
        unselectedIconColor = Color.White.copy(alpha = 0.78f),
        selectedTextColor = Color.White,
        unselectedTextColor = Color.White.copy(alpha = 0.88f),
      ),
  )
}

@Composable
private fun VitalisBottomBar(
  currentKey: NavKey,
  onNavigate: (NavKey) -> Unit,
) {
  NavigationBar {
    NavigationBarItem(
      selected = currentKey == HomeKey,
      onClick = { onNavigate(HomeKey) },
      icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null) },
      label = { Text("Chapitres") },
    )
    NavigationBarItem(
      selected = currentKey is IndexKey,
      onClick = { onNavigate(IndexKey()) },
      icon = { Icon(Icons.Rounded.Search, contentDescription = null) },
      label = { Text("Index") },
    )
    NavigationBarItem(
      selected = currentKey is CalculatorsKey,
      onClick = { onNavigate(CalculatorsKey()) },
      icon = { Icon(Icons.Rounded.Calculate, contentDescription = null) },
      label = { Text("Medi-Calculs") },
    )
    NavigationBarItem(
      selected = currentKey == BookmarksKey,
      onClick = { onNavigate(BookmarksKey) },
      icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
      label = { Text("Favoris") },
    )
  }
}
