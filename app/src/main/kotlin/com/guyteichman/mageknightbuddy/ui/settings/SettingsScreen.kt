package com.guyteichman.mageknightbuddy.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guyteichman.mageknightbuddy.data.AppReset
import com.guyteichman.mageknightbuddy.data.FavoriteSitesRepository
import com.guyteichman.mageknightbuddy.data.ScoringSessionRepository
import com.guyteichman.mageknightbuddy.domain.Scenario
import com.guyteichman.mageknightbuddy.ui.scenarioart.ArtLicense
import com.guyteichman.mageknightbuddy.ui.scenarioart.ScenarioArtCatalogue
import java.time.LocalDate

/** Public GitHub repository, opened by the "View source on GitHub" link in the About section. */
private const val GITHUB_URL = "https://github.com/GuyTeichman/MageKnightBuddy"

/** The author's Buy Me A Coffee page, opened by the "Buy me a coffee" link (issue #104). */
private const val BUY_ME_A_COFFEE_URL = "https://www.buymeacoffee.com/guyteichman"

/** Official WizKids Mage Knight landing page, linked from the game-content credits (issue #193). */
private const val WIZKIDS_MAGE_KNIGHT_URL = "https://wizkids.com/mage-knight/"

/** The base game's BoardGameGeek entry, linked from the game-content credits (issue #193). */
private const val BGG_MAGE_KNIGHT_URL = "https://boardgamegeek.com/boardgame/96848/mage-knight-board-game"

/**
 * App-icon art sources, credited in the Credits section. Both are released under CC0 (public domain),
 * so attribution is not legally required - these links are a courtesy to the original creators.
 */
private const val ICON_DRAGON_URL = "https://freesvg.org/dragon-tribal-style-tattoo-vector-illustration"
private const val ICON_SHIELD_URL = "https://svgsilh.com/image/294573.html"

/**
 * The repo's scenario-art README, holding the full per-image source + licence list (issue #288).
 * Linked rather than making every scenario-background credit line individually tappable; pinned to
 * `main` so it resolves once the PR merges. Forks inherit the same file, so the provenance travels.
 */
private const val SCENARIO_ART_SOURCES_URL =
    "https://github.com/GuyTeichman/MageKnightBuddy/blob/main/app/src/main/assets/scenario-art/README.md"

/**
 * The Settings screen (issue #121). Holds Backup & Restore, an About section with source/support
 * links (issue #104), and a Credits section (issue #193) that credits the Mage Knight game's
 * creators and publisher, states the app's unofficial/non-affiliation status (see ADR-0010),
 * credits the CC0 app-icon art, and lists the public-domain scenario-background paintings (issue
 * #288); the other deferred Settings items (expansion toggles, help-citation visibility) stay out of
 * scope for now (see docs/design/architecture.md). Reached via the shared
 * [SettingsAction] gear on each tab, pushed as a full-screen destination outside the bottom-nav
 * graph; [onBack] pops back to the tab.
 *
 * Backup/restore use the Storage Access Framework (ADR-0009): the launchers below open the system
 * file picker so the user chooses where the JSON snapshot goes (Google Drive, local, etc.) with no
 * Google APIs or sign-in. All logic lives in [SettingsViewModel]; this composable is just wiring.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    repository: ScoringSessionRepository,
    favoritesRepository: FavoriteSitesRepository,
    appReset: AppReset,
    onBack: () -> Unit,
) {
    val viewModel: SettingsViewModel =
        viewModel(factory = SettingsViewModel.factory(repository, favoritesRepository, appReset))
    // collectAsState turns the ViewModel's StateFlow into Compose state: `uiState` reads like a
    // plain value but recomposes this screen whenever a new state is emitted.
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    // Compose's built-in way to open a URL in the user's browser: openUri fires the platform's
    // ACTION_VIEW handling for us and copes with there being no browser, so the About links below
    // don't need to build an Intent by hand.
    val uriHandler = LocalUriHandler.current

    // SAF "create document": launches the system save-file picker with a suggested name; the
    // callback gets the chosen Uri (null if the user backed out) and hands it to the ViewModel.
    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> uri?.let(viewModel::backUpTo) }

    // SAF "open document": launches the system open-file picker. "*/*" so a backup stored by a
    // provider that mis-tags its MIME type is still selectable - the file's content is validated by
    // BackupCodec.decode either way, so a wrong pick just yields a friendly error, never a crash.
    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let(viewModel::prepareRestoreFrom) }

    // Whenever the ViewModel raises a one-shot message, show it once and then clear it so it doesn't
    // re-fire on the next recomposition. keyed on the message so each distinct message shows once.
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message.text)
            viewModel.messageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxWidth()
                // The Credits section makes this screen taller than the viewport, so the content
                // column scrolls. verticalScroll sits inside the Scaffold's inset padding but
                // outside the 16.dp content padding, so that padding scrolls with the content.
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Backup & Restore", style = MaterialTheme.typography.titleMedium)
            Text(
                "Save your scored games to a file (in Google Drive or anywhere else), and restore " +
                    "them later on this or another device. Only finished games are included, not " +
                    "in-progress sessions.",
                style = MaterialTheme.typography.bodyMedium,
            )

            SettingsLinkButton(
                icon = Icons.Filled.Save,
                label = "Back up to a file",
                onClick = { backupLauncher.launch("mageknightbuddy-backup-${LocalDate.now()}.json") },
            )

            SettingsLinkButton(
                icon = Icons.Filled.Restore,
                label = "Restore from a file",
                onClick = { restoreLauncher.launch(arrayOf("*/*")) },
            )

            // Reset lives here, grouped with the other data-management action (Backup & Restore) rather
            // than off in About/Credits (issue #304). It's the screen's one destructive, irreversible
            // action, so the button is error-coloured and the tap only opens a confirm dialog.
            Text("Reset", style = MaterialTheme.typography.titleMedium)
            Text(
                "Delete everything and return the app to a fresh install: all scored and in-progress " +
                    "games, your favorite sites, and the tutorials you've dismissed.",
                style = MaterialTheme.typography.bodyMedium,
            )

            SettingsLinkButton(
                icon = Icons.Filled.DeleteForever,
                label = "Reset app to default",
                onClick = { viewModel.requestReset() },
                // error content colour marks this apart from the neutral backup/link buttons above.
                contentColor = MaterialTheme.colorScheme.error,
            )

            Text("About", style = MaterialTheme.typography.titleMedium)
            Text(
                "Mage Knight Buddy is a free, open-source companion app.",
                style = MaterialTheme.typography.bodyMedium,
            )

            SettingsLinkButton(
                icon = Icons.Filled.Code,
                label = "View source on GitHub",
                onClick = { uriHandler.openUri(GITHUB_URL) },
            )

            SettingsLinkButton(
                icon = Icons.Filled.Coffee,
                label = "Buy me a coffee",
                onClick = { uriHandler.openUri(BUY_ME_A_COFFEE_URL) },
            )

            Text("Credits", style = MaterialTheme.typography.titleMedium)
            Text(
                "Mage Knight Buddy is a companion for the Mage Knight board game and reproduces its " +
                    "art and rules text. Credit and thanks to the people whose work it builds on:",
                style = MaterialTheme.typography.bodyMedium,
            )

            // Game creators and publisher come first, per issue #193. Each line is a bold role
            // label plus detail text via [CreditLine]. Names verified against the official WizKids
            // Ultimate Edition rulebook; the Apocalypse Dragon artist is per the physical AD
            // rulebook, p.47.
            CreditLine(
                role = "Game design:",
                detail = "Vlaada Chvátil, for the base game and its Lost Legion and Shades of " +
                    "Tezla expansions. The Apocalypse Dragon expansion is by Phil Pettifer, from " +
                    "Vlaada Chvátil's original design.",
            )
            CreditLine(
                role = "Illustration:",
                detail = "J. Lonnee, Milan Vavroň, and Octographics.net. Apocalypse Dragon art " +
                    "by Gong Studios.",
            )
            CreditLine(
                role = "Publisher:",
                detail = "WizKids/NECA, LLC.",
            )

            SettingsLinkButton(
                icon = Icons.Filled.Public,
                label = "Mage Knight — official site (WizKids)",
                onClick = { uriHandler.openUri(WIZKIDS_MAGE_KNIGHT_URL) },
            )

            SettingsLinkButton(
                icon = Icons.Filled.Casino,
                label = "Mage Knight on BoardGameGeek",
                onClick = { uriHandler.openUri(BGG_MAGE_KNIGHT_URL) },
            )

            // Non-affiliation disclaimer: the licensing outcome of issue #193 / ADR-0010. Rendered
            // as fine print (bodySmall + muted onSurfaceVariant colour) so it reads as a legal
            // notice rather than competing with the credits above it.
            Text(
                "This is an unofficial, fan-made companion app. It is not affiliated with, " +
                    "endorsed, or sponsored by WizKids or NECA. Mage Knight, its expansions, and " +
                    "all related names, art, and rules text are © their respective owners.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // App-logo art credits last (least important): the source images are CC0, so this is a
            // courtesy credit only (see the ICON_*_URL doc comments for provenance).
            Text(
                "Thanks to the creators of the dragon and shield silhouettes used in the app logo:",
                style = MaterialTheme.typography.bodyMedium,
            )

            SettingsLinkButton(
                icon = Icons.Filled.Brush,
                label = "Dragon art — OpenClipart (FreeSVG)",
                onClick = { uriHandler.openUri(ICON_DRAGON_URL) },
            )

            SettingsLinkButton(
                icon = Icons.Filled.Brush,
                label = "Shield silhouette — svgsilh",
                onClick = { uriHandler.openUri(ICON_SHIELD_URL) },
            )

            // Scenario background art credits (issue #288). Each scenario is illustrated with a
            // period painting behind its picker/scoreboard card; all but the two OFFICIAL ones are public-domain
            // or CC0 (a courtesy credit - no attribution legally required), so they're thanked here.
            Text("Scenario backgrounds", style = MaterialTheme.typography.titleMedium)
            Text(
                "Most scenarios use a public-domain or CC0 painting. Thanks to the artists:",
                style = MaterialTheme.typography.bodyMedium,
            )

            // Build the list from the catalogue itself so it can never drift from the bundled art:
            // walk scenarios in game order, keep the illustrated non-OFFICIAL ones, one line each.
            // The two OFFICIAL (© WizKids) scenarios are covered by the game-content credits and the
            // disclaimer above, so they're filtered out here and noted separately below.
            Scenario.entries.forEach { scenario ->
                val art = ScenarioArtCatalogue.artFor(scenario)
                if (art != null && art.license != ArtLicense.OFFICIAL) {
                    CreditLine(role = "${scenario.displayName}:", detail = "${art.workTitle}, ${art.author}")
                }
            }

            // The two scenarios that reuse official Mage Knight art, called out so the section is
            // honest about them; their artists are already named in the Illustration credit above.
            Text(
                "Against the Dragon and Volkare's Return use official Mage Knight art (© WizKids), " +
                    "credited above.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            SettingsLinkButton(
                icon = Icons.Filled.Image,
                label = "Scenario art sources & licences",
                onClick = { uriHandler.openUri(SCENARIO_ART_SOURCES_URL) },
            )
        }
    }

    // Confirm before a restore overwrites anything - shown only once the picked file has decoded
    // cleanly (see SettingsViewModel.prepareRestoreFrom), with the exact counts being swapped.
    uiState.restorePrompt?.let { prompt ->
        AlertDialog(
            onDismissRequest = { viewModel.cancelRestore() },
            title = { Text("Restore from backup?") },
            text = {
                Text(
                    "This will replace all ${prompt.localCount} saved " +
                        "${if (prompt.localCount == 1) "game" else "games"} on this device with the " +
                        "${prompt.backupCount} from the backup. This can't be undone.",
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmRestore() }) { Text("Replace") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelRestore() }) { Text("Cancel") }
            },
        )
    }

    // Confirm before "reset app to default" wipes everything (issue #304) - the same explicit-confirm
    // guard as restore, since this is irreversible and clears far more than a single delete.
    if (uiState.resetPrompt) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelReset() },
            title = { Text("Reset app to default?") },
            text = {
                Text(
                    "This permanently deletes all your scored games, in-progress games, and favorite " +
                        "sites, and makes the tutorials show again - returning the app to a fresh " +
                        "install. This can't be undone.",
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmReset() }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelReset() }) { Text("Cancel") }
            },
        )
    }
}

/**
 * The full-width outlined icon+label button used for every link-style action on this screen
 * (backup/restore, About links, Credits links). Centralizes that repeated layout so each call site
 * only supplies what actually differs between buttons: the icon, the label, the click handler, and
 * (for the destructive Reset button only) an override [contentColor].
 *
 * [contentColor] defaults to `null`, meaning "don't touch it" - in that case no `colors` argument is
 * passed to [OutlinedButton] at all, so it falls back to its own built-in default (the theme's
 * `primary` colour), exactly matching the 9 plain link buttons' look before this composable existed.
 * Only the destructive Reset button passes a non-null override, to get its error-red tint.
 */
@Composable
private fun SettingsLinkButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    contentColor: Color? = null,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        // contentColor?.let { ... } ?: ButtonDefaults.outlinedButtonColors() : only build a custom
        // ButtonColors when an override was actually requested, otherwise use OutlinedButton's own
        // built-in default so unaffected buttons render identically to before.
        colors = contentColor?.let { ButtonDefaults.outlinedButtonColors(contentColor = it) }
            ?: ButtonDefaults.outlinedButtonColors(),
    ) {
        Icon(icon, contentDescription = null)
        // A real Spacer for the icon/label gap, replacing the old "  " (two-space) prefix that used
        // to fake spacing inside the label string itself.
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}

/**
 * One credit line in the Credits section: a bold [role] label (e.g. "Game design:") followed by
 * regular-weight [detail] text. Keeps those lines scannable without a separate label/value layout.
 */
@Composable
private fun CreditLine(role: String, detail: String) {
    // buildAnnotatedString lets a single Text mix font weights: withStyle applies bold only to the
    // role label, then the appended detail stays at the default weight.
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(role) }
            append(" ")
            append(detail)
        },
        style = MaterialTheme.typography.bodyMedium,
    )
}
