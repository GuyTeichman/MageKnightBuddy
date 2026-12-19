package com.guyteichman.mageknightbuddy

import android.app.Application
import com.guyteichman.mageknightbuddy.data.AppReset
import com.guyteichman.mageknightbuddy.data.DummyPlayerSessionRepository
import com.guyteichman.mageknightbuddy.data.EnemyPickerSessionRepository
import com.guyteichman.mageknightbuddy.data.FavoriteSitesRepository
import com.guyteichman.mageknightbuddy.data.ProxyPlayerSessionRepository
import com.guyteichman.mageknightbuddy.data.ScoreCalculatorDraftRepository
import com.guyteichman.mageknightbuddy.data.ScoringSessionRepository
import com.guyteichman.mageknightbuddy.data.TutorialProgressRepository
import com.guyteichman.mageknightbuddy.data.VolkareSessionRepository
import com.guyteichman.mageknightbuddy.data.createDatabase
import com.guyteichman.mageknightbuddy.ui.help.FieldHelp
import com.guyteichman.mageknightbuddy.ui.help.loadFieldHelp
import com.guyteichman.mageknightbuddy.ui.tutorial.Tutorial
import com.guyteichman.mageknightbuddy.ui.tutorial.loadTutorials

/**
 * App-wide singleton (one instance for the whole process). Holds the objects that
 * need to live longer than any single screen - the database and the repository built
 * on top of it - so every Activity/Composable can reach the same instances instead of
 * each recreating its own.
 */
class MageKnightBuddyApplication : Application() {
    // `by lazy` defers creation until the property is first read, and caches the result -
    // so the database is only opened once, the first time something actually needs it.
    private val database by lazy { createDatabase(this) }

    /** Saved finished games: written by the Score Calculator, listed by the Scoreboard. */
    val scoringSessionRepository by lazy { ScoringSessionRepository(database.scoringSessionDao()) }

    /**
     * Autosaved, in-progress Score Calculator wizard form, so a half-entered score survives a
     * restart.
     */
    val scoreCalculatorDraftRepository by lazy { ScoreCalculatorDraftRepository(database.scoreCalculatorDraftDao()) }

    /** Autosaved Dummy Player session for the Dummy Player tab's standard mode. */
    val dummyPlayerSessionRepository by lazy { DummyPlayerSessionRepository(database.dummyPlayerSessionDao()) }

    /** Autosaved Volkare session for the Dummy Player tab's Volkare mode. */
    val volkareSessionRepository by lazy { VolkareSessionRepository(database.volkareSessionDao()) }

    /** Autosaved Proxy Player session for the Dummy Player tab's Proxy Player mode. */
    val proxyPlayerSessionRepository by lazy { ProxyPlayerSessionRepository(database.proxyPlayerSessionDao()) }

    /** Autosaved Enemy Picker session (token piles and draw log). */
    val enemyPickerSessionRepository by lazy { EnemyPickerSessionRepository(database.enemyPickerSessionDao()) }

    /** The set of sites the player has starred on the Sites tab. */
    val favoriteSitesRepository by lazy { FavoriteSitesRepository(database.favoriteSiteDao()) }

    /** Rule help for each "?" button, parsed once from the bundled `field_help.json`. */
    val fieldHelp: Map<String, FieldHelp> by lazy { loadFieldHelp(this) }

    /**
     * Per-screen tutorial pop-up content (issue #161), parsed once from the bundled
     * `tutorials.json`.
     */
    val tutorials: Map<String, Tutorial> by lazy { loadTutorials(this) }

    /**
     * Remembers which tutorials have been seen. Built once here because a Preferences DataStore
     * needs a single instance per file per process.
     */
    val tutorialProgressRepository by lazy { TutorialProgressRepository(this) }

    /**
     * The app-wide "reset to default" action (issue #304). Built here because it's the one place
     * that legitimately spans every store at once - the whole Room database plus the tutorial-seen
     * store.
     */
    val appReset by lazy { AppReset(database, tutorialProgressRepository) }
}
