package dev.odinportal.lumen.home.screens

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.odinportal.lumen.core.library.Emulation
import dev.odinportal.lumen.home.input.InputAction
import dev.odinportal.lumen.home.shell.BackStackEntry
import dev.odinportal.lumen.home.shell.Hint
import dev.odinportal.lumen.home.shell.HintSet
import dev.odinportal.lumen.home.shell.ShellController
import dev.odinportal.lumen.home.shell.rememberScreenFocus
import dev.odinportal.lumen.home.ui.SettingsItem
import dev.odinportal.lumen.home.ui.SettingsScreenFrame
import dev.odinportal.lumen.home.ui.isFocusable
import dev.odinportal.lumen.home.ui.rememberSettingsRowSteps

/** Stable identifiers shared by tabs, filters and Art Book. Automatic console platforms follow their console. */
internal fun homeSectionKey(tab: HomeTab): String = when (tab) {
    SourceTab.ALL -> "all"
    is SourceTab -> "source:${tab.name}"
    is PlatformTab -> {
        val system = Emulation.systems.firstOrNull { it.name.equals(tab.label, ignoreCase = true) }
        if (system != null) "system:${system.id}" else tab.name
    }
}

internal fun homeSectionKey(filter: RowFilter): String = when (filter) {
    HomeFilter.ALL -> "all"
    HomeFilter.FAVOURITES -> "favourites"
    HomeFilter.RECENT -> "recent"
    else -> filter.key
}

internal fun visibleHomeTabs(tabs: List<HomeTab>, hidden: Set<String>): List<HomeTab> =
    tabs.filter { homeSectionKey(it) !in hidden }.ifEmpty { listOf(SourceTab.ALL) }

internal fun visibleHomeFilters(filters: List<RowFilter>, hidden: Set<String>): List<RowFilter> =
    // All here means no restriction within the selected source, rather than the global All category.
    filters.filter { it == HomeFilter.ALL || homeSectionKey(it) !in hidden }.ifEmpty { listOf(HomeFilter.ALL) }

@Composable
fun HomeSectionsScreen(controller: ShellController, entry: BackStackEntry) {
    val settings by controller.deps.uiSettings.collectAsStateWithLifecycle()
    val games by controller.deps.library.games.collectAsStateWithLifecycle()
    val platforms by controller.platforms.all.collectAsStateWithLifecycle()
    val collections by controller.collections.all.collectAsStateWithLifecycle()
    val hidden = settings.hiddenHomeSections
    val focus = rememberScreenFocus(entry)
    fun show(key: String, on: Boolean) {
        controller.updateSettings {
            it.copy(hiddenHomeSections = if (on) it.hiddenHomeSections - key else it.hiddenHomeSections + key)
        }
    }
    val items = buildList {
        fun toggle(key: String, label: String) {
            add(SettingsItem.Toggle("section:$key", label, checked = key !in hidden, onToggle = { show(key, it) }))
        }
        add(SettingsItem.Header("Sources"))
        SourceTab.entries.forEach { toggle(homeSectionKey(it), if (it == SourceTab.ALL) "All games" else it.label) }
        add(SettingsItem.Header("Filters"))
        HomeFilter.entries.filter { it != HomeFilter.ALL }.forEach { toggle(homeSectionKey(it), it.label) }
        add(SettingsItem.Header("Consoles"))
        Emulation.systems.forEach { toggle("system:${it.id}", it.name) }
        val otherPlatforms = withAutoPlatforms(platforms, games, settings.autoPlatforms)
            .map(::PlatformTab).filter { !homeSectionKey(it).startsWith("system:") }
        if (otherPlatforms.isNotEmpty()) {
            add(SettingsItem.Header("Platforms"))
            otherPlatforms.forEach { toggle(homeSectionKey(it), it.label) }
        }
        if (collections.isNotEmpty()) {
            add(SettingsItem.Header("Collections"))
            collections.forEach { toggle(CollectionFilter(it).key, it.name) }
        }
        add(SettingsItem.Action(
            key = "sections:reset",
            label = "Show all sections",
            about = "One section stays visible if all others are hidden or unavailable.",
            onActivate = { controller.updateSettings { it.copy(hiddenHomeSections = emptySet()) } },
            chevron = false,
        ))
    }
    val keys = items.filter { it.isFocusable }.map { it.key }
    InitialFocus(focus, keys.size) { keys.take(1) }
    val listState = rememberLazyListState()
    val steps = rememberSettingsRowSteps(items, focus, listState)
    ScreenInput(controller, entry) { action, _ ->
        when (action) {
            InputAction.UP, InputAction.DOWN -> steps.move(action, keys.take(1))
            InputAction.CONFIRM -> focus.activateFocused()
            InputAction.LEFT, InputAction.RIGHT -> true
            else -> false
        }
    }
    ScreenHints(controller, entry, HintSet(
        left = listOf(Hint(InputAction.BACK, "Back")),
        right = listOf(Hint(InputAction.CONFIRM, "Select")),
    ))
    SettingsScreenFrame(title = "Home sections", items = items, focus = focus, listState = listState)
}
