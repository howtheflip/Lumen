package dev.odinportal.lumen.home.screens

import android.app.Application
import android.view.KeyEvent
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import dev.odinportal.lumen.core.library.Emulation
import dev.odinportal.lumen.core.library.GameSource
import dev.odinportal.lumen.core.settings.UiSettings
import dev.odinportal.lumen.home.fakes.FakeShell
import dev.odinportal.lumen.home.fakes.fakeGame
import dev.odinportal.lumen.home.input.InputRouter
import dev.odinportal.lumen.home.shell.Destination
import dev.odinportal.lumen.home.shell.HomeMode
import dev.odinportal.lumen.home.shell.LumenShell
import dev.odinportal.lumen.home.shell.ShellController
import dev.odinportal.lumen.home.ui.GameViewCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(application = Application::class, qualifiers = "w832dp-h468dp-land-xhdpi")
class HomeSectionVisibilityTest(private val mode: HomeMode) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun cases() = HomeMode.entries.map { arrayOf<Any>(it) }
    }
    @get:Rule val compose = createComposeRule()
    private lateinit var scope: CoroutineScope
    private lateinit var shell: FakeShell
    private lateinit var controller: ShellController
    private lateinit var router: InputRouter
    private val games = listOf(
        fakeGame(1).copy(isFavourite = true, lastPlayedAtMillis = 1L),
        fakeGame(2, GameSource.GAMENATIVE),
        fakeGame(3, GameSource.DROIDDECK),
        fakeGame(4, GameSource.EMULATION).copy(launchExtras = mapOf(Emulation.EXTRA_SYSTEM to "n64")),
        fakeGame(5, GameSource.EMULATION).copy(launchExtras = mapOf(Emulation.EXTRA_SYSTEM to "gba")),
        fakeGame(6, GameSource.EMULATION).copy(launchExtras = mapOf(Emulation.EXTRA_SYSTEM to "n64")),
    )
    private val hidden = setOf("all", "favourites", "recent", "source:ANDROID", "platform:auto:pc", "system:n64")

    private fun start(hiddenSections: Set<String> = hidden) {
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        shell = FakeShell(games = games, scope = scope)
        shell.preferences.setHomeMode(mode)
        shell.preferences.setHomeStartTab(SourceTab.GAMENATIVE.name)
        shell.settings.state.value = UiSettings(reducedMotion = true, autoPlatforms = true, hiddenHomeSections = hiddenSections)
        controller = ShellController(shell.deps, startWithOnboarding = false)
        router = InputRouter(scope, swapConfirmBack = { false }).also { it.sink = controller }
        compose.setContent { LumenShell(controller, systemReducedMotion = true) }
        compose.waitForIdle()
    }
    @After fun stop() {
        if (::router.isInitialized) router.reset()
        if (::scope.isInitialized) scope.cancel()
    }

    @Test
    fun hiddenSourcesFiltersAndConsolesFollowEveryLayoutWithoutRemovingGames() {
        start()
        val tabs = visibleHomeTabs(homeTabs(games, emptySet(), emptyList(), true, emptySet()), hidden)
        assertFalse(tabs.any { homeSectionKey(it) in hidden })
        assertTrue(tabs.any { it.name == "platform:auto:android" }) // duplicate source and platform are independent
        val sections = artBookSections(GameViewCache().build(games, emptyMap()), autoPlatforms(games), hiddenSections = hidden)
        assertFalse(sections.any { it.entry.key in setOf("all", "favourites", "recent", "source:ANDROID", "system:n64", "platform:auto:n64", "platform:auto:pc") })
        if (mode == HomeMode.ART_BOOK) {
            compose.onNodeWithTag(artBookPanelTag("all")).assertDoesNotExist()
            compose.onNodeWithTag(artBookPanelTag("source:GAMENATIVE")).assertExists()
        } else {
            compose.onNodeWithTag(HomeKeys.tab(SourceTab.ALL), useUnmergedTree = true).assertDoesNotExist()
            compose.onNodeWithTag(HomeKeys.tab(SourceTab.ANDROID), useUnmergedTree = true).assertDoesNotExist()
            compose.onNodeWithTag(HomeKeys.game(mode, "g2")).assertExists()
        }
        assertEquals(6, shell.library.games.value.size)
    }

    @Test
    fun hidingGlobalAllDoesNotRestrictTheSelectedSourceToFavourites() {
        start(setOf("all"))
        assertTrue(HomeFilter.ALL in visibleHomeFilters(HomeFilter.entries, setOf("all")))
        if (mode != HomeMode.ART_BOOK) {
            compose.onNodeWithTag(HomeKeys.game(mode, "g2")).assertExists()
        }
    }

    @Test
    fun hidingTheSelectedSourceFallsBackAfterReturningFromSettings() {
        start(emptySet())
        compose.runOnUiThread { controller.navigate(Destination.HomeSections) }
        compose.waitForIdle()
        compose.onNodeWithTag("section:source:GAMENATIVE").performClick()
        compose.runOnUiThread {
            router.onKeyDown(KeyEvent.KEYCODE_BUTTON_B)
            router.onKeyUp(KeyEvent.KEYCODE_BUTTON_B)
        }
        compose.waitForIdle()
        if (mode == HomeMode.ART_BOOK) {
            compose.onNodeWithTag(artBookPanelTag("source:GAMENATIVE")).assertDoesNotExist()
        } else {
            compose.onNodeWithTag(HomeKeys.tab(SourceTab.GAMENATIVE), useUnmergedTree = true).assertDoesNotExist()
            compose.onNodeWithTag(HomeKeys.game(mode, "g1")).assertExists()
        }
    }

    @Test
    fun hidingEverythingLeavesAUsableAllGamesFallback() {
        val all = hidden + SourceTab.entries.map(::homeSectionKey) + HomeFilter.entries.map(::homeSectionKey) +
            Emulation.systems.map { "system:${it.id}" } + setOf("platform:auto:android")
        start(all)
        if (mode == HomeMode.ART_BOOK) {
            compose.onNodeWithTag(artBookPanelTag("all")).assertExists()
        } else {
            compose.onNodeWithTag(HomeKeys.tab(SourceTab.ALL), useUnmergedTree = true).assertExists()
        }
        assertEquals(listOf(SourceTab.ALL), visibleHomeTabs(homeTabs(games, emptySet(), emptyList(), true, emptySet()), all))
    }

    @Test
    fun searchAndGameMovingCanStillReachHiddenAllGames() {
        start()
        compose.runOnUiThread { controller.showGameOnHome("g6") }
        compose.waitForIdle()
        assertNull(controller.gameToShow)
        val searchMode = if (mode == HomeMode.ART_BOOK) HomeMode.LIBRARY else mode
        compose.onNodeWithTag(HomeKeys.game(searchMode, "g6")).assertExists()
        compose.runOnUiThread { controller.moveGameOnHome("g6") }
        compose.waitForIdle()
        assertNull(controller.gameToMove)
        compose.onNodeWithTag(HomeKeys.tile("g6")).assertExists()
    }

    @Test
    fun visibilitySettingsAreReachableAndCanRestoreAllGames() {
        start()
        compose.runOnUiThread { controller.navigate(Destination.HomeSections) }
        compose.waitForIdle()
        compose.onNodeWithTag("section:all").performClick()
        compose.waitForIdle()
        assertFalse("all" in shell.settings.state.value.hiddenHomeSections)
        compose.runOnUiThread {
            router.onKeyDown(KeyEvent.KEYCODE_BUTTON_B)
            router.onKeyUp(KeyEvent.KEYCODE_BUTTON_B)
        }
        compose.waitForIdle()
        if (mode == HomeMode.ART_BOOK) compose.onNodeWithTag(artBookPanelTag("all")).assertExists()
        else compose.onNodeWithTag(HomeKeys.tab(SourceTab.ALL), useUnmergedTree = true).assertExists()
    }
}
