package io.github.zxaidman.kestrel.feature.home

import android.content.res.Configuration
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.zxaidman.kestrel.core.input.AnalogProfile
import io.github.zxaidman.kestrel.core.settings.KestrelSettings
import io.github.zxaidman.kestrel.diagnostics.InputPreviewScreen
import io.github.zxaidman.kestrel.diagnostics.InputPreviewState
import io.github.zxaidman.kestrel.feature.testground.TestGroundScreen
import io.github.zxaidman.kestrel.feature.testground.TestGroundState
import io.github.zxaidman.kestrel.platform.overlay.ControllerOverlay
import io.github.zxaidman.kestrel.platform.session.ControllerSessionService
import io.github.zxaidman.kestrel.platform.session.SessionState
import io.github.zxaidman.kestrel.platform.settings.AppSettings
import io.github.zxaidman.kestrel.platform.shizuku.ShizukuCapability
import io.github.zxaidman.kestrel.platform.storage.KestrelStorage
import io.github.zxaidman.kestrel.ui.components.KCollapsibleCard
import io.github.zxaidman.kestrel.ui.components.KFilterChip
import io.github.zxaidman.kestrel.ui.components.KTag
import io.github.zxaidman.kestrel.ui.components.KTagTone
import io.github.zxaidman.kestrel.ui.theme.KButton
import io.github.zxaidman.kestrel.ui.theme.KOutlinedButton
import io.github.zxaidman.kestrel.ui.theme.LocalKestrelSignals
import kotlin.math.roundToInt

public enum class KestrelDestination(val label: String, val icon: ImageVector) {
    LIBRARY("Library", Icons.Filled.Home),
    PAD("Pad", Icons.Filled.PlayArrow),
    TEST("Test", Icons.Filled.Check),
    DEV("Dev", Icons.Filled.Build),
}

/**
 * Unified Kestrel product shell (`CRIT-2`).
 *
 * Replaces the single raw diagnostics scroll with a collapsible-card, tag-driven workspace and
 * responsive navigation (bottom bar in portrait, side rail in landscape) while keeping developer
 * diagnostics accessible behind the `Dev` tab.
 */
@Composable
public fun KestrelShell(
    previewState: InputPreviewState,
    testGroundState: TestGroundState,
    onSaveReport: () -> Unit,
    onShareReport: () -> Unit,
    onEditLayout: () -> Unit,
) {
    var destination by rememberSaveable { mutableStateOf(KestrelDestination.LIBRARY) }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val signals = LocalKestrelSignals.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SessionTopBar()
        },
        bottomBar = {
            if (!isLandscape) {
                NavigationBar(
                    containerColor = signals.surface1,
                    tonalElevation = 0.dp,
                ) {
                    KestrelDestination.entries.forEach { dest ->
                        NavigationBarItem(
                            selected = destination == dest,
                            onClick = { destination = dest },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label, maxLines = 1) },
                        )
                    }
                    NavigationBarItem(
                        selected = false,
                        onClick = onEditLayout,
                        icon = { Icon(Icons.Filled.Settings, contentDescription = "Editor") },
                        label = { Text("Editor", maxLines = 1) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (isLandscape) {
                NavigationRail(
                    containerColor = signals.surface1,
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    KestrelDestination.entries.forEach { dest ->
                        NavigationRailItem(
                            selected = destination == dest,
                            onClick = { destination = dest },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label, maxLines = 1) },
                        )
                    }
                    NavigationRailItem(
                        selected = false,
                        onClick = onEditLayout,
                        icon = { Icon(Icons.Filled.Settings, contentDescription = "Editor") },
                        label = { Text("Editor", maxLines = 1) },
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                when (destination) {
                    KestrelDestination.LIBRARY -> LibraryTab(
                        onEditLayout = onEditLayout,
                        onOpenTest = { destination = KestrelDestination.TEST },
                        onOpenDev = { destination = KestrelDestination.DEV },
                    )
                    KestrelDestination.PAD -> PadTab(onEditLayout = onEditLayout)
                    KestrelDestination.TEST -> TestGroundScreen(
                        state = testGroundState,
                        onClose = { destination = KestrelDestination.LIBRARY },
                        showDoneButton = false,
                    )
                    KestrelDestination.DEV -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        InputPreviewScreen(
                            state = previewState,
                            onSave = onSaveReport,
                            onShare = onShareReport,
                            onEditLayout = onEditLayout,
                            onTestGround = { destination = KestrelDestination.TEST },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionTopBar() {
    val context = LocalContext.current
    val signals = LocalKestrelSignals.current
    val sessionOpen = SessionState.open.value
    val overlayShown = SessionState.overlayShown.value

    Surface(
        color = signals.surface1,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .then(
                                Modifier.padding(0.dp)
                            ),
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = CircleShape,
                            color = if (sessionOpen) signals.proven else MaterialTheme.colorScheme.onSurfaceVariant,
                        ) {}
                    }
                    Text(
                        text = if (sessionOpen) "Pad Active" else "Pad Idle",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KOutlinedButton(
                        onClick = {
                            if (overlayShown) {
                                ControllerSessionService.hideOverlay(context)
                            } else {
                                ControllerSessionService.showOverlay(context)
                            }
                        },
                    ) {
                        Text(if (overlayShown) "Hide Pad" else "Overlay")
                    }
                    KButton(
                        onClick = {
                            if (sessionOpen) {
                                ControllerSessionService.stop(context)
                            } else {
                                ControllerSessionService.start(context)
                            }
                        },
                    ) {
                        Text(if (sessionOpen) "Stop" else "Start")
                    }
                }
            }
            HorizontalDivider(color = signals.border, thickness = 1.dp)
        }
    }
}

@Composable
private fun LibraryTab(
    onEditLayout: () -> Unit,
    onOpenTest: () -> Unit,
    onOpenDev: () -> Unit,
) {
    val context = LocalContext.current
    val shizuku = ShizukuCapability.state()
    val overlayOk = ControllerOverlay.permitted(context)
    val folderOk = KestrelStorage.usingChosenFolder(context)
    val readyCount = listOf(overlayOk, shizuku.usable, folderOk).count { it }
    var selectedFilter by rememberSaveable { mutableStateOf("All") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text(
                text = "Library",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Readiness, active controller layout, and quick actions.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Collapsible System Readiness
        KCollapsibleCard(
            title = "System Readiness",
            tagText = "$readyCount / 3 Ready",
            tagTone = if (readyCount == 3) KTagTone.PROVEN else KTagTone.PARTIAL,
            initiallyExpanded = readyCount < 3,
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KTag(
                    text = if (overlayOk) "Overlay ✓" else "Overlay Needed",
                    tone = if (overlayOk) KTagTone.PROVEN else KTagTone.PARTIAL,
                )
                KTag(
                    text = if (shizuku.usable) "Shizuku Ready" else "Shizuku Optional",
                    tone = if (shizuku.usable) KTagTone.PROVEN else KTagTone.NEUTRAL,
                )
                KTag(
                    text = if (folderOk) "Folder Linked" else "App Storage",
                    tone = if (folderOk) KTagTone.PROVEN else KTagTone.NEUTRAL,
                )
            }
            KOutlinedButton(onClick = onOpenDev, modifier = Modifier.fillMaxWidth()) {
                Text("Open Setup & Diagnostics")
            }
        }

        // Tag Filter Strip
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("All", "Controller", "Testing").forEach { filter ->
                KFilterChip(
                    label = filter,
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                )
            }
        }

        if (selectedFilter == "All" || selectedFilter == "Controller") {
            val activeLayout = AppSettings.current.value.layoutId
            val scalePct = (AppSettings.current.value.controlScale * 100f).roundToInt()
            KCollapsibleCard(
                title = "Active Controller Profile",
                tagText = activeLayout,
                tagTone = KTagTone.ACCENT,
                initiallyExpanded = true,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    KTag(text = "Scale $scalePct%", tone = KTagTone.NEUTRAL)
                    KTag(text = "Per-orientation", tone = KTagTone.NEUTRAL)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KButton(onClick = onEditLayout, modifier = Modifier.weight(1f)) {
                        Text("Edit Layout")
                    }
                    KOutlinedButton(onClick = onOpenTest, modifier = Modifier.weight(1f)) {
                        Text("Test Pad")
                    }
                }
            }
        }

        if (selectedFilter == "All" || selectedFilter == "Testing") {
            KCollapsibleCard(
                title = "Game Launcher (FEAT-5)",
                tagText = "Next Build",
                tagTone = KTagTone.PARTIAL,
                initiallyExpanded = false,
            ) {
                Text(
                    text = "Installed game discovery and per-app profile launching are scheduled for Build 4 (`FEAT-5`). You can already start the controller session from the top bar and switch to any game.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PadTab(onEditLayout: () -> Unit) {
    val context = LocalContext.current
    val settings = AppSettings.current.value
    val scalePct = (settings.controlScale * 100f).roundToInt()
    val profile = settings.stickProfile

    fun updateStick(change: (AnalogProfile) -> AnalogProfile) {
        AppSettings.update { it.copy(stickProfile = change(it.stickProfile)) }
        AppSettings.persist(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text(
                text = "Controller",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Expand a section to tune pad scale, idle timers, or stick curves.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        KCollapsibleCard(
            title = "Pad Geometry",
            tagText = "$scalePct%",
            tagTone = KTagTone.ACCENT,
            initiallyExpanded = true,
        ) {
            Slider(
                value = settings.controlScale.toFloat(),
                onValueChange = { value ->
                    val clamped = value.toDouble().coerceIn(KestrelSettings.MIN_CONTROL_SCALE, KestrelSettings.MAX_CONTROL_SCALE)
                    AppSettings.update { it.copy(controlScale = clamped) }
                    SessionState.controlScale.value = clamped.toFloat()
                    SessionState.overlay?.resize(clamped.toFloat())
                },
                onValueChangeFinished = { AppSettings.persist(context) },
                valueRange = KestrelSettings.MIN_CONTROL_SCALE.toFloat()..KestrelSettings.MAX_CONTROL_SCALE.toFloat(),
            )
            KButton(onClick = onEditLayout, modifier = Modifier.fillMaxWidth()) {
                Text("Open Layout Editor")
            }
        }

        KCollapsibleCard(
            title = "Idle Fade & Hide",
            tagText = "${settings.idle.controlsFadeSeconds}s → ${settings.idle.controlsHideSeconds}s",
            tagTone = KTagTone.NEUTRAL,
            initiallyExpanded = false,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Auto-fade inactive pad", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = settings.idle.controlsEnabled,
                    onCheckedChange = { checked ->
                        AppSettings.update { it.copy(idle = it.idle.copy(controlsEnabled = checked)) }
                        AppSettings.persist(context)
                    },
                )
            }
            Text(
                text = "Fade after ${settings.idle.controlsFadeSeconds}s · Hide after ${settings.idle.controlsHideSeconds}s",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        KCollapsibleCard(
            title = "Analog Stick Feel",
            tagText = "DZ %.2f · C %.2f".format(profile.deadzone, profile.curve),
            tagTone = KTagTone.ACCENT,
            initiallyExpanded = true,
        ) {
            Text(
                text = "Deadzone: %.2f".format(profile.deadzone),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
            )
            Slider(
                value = profile.deadzone.toFloat(),
                onValueChange = { v -> updateStick { it.copy(deadzone = v.toDouble()) } },
                valueRange = 0f..0.40f,
            )
            Text(
                text = "Curve: %.2f".format(profile.curve),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
            )
            Slider(
                value = profile.curve.toFloat(),
                onValueChange = { v -> updateStick { it.copy(curve = v.toDouble()) } },
                valueRange = 0.5f..2.5f,
            )
            Text(
                text = "Sensitivity: %.2f".format(profile.sensitivity),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
            )
            Slider(
                value = profile.sensitivity.toFloat(),
                onValueChange = { v -> updateStick { it.copy(sensitivity = v.toDouble()) } },
                valueRange = 0.5f..1.5f,
            )
        }
    }
}
