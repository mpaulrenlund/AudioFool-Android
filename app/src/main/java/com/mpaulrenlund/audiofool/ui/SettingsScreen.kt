package com.mpaulrenlund.audiofool.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.autofill.ContentType
import java.time.ZoneId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.mpaulrenlund.audiofool.core.history.HistoryWords
import com.mpaulrenlund.audiofool.history.Listens
import com.mpaulrenlund.audiofool.settings.MusicFolder
import com.mpaulrenlund.audiofool.theme.LocalAppTheme
import com.mpaulrenlund.audiofool.theme.tokenSurface
import com.mpaulrenlund.audiofool.youtube.YouTubeSetup

/** What Settings can ask for. */
class SettingsActions(
    val toggleTheme: () -> Unit = {},
    val rescan: () -> Unit = {},
    val addFolder: () -> Unit = {},
    val setIncluded: (String, Boolean) -> Unit = { _, _ -> },
    val toggleBitPerfect: () -> Unit = {},
)

/** A music folder as Settings lists it: "SD card · Music", its path, and whether it can be reached. */
class FolderLine(val folder: MusicFolder, val name: String, val unavailable: Boolean)

/**
 * Settings (spec 4.5): Appearance, Playback, Music folders, History Sync and YouTube.
 * [readout] is the output readout (spec 6.3); Bit-Perfect's row is the BP
 * button's setting ([bitPerfect]), greyed out in the same cases
 * ([bitPerfectGreyed]). [sync] is History Sync's state (2026-12-02); [youtube] the
 * YouTube key's (2026-12-09). [scanText] is what
 * the Music folders header says of a scan, left of its refresh button (0.7.0).
 */
@Composable
fun SettingsScreen(
    folders: List<FolderLine>,
    actions: SettingsActions,
    readout: String = "",
    bitPerfect: Boolean = false,
    bitPerfectGreyed: Boolean = false,
    sync: Listens.SyncStatus = Listens.SyncStatus(),
    syncActions: HistorySyncActions = HistorySyncActions(),
    youtube: YouTubeSetup.Status = YouTubeSetup.Status(),
    youtubeActions: YouTubeActions = YouTubeActions(),
    nowMs: Long = System.currentTimeMillis(),
    zone: ZoneId = ZoneId.systemDefault(),
    scanText: String? = null,
    /** ThemeLab sets it to see the end of the History Sync and YouTube forms. */
    scroll: ScrollState = rememberScrollState(),
) {
    val t = LocalAppTheme.current
    TitledScreen("Settings", scroll) {
        Panel("Appearance") {
            SettingRow("Theme", t.name, onClick = actions.toggleTheme) {
                Chip(width = t.dp("settings.themeChipWidth"), onClick = actions.toggleTheme) {
                    Icon(if (t.isDark) AppIcons.MOON else AppIcons.SUN, t.dp("settings.chipIcon"), "color.text.status")
                }
            }
        }
        Panel("Playback") {
            val toggle = actions.toggleBitPerfect.takeUnless { bitPerfectGreyed }
            SettingRow("Bit-Perfect", readout.ifEmpty { "Shared" }, onClick = toggle, switchedOn = bitPerfect) {
                // The state in words beside the dot (the UI/UX review of 2026-11-22, finding 1; the user's
                // OK: "Yes, On/Off"; the word "Bit-Perfect" until then), as wide as the wider of the two
                // so the chip keeps its size at a tap. The row is the switch a screen reader finds.
                Box(Modifier.clearAndSetSemantics {}) {
                    Chip(
                        Modifier.alpha(if (bitPerfectGreyed) t.number("disabledOpacity").toFloat() else 1f),
                        onClick = toggle,
                    ) {
                        StatusDot(if (bitPerfect) "color.status.bitPerfectOn" else "color.status.bitPerfectOff")
                        ChipText(if (bitPerfect) "On" else "Off", Modifier.widthIn(min = chipTextWidth("On", "Off")))
                    }
                }
            }
        }
        Panel("Music folders", list = true, headerAction = {
            // The button keeps its room; a long note ellipsizes before it.
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (scanText != null) ScanNote(scanText, Modifier.weight(1f, fill = false))
                IconButtonSmall(AppIcons.REFRESH, actions.rescan)
            }
        }) {
            for (line in folders) FolderRow(line) { actions.setIncluded(line.folder.path, !line.folder.included) }
            ChipButton(
                "Add Folder…",
                Modifier.padding(
                    start = t.dp("settings.folderRowPaddingX"),
                    top = t.dp("settings.folderRowPaddingY"),
                    bottom = t.dp("panel.listPadding"),
                ),
                onClick = actions.addFolder,
            )
        }
        Panel("History Sync") { HistorySyncPanel(sync, syncActions, nowMs, zone) }
        Panel("YouTube") { YouTubePanel(youtube, youtubeActions) }
    }
}

/** What the History Sync panel can ask for (spec 4.5). */
class HistorySyncActions(
    val startSettingUp: () -> Unit = {},
    val saveAndSync: (repo: String, token: String) -> Unit = { _, _ -> },
    val cancel: () -> Unit = {},
    val stopSyncing: () -> Unit = {},
    /** A GitHub page in the browser: making a repository, or a token. */
    val openLink: (String) -> Unit = {},
)

/**
 * History Sync (spec 4.5, 2026-12-02, in Last.fm's place): where Listening History's
 * record is synced with the desktop's, as the desktop's Settings › History Sync window.
 * The dot and the status ("Last synced at 14:32."), the repository under it once set
 * up, the last sync's problem in plain words, and Set Up or Stop Syncing. Set Up opens
 * the repository and token fields in the panel, as Last.fm's Connect did.
 */
@Composable
private fun HistorySyncPanel(status: Listens.SyncStatus, actions: HistorySyncActions, nowMs: Long, zone: ZoneId) {
    val t = LocalAppTheme.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = t.dp("settings.rowPaddingX"), vertical = t.dp("settings.rowPaddingY"))
            .heightIn(min = t.dp("settings.rowMinHeight")),
        horizontalArrangement = Arrangement.spacedBy(t.dp("settings.rowGap")),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(t.dp("settings.lineGap"))) {
            Row(horizontalArrangement = Arrangement.spacedBy(t.dp("settings.dotGap")), verticalAlignment = Alignment.CenterVertically) {
                val working = status.setUp && status.error == null
                StatusDot(if (working) "color.status.lastFmDot" else "color.status.lastFmOff")
                Line(
                    HistoryWords.syncStatus(status.setUp, status.syncing, status.syncedAtMs, nowMs, zone),
                    t.text("settings.statusTextSize", "color.text.primary"),
                    maxLines = 2,
                )
            }
            if (status.setUp && status.repo != null) Line(status.repo, t.text("settings.valueSize", "color.text.muted"))
            if (status.error != null && !status.settingUp) Line(status.error, t.text("settings.valueSize", "color.text.muted"), maxLines = 4)
        }
        when {
            status.settingUp -> {}
            status.setUp -> ChipButton("Stop Syncing", onClick = actions.stopSyncing.takeUnless { status.syncing })
            else -> ChipButton("Set Up", onClick = actions.startSettingUp)
        }
    }
    if (status.settingUp) SetUpForm(status, actions)
}

/**
 * The repository ("owner/name", or its address pasted from GitHub) and the token, a
 * fine-grained one limited to that repository (Contents: read and write). The token is
 * held only while the form shows (not in saved state), drawn as dots, and saved
 * encrypted on this phone; it is never shown again.
 */
@Composable
private fun SetUpForm(status: Listens.SyncStatus, actions: HistorySyncActions) {
    val t = LocalAppTheme.current
    var repo by rememberSaveable(status.repo) { mutableStateOf(status.repo.orEmpty()) }
    var token by remember { mutableStateOf("") }
    val canSend = repo.isNotBlank() && token.isNotBlank() && !status.sending
    val send = { actions.saveAndSync(repo, token) }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = t.dp("settings.rowPaddingX"), end = t.dp("settings.rowPaddingX"), bottom = t.dp("form.formPaddingBottom")),
        verticalArrangement = Arrangement.spacedBy(t.dp("form.formGap")),
    ) {
        val message = t.text("form.messageSize", "color.text.secondary")
        Line(
            "Your listens sync through a private GitHub repository of yours, with a token that can read and write its contents. The token is kept on this phone, encrypted.",
            message,
            maxLines = 5,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(t.dp("form.buttonGap"))) {
            ChipButton("New Repository", onClick = { actions.openLink(NEW_REPOSITORY_URL) })
            ChipButton("New Token", onClick = { actions.openLink(NEW_TOKEN_URL) })
        }
        if (status.formError != null) Line(status.formError, t.text("form.messageSize", "color.text.primary"), maxLines = 4)
        FormField("Repository", repo, null, KeyboardType.Uri, ImeAction.Next) { repo = it.trim() }
        FormField("Token", token, null, KeyboardType.Password, ImeAction.Done, hidden = true, onDone = send.takeIf { canSend }) { token = it.trim() }
        ButtonRow {
            if (status.sending) Line("Syncing…", message, Modifier.weight(1f))
            ChipButton("Cancel", onClick = actions.cancel.takeUnless { status.sending })
            ChipButton("Save and Sync", onClick = send.takeIf { canSend })
        }
    }
}

/** What the YouTube panel can ask for (spec 4.5). */
class YouTubeActions(
    val startSettingUp: () -> Unit = {},
    val save: (key: String) -> Unit = {},
    val cancel: () -> Unit = {},
    val remove: () -> Unit = {},
    /** Google Cloud's page in the browser: the API to turn on, or a new key. */
    val openLink: (String) -> Unit = {},
)

/**
 * YouTube (spec 4.5, 2026-12-09): the key the Genius screen's YOUTUBE COMMENTS need, in
 * History Sync's shape. The dot and the status, and Set Up or Remove Key; Set Up opens
 * the key field in the panel.
 */
@Composable
private fun YouTubePanel(status: YouTubeSetup.Status, actions: YouTubeActions) {
    val t = LocalAppTheme.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = t.dp("settings.rowPaddingX"), vertical = t.dp("settings.rowPaddingY"))
            .heightIn(min = t.dp("settings.rowMinHeight")),
        horizontalArrangement = Arrangement.spacedBy(t.dp("settings.rowGap")),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(t.dp("settings.dotGap")), verticalAlignment = Alignment.CenterVertically) {
            StatusDot(if (status.setUp) "color.status.lastFmDot" else "color.status.lastFmOff")
            Line(
                if (status.setUp) YOUTUBE_ON else YOUTUBE_OFF,
                t.text("settings.statusTextSize", "color.text.primary"),
                // Three lines, so a large font size still reads it whole beside the chip.
                maxLines = 3,
            )
        }
        when {
            status.settingUp -> {}
            status.setUp -> ChipButton("Remove Key", onClick = actions.remove)
            else -> ChipButton("Set Up", onClick = actions.startSettingUp)
        }
    }
    if (status.settingUp) YouTubeKeyForm(status, actions)
}

/**
 * The key: a YouTube Data API v3 key from the user's own Google Cloud project. Held only
 * while the form shows (not in saved state), drawn as dots, checked with YouTube, then
 * kept encrypted on this phone; never shown again.
 */
@Composable
private fun YouTubeKeyForm(status: YouTubeSetup.Status, actions: YouTubeActions) {
    val t = LocalAppTheme.current
    var key by remember { mutableStateOf("") }
    val canSave = key.isNotBlank() && !status.checking
    val save = { actions.save(key) }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = t.dp("settings.rowPaddingX"), end = t.dp("settings.rowPaddingX"), bottom = t.dp("form.formPaddingBottom")),
        verticalArrangement = Arrangement.spacedBy(t.dp("form.formGap")),
    ) {
        val message = t.text("form.messageSize", "color.text.secondary")
        Line(
            "The comments come through a YouTube Data API key of yours, free from Google Cloud: turn the API on in a project, then make an API key there. The key is kept on this phone, encrypted.",
            message,
            maxLines = 6,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(t.dp("form.buttonGap"))) {
            ChipButton("Turn On the API", onClick = { actions.openLink(YouTubeSetup.API_URL) })
            ChipButton("New Key", onClick = { actions.openLink(YouTubeSetup.NEW_KEY_URL) })
        }
        if (status.formError != null) Line(status.formError, t.text("form.messageSize", "color.text.primary"), maxLines = 4)
        FormField("Key", key, null, KeyboardType.Password, ImeAction.Done, hidden = true, onDone = save.takeIf { canSave }) { key = it.trim() }
        ButtonRow {
            if (status.checking) Line("Checking…", message, Modifier.weight(1f))
            ChipButton("Cancel", onClick = actions.cancel.takeUnless { status.checking })
            ChipButton("Save", onClick = save.takeIf { canSave })
        }
    }
}

/** The YouTube panel's status line. */
const val YOUTUBE_OFF = "Not set up: Genius shows no YouTube comments."
const val YOUTUBE_ON = "Set up: Genius shows YouTube comments."

/** GitHub's pages for a new repository and a new fine-grained token: the desktop's `HistorySyncViewModel`'s. */
const val NEW_REPOSITORY_URL = "https://github.com/new"
const val NEW_TOKEN_URL = "https://github.com/settings/personal-access-tokens/new"

@Composable
private fun ButtonRow(content: @Composable RowScope.() -> Unit) {
    val t = LocalAppTheme.current
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(t.dp("form.buttonGap"), Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * A labelled one-line field, drawn as the search field is (`panel.bg`, `panel.border`,
 * `shadow.searchInset`). [contentType] lets the phone's password manager fill it;
 * a [hidden] one shows dots.
 */
@Composable
private fun FormField(
    label: String,
    value: String,
    contentType: ContentType?,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    hidden: Boolean = false,
    onDone: (() -> Unit)? = null,
    onValue: (String) -> Unit,
) {
    val t = LocalAppTheme.current
    val shape = RoundedCornerShape(t.radius("radius.surface"))
    // Focused, the whole box and `form.formGap` under it stay above the keyboard (the UI/UX review
    // of 2026-11-22, finding 7): Android shows only the line being typed, and settled with the
    // box's foot under the keyboard. Asked again at each step of the keyboard sliding up.
    val density = LocalDensity.current
    val requester = remember { BringIntoViewRequester() }
    var focused by remember { mutableStateOf(false) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    val keyboard = WindowInsets.ime.getBottom(density)
    val clearance = with(density) { t.dp("form.formGap").toPx() }
    LaunchedEffect(focused, keyboard, size) {
        if (focused && size != IntSize.Zero) requester.bringIntoView(Rect(0f, 0f, size.width.toFloat(), size.height + clearance))
    }
    Column(verticalArrangement = Arrangement.spacedBy(t.dp("form.fieldLabelGap"))) {
        Line(label, t.text("form.fieldLabelSize", "color.text.muted"))
        BasicTextField(
            value = value,
            onValueChange = onValue,
            modifier = Modifier.fillMaxWidth().height(t.dp("form.fieldHeight"))
                .bringIntoViewRequester(requester)
                .onSizeChanged { size = it }
                .onFocusChanged { focused = it.isFocused }
                .then(if (contentType != null) Modifier.semantics { this.contentType = contentType } else Modifier),
            singleLine = true,
            textStyle = t.text("form.fieldTextSize", "color.text.primary"),
            cursorBrush = SolidColor(t.color("color.accent.playback")),
            visualTransformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
            decorationBox = { field ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .tokenSurface(shape, t.color("color.panel.bg"), t.shadow("shadow.searchInset"), t.color("color.panel.border"), t.dp("borderWidth"))
                        .padding(horizontal = t.dp("form.fieldPaddingX")),
                    contentAlignment = Alignment.CenterStart,
                ) { field() }
            },
        )
    }
}

/**
 * A folder (spec 4.5): the checkbox, its name and its path. One that can't be
 * reached (a removed SD card) is drawn at `disabledOpacity`, and its path line
 * says so; its tracks are kept.
 */
@Composable
private fun FolderRow(line: FolderLine, onToggle: () -> Unit) {
    val t = LocalAppTheme.current
    Row(
        Modifier
            .fillMaxWidth()
            .tappable(RoundedCornerShape(t.radius("radius.row")), onToggle)
            .padding(horizontal = t.dp("settings.folderRowPaddingX"), vertical = t.dp("settings.folderRowPaddingY"))
            .heightIn(min = t.dp("settings.folderRowMinHeight"))
            .let { if (line.unavailable) it.alpha(t.number("disabledOpacity").toFloat()) else it },
        horizontalArrangement = Arrangement.spacedBy(t.dp("settings.rowGap")),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FolderCheckbox(line.folder.included)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(t.dp("settings.lineGap"))) {
            Line(line.name, t.text("settings.folderNameSize", "color.text.primary"))
            Line(
                if (line.unavailable) "Not available · ${line.folder.path}" else line.folder.path,
                t.text("settings.folderPathSize", "color.text.muted"),
            )
        }
    }
}

/**
 * The panel header's small button (Music folders' refresh, Artists' shuffle): 32 dp, a
 * 16 dp icon in `text.muted`. [label] is what TalkBack (and a test) calls it.
 */
@Composable
fun IconButtonSmall(icon: AppIcon, onClick: () -> Unit, label: String? = null) {
    val t = LocalAppTheme.current
    androidx.compose.foundation.layout.Box(
        Modifier
            .size(t.dp("settings.headerActionButton"))
            .tappable(CircleShape, onClick)
            .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, t.dp("settings.headerActionIcon"), "color.text.muted") }
}

/**
 * A screen with a title in its top bar (Settings, Statistics; 18/600,
 * `text.heading`) and panels `settings.sectionGap` apart that scroll.
 */
@Composable
fun TitledScreen(title: String, scroll: ScrollState = rememberScrollState(), content: @Composable ColumnScope.() -> Unit) {
    val t = LocalAppTheme.current
    ScreenFrame(
        topBar = {
            TopBar(t.dp("topBar.paddingStart"), t.dp("topBar.paddingEnd"), t.dp("topBar.gap")) {
                Line(title, t.text("topBar.titleSize", "color.text.heading", weight = t.number("topBar.titleWeight").toInt()))
            }
        },
    ) {
        Column(
            Modifier.weight(1f).verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(t.dp("settings.sectionGap") - t.dp("panel.marginBottom")),
        ) {
            content()
            Spacer(Modifier)
        }
    }
}

/** The widest of [texts] in a chip's text style, at the phone's font size: Bit-Perfect's "On" / "Off". */
@Composable
internal fun chipTextWidth(vararg texts: String): Dp {
    val t = LocalAppTheme.current
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val style = t.text("settings.chipTextSize", "color.text.status")
    val widest = remember(texts.toList(), style, density) { texts.maxOf { measurer.measure(it, style, maxLines = 1).size.width } }
    return with(density) { widest.toDp() }
}
