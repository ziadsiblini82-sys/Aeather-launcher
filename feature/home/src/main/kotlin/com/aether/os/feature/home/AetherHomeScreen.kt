package com.aether.os.feature.home

import androidx.activity.compose.BackHandler
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import com.aether.os.core.model.PinnedWidgetItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherGlassSurface
import com.aether.os.core.designsystem.AetherIconButton
import com.aether.os.core.designsystem.AetherSliderRow
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.designsystem.AetherTextField
import com.aether.os.core.model.AetherHomeConfig
import com.aether.os.core.model.AetherIconsConfig
import com.aether.os.core.model.AetherWallpaperPresets
import com.aether.os.core.model.DrawerSortMode
import com.aether.os.core.model.GestureAction
import com.aether.os.core.model.HomeFolder
import com.aether.os.core.model.HomeShortcutItem
import com.aether.os.core.model.WallpaperSource
import com.aether.os.core.theme.AetherColorMath
import com.aether.os.core.theme.AetherRadii
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults
import com.aether.os.feature.icons.AetherStyledIcon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun AetherHomeScreen(
    homeConfig: AetherHomeConfig,
    iconsConfig: AetherIconsConfig,
    installedApps: List<InstalledAppEntry>,
    onUpdateHomeConfig: (AetherHomeConfig) -> Unit,
    onRequestNavigate: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = AetherThemeDefaults.palette
    val pagerState = rememberPagerState(pageCount = { homeConfig.pageCount.coerceAtLeast(1) })

    var showDrawer by remember { mutableStateOf(false) }
    var drawerSearch by remember { mutableStateOf("") }
    var drawerCategory by remember { mutableStateOf("All") }
    var showLauncherSettings by remember { mutableStateOf(false) }
    var openFolder by remember { mutableStateOf<HomeFolder?>(null) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var selectedShortcutApp by remember { mutableStateOf<InstalledAppEntry?>(null) }
    var clockNowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    var pendingWidgetId by remember { mutableStateOf<Int?>(null) }
    var customWallpaperBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    val widgetHostManager = remember(context) { AetherWidgetHostManager(context) }
    DisposableEffect(widgetHostManager) {
        widgetHostManager.startListening()
        onDispose { widgetHostManager.stopListening() }
    }

    LaunchedEffect(homeConfig.wallpaperSource, homeConfig.customWallpaperUri) {
        customWallpaperBitmap = if (
            homeConfig.wallpaperSource == WallpaperSource.CUSTOM_URI &&
            !homeConfig.customWallpaperUri.isNullOrBlank()
        ) {
            withContext(Dispatchers.IO) {
                AetherWallpaperLoader.loadSampledBitmap(context, homeConfig.customWallpaperUri)
            }
        } else null
    }

    val pickWallpaperLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Continue even if provider does not support persistable flags
            }
            onUpdateHomeConfig(
                homeConfig.copy(
                    wallpaperSource = WallpaperSource.CUSTOM_URI,
                    customWallpaperUri = uri.toString()
                )
            )
            onShowMessage("Custom wallpaper applied.")
        }
    }

    val pickWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val widgetId = pendingWidgetId ?: return@rememberLauncherForActivityResult
        pendingWidgetId = null
        if (result.resultCode == Activity.RESULT_OK) {
            val resolvedId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId) ?: widgetId
            val info = widgetHostManager.appWidgetManager.getAppWidgetInfo(resolvedId)
            val label = info?.loadLabel(context.packageManager) ?: "Widget"
            val updated = homeConfig.widgets + PinnedWidgetItem(
                appWidgetId = resolvedId,
                label = label,
                pageIndex = pagerState.currentPage
            )
            onUpdateHomeConfig(homeConfig.copy(widgets = updated.distinctBy { it.appWidgetId }))
            onShowMessage("Added widget: $label")
        } else {
            widgetHostManager.deleteId(widgetId)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            clockNowMs = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    BackHandler(enabled = showDrawer || showLauncherSettings || openFolder != null || showCreateFolderDialog || selectedShortcutApp != null) {
        when {
            selectedShortcutApp != null -> selectedShortcutApp = null
            openFolder != null -> openFolder = null
            showCreateFolderDialog -> showCreateFolderDialog = false
            showLauncherSettings -> showLauncherSettings = false
            showDrawer -> showDrawer = false
        }
    }

    val categories = remember(installedApps) {
        listOf("All") + installedApps.map { it.category }.distinct().sorted()
    }

    val drawerItems = remember(installedApps, drawerSearch, drawerCategory, homeConfig.drawerSortMode, homeConfig.recentLaunches) {
        LauncherAppsRepository.filterAndSort(
            apps = installedApps,
            query = drawerSearch,
            category = drawerCategory,
            sortMode = homeConfig.drawerSortMode,
            recentLaunches = homeConfig.recentLaunches
        )
    }

    fun launchWithTracking(pkg: String) {
        val ok = LauncherAppsRepository.launchApp(context, pkg)
        if (ok) {
            onUpdateHomeConfig(
                homeConfig.copy(
                    recentLaunches = homeConfig.recentLaunches + (pkg to System.currentTimeMillis())
                )
            )
        } else {
            onShowMessage("Could not launch $pkg.")
        }
    }

    fun triggerGesture(action: GestureAction) {
        when (action) {
            GestureAction.OPEN_APP_DRAWER -> {
                drawerSearch = ""
                showDrawer = true
            }
            GestureAction.OPEN_SEARCH -> {
                drawerSearch = ""
                showDrawer = true
            }
            GestureAction.OPEN_STUDIO -> onRequestNavigate("studio")
            GestureAction.OPEN_LOCK_PREVIEW -> onRequestNavigate("lock")
            GestureAction.NONE -> Unit
        }
    }

    // Background wallpaper layer
    val bgModifier = if (homeConfig.wallpaperSource == WallpaperSource.GRADIENT_PRESET) {
        val preset = AetherWallpaperPresets.findById(homeConfig.wallpaperPresetId)
        Modifier.background(
            Brush.verticalGradient(
                listOf(
                    AetherColorMath.parseHex(preset.startHex),
                    AetherColorMath.parseHex(preset.midHex),
                    AetherColorMath.parseHex(preset.endHex)
                )
            )
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(bgModifier)
            .pointerInput(homeConfig.doubleTapAction) {
                detectTapGestures(
                    onDoubleTap = { triggerGesture(homeConfig.doubleTapAction) }
                )
            }
            .pointerInput(homeConfig.swipeUpAction, homeConfig.swipeDownAction) {
                var totalDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onVerticalDrag = { _, dragAmount -> totalDrag += dragAmount },
                    onDragEnd = {
                        if (totalDrag < -90f) triggerGesture(homeConfig.swipeUpAction)
                        else if (totalDrag > 90f) triggerGesture(homeConfig.swipeDownAction)
                    }
                )
            }
    ) {
        val wp = customWallpaperBitmap
        if (wp != null && homeConfig.wallpaperSource == WallpaperSource.CUSTOM_URI) {
            Image(
                bitmap = wp.asImageBitmap(),
                contentDescription = "Custom Wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 86.dp)
        ) {
            // Top bar: Glance clock + quick actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = homeConfig.horizontalMarginDp.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val timeLabel = remember(clockNowMs) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(clockNowMs)) }
                    val dateLabel = remember(clockNowMs) { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(clockNowMs)) }
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.textPrimary
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AetherIconButton(
                        icon = Icons.Rounded.Search,
                        contentDescription = "Search Apps",
                        onClick = { showDrawer = true }
                    )
                    AetherIconButton(
                        icon = Icons.Rounded.CreateNewFolder,
                        contentDescription = "New Folder",
                        onClick = { showCreateFolderDialog = true }
                    )
                    AetherIconButton(
                        icon = Icons.Rounded.Tune,
                        contentDescription = "Home Settings",
                        onClick = { showLauncherSettings = true }
                    )
                }
            }

            // Home Pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val pageFolders = homeConfig.folders.filter { it.pageIndex == pageIndex }
                val pinnedForPage = homeConfig.pinnedItems.filter { !it.inDock && it.pageIndex == pageIndex }
                val fallbackApps = if (pinnedForPage.isEmpty() && pageIndex == 0 && pageFolders.isEmpty()) {
                    installedApps.take(homeConfig.gridColumns * 2).map {
                        HomeShortcutItem(it.packageName, it.label, 0, false)
                    }
                } else {
                    pinnedForPage
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = homeConfig.horizontalMarginDp.dp),
                    verticalArrangement = Arrangement.spacedBy(homeConfig.itemSpacingDp.dp)
                ) {
                    // Built-in Glass Glance Widget on Page 0
                    if (pageIndex == 0) {
                        AetherGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = AetherRadii.lg,
                            contentPadding = 14.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Aether Glance",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = "${installedApps.size} apps · Swipe up for drawer · Double-tap gesture",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary
                                    )
                                }
                                AetherStatusBadge("Live")
                            }
                        }
                    }

                    // Pinned live Android AppWidgets
                    val pageWidgets = homeConfig.widgets.filter { it.pageIndex == pageIndex }
                    pageWidgets.forEach { pinned ->
                        AetherGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = AetherRadii.lg,
                            contentPadding = 8.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = pinned.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                    Text(
                                        text = "Remove",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.error,
                                        modifier = Modifier.clickable {
                                            widgetHostManager.deleteId(pinned.appWidgetId)
                                            onUpdateHomeConfig(
                                                homeConfig.copy(
                                                    widgets = homeConfig.widgets.filterNot { it.appWidgetId == pinned.appWidgetId }
                                                )
                                            )
                                        }
                                    )
                                }
                                AndroidView(
                                    factory = { ctx ->
                                        widgetHostManager.createWidgetView(ctx, pinned.appWidgetId)
                                            ?: android.widget.TextView(ctx).apply {
                                                text = "Widget unavailable"
                                            }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                )
                            }
                        }
                    }

                    // Folder strip
                    if (pageFolders.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(homeConfig.itemSpacingDp.dp),
                            verticalArrangement = Arrangement.spacedBy(homeConfig.itemSpacingDp.dp)
                        ) {
                            pageFolders.forEach { folder ->
                                Column(
                                    modifier = Modifier
                                        .width(74.dp)
                                        .clickable { openFolder = folder },
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    AetherGlassSurface(
                                        cornerRadius = AetherRadii.md,
                                        contentPadding = 14.dp
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Folder,
                                            contentDescription = folder.name,
                                            tint = palette.accent,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = folder.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // App Grid
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(homeConfig.gridColumns),
                        horizontalArrangement = Arrangement.spacedBy(homeConfig.itemSpacingDp.dp),
                        verticalArrangement = Arrangement.spacedBy(homeConfig.itemSpacingDp.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        items(fallbackApps, key = { "${pageIndex}_${it.packageName}" }) { item ->
                            val spec = iconsConfig.effectiveStyleFor(item.packageName)
                            Column(
                                modifier = Modifier
                                    .combinedClickable(
                                        onClick = { launchWithTracking(item.packageName) },
                                        onLongClick = {
                                            selectedShortcutApp = installedApps.firstOrNull { it.packageName == item.packageName }
                                                ?: InstalledAppEntry(item.packageName, item.label, "Apps")
                                        }
                                    )
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AetherStyledIcon(
                                    spec = spec,
                                    label = item.label,
                                    size = 54.dp
                                )
                                if (homeConfig.showHomeLabels && spec.showLabel) {
                                    Spacer(Modifier.height(5.dp))
                                    Text(
                                        text = item.label,
                                        fontSize = iconsConfig.labelSizeSp.sp,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Page indicator dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(homeConfig.pageCount) { i ->
                    val active = pagerState.currentPage == i
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (active) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) palette.accent else palette.border)
                    )
                }
            }

            // Persistent Glass Dock
            if (homeConfig.showDock) {
                val dockApps = homeConfig.pinnedItems.filter { it.inDock }.take(homeConfig.dockMaxItems)
                    .ifEmpty {
                        installedApps.take(homeConfig.dockMaxItems.coerceAtMost(4)).map {
                            HomeShortcutItem(it.packageName, it.label, 0, true)
                        }
                    }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = homeConfig.horizontalMarginDp.dp)
                ) {
                    AetherGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = AetherRadii.xl,
                        contentPadding = 10.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dockApps.forEach { item ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { launchWithTracking(item.packageName) }
                                ) {
                                    AetherStyledIcon(
                                        spec = iconsConfig.effectiveStyleFor(item.packageName),
                                        label = item.label,
                                        size = 48.dp
                                    )
                                    if (homeConfig.showDockLabels) {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent.copy(alpha = 0.22f))
                                    .clickable { showDrawer = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Apps, "App Drawer", tint = palette.accent)
                            }
                        }
                    }
                }
            }
        }

        // App Drawer Overlay
        if (showDrawer) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.background.copy(alpha = 0.88f))
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = AetherSpacing.screenHorizontal, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("App Drawer (${drawerItems.size})", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                        AetherIconButton(Icons.Rounded.Close, "Close Drawer", onClick = { showDrawer = false })
                    }
                    AetherTextField(
                        value = drawerSearch,
                        onValueChange = { drawerSearch = it },
                        placeholder = "Search installed apps...",
                        leadingIcon = Icons.Rounded.Search
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { cat ->
                            AetherChip(
                                label = cat,
                                selected = drawerCategory == cat,
                                onClick = { drawerCategory = cat }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DrawerSortMode.entries.forEach { mode ->
                            AetherChip(
                                label = mode.name.replace('_', '-'),
                                selected = homeConfig.drawerSortMode == mode,
                                onClick = { onUpdateHomeConfig(homeConfig.copy(drawerSortMode = mode)) }
                            )
                        }
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(homeConfig.gridColumns),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 100.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(drawerItems, key = { it.packageName }) { app ->
                            Column(
                                modifier = Modifier.combinedClickable(
                                    onClick = {
                                        showDrawer = false
                                        launchWithTracking(app.packageName)
                                    },
                                    onLongClick = { selectedShortcutApp = app }
                                ),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AetherStyledIcon(
                                    spec = iconsConfig.effectiveStyleFor(app.packageName),
                                    label = app.label,
                                    size = 52.dp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Home Settings Dialog
        if (showLauncherSettings) {
            AlertDialog(
                onDismissRequest = { showLauncherSettings = false },
                containerColor = palette.surfaceElevated,
                title = { Text("Aether Home Settings", color = palette.textPrimary) },
                text = {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.height(380.dp)) {
                        item {
                            AetherButton(
                                text = "Default Launcher / Switch Back",
                                onClick = {
                                    if (!LauncherAppsRepository.openDefaultHomeSettings(context)) {
                                        onShowMessage("Open Android Settings → Apps → Default apps → Home app.")
                                    }
                                },
                                leadingIcon = Icons.Rounded.Home,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            AetherSliderRow(
                                label = "Grid Columns",
                                valueLabel = "${homeConfig.gridColumns}",
                                value = homeConfig.gridColumns.toFloat(),
                                valueRange = 3f..6f,
                                onValueChange = { onUpdateHomeConfig(homeConfig.copy(gridColumns = it.toInt())) }
                            )
                            AetherSliderRow(
                                label = "Home Pages",
                                valueLabel = "${homeConfig.pageCount}",
                                value = homeConfig.pageCount.toFloat(),
                                valueRange = 1f..5f,
                                onValueChange = { onUpdateHomeConfig(homeConfig.copy(pageCount = it.toInt())) }
                            )
                            AetherSliderRow(
                                label = "Horizontal Margin",
                                valueLabel = "${homeConfig.horizontalMarginDp.toInt()} dp",
                                value = homeConfig.horizontalMarginDp,
                                valueRange = 8f..36f,
                                onValueChange = { onUpdateHomeConfig(homeConfig.copy(horizontalMarginDp = it)) }
                            )
                            AetherSliderRow(
                                label = "Item Spacing",
                                valueLabel = "${homeConfig.itemSpacingDp.toInt()} dp",
                                value = homeConfig.itemSpacingDp,
                                valueRange = 6f..24f,
                                onValueChange = { onUpdateHomeConfig(homeConfig.copy(itemSpacingDp = it)) }
                            )
                            AetherSwitchRow(
                                title = "Show Dock",
                                checked = homeConfig.showDock,
                                onCheckedChange = { onUpdateHomeConfig(homeConfig.copy(showDock = it)) }
                            )
                            AetherSwitchRow(
                                title = "Show Dock Labels",
                                checked = homeConfig.showDockLabels,
                                onCheckedChange = { onUpdateHomeConfig(homeConfig.copy(showDockLabels = it)) }
                            )
                            AetherSwitchRow(
                                title = "Show Home Labels",
                                checked = homeConfig.showHomeLabels,
                                onCheckedChange = { onUpdateHomeConfig(homeConfig.copy(showHomeLabels = it)) }
                            )
                        }
                        item {
                            Text("Wallpaper Mode", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                WallpaperSource.entries.forEach { src ->
                                    AetherChip(
                                        label = src.name.replace('_', ' '),
                                        selected = homeConfig.wallpaperSource == src,
                                        onClick = { onUpdateHomeConfig(homeConfig.copy(wallpaperSource = src)) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            AetherButton(
                                text = "Pick Custom Wallpaper",
                                onClick = { pickWallpaperLauncher.launch(arrayOf("image/*")) },
                                variant = AetherButtonVariant.GLASS,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            AetherButton(
                                text = "Add Android Widget",
                                onClick = {
                                    try {
                                        val id = widgetHostManager.allocateId()
                                        pendingWidgetId = id
                                        showLauncherSettings = false
                                        pickWidgetLauncher.launch(widgetHostManager.buildPickWidgetIntent(id))
                                    } catch (_: Exception) {
                                        onShowMessage("Widget picker unavailable on this device.")
                                    }
                                },
                                leadingIcon = Icons.Rounded.Widgets,
                                variant = AetherButtonVariant.SECONDARY,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                },
                confirmButton = {
                    AetherButton("Done", onClick = { showLauncherSettings = false })
                }
            )
        }

        // Create Folder Dialog
        if (showCreateFolderDialog) {
            AlertDialog(
                onDismissRequest = { showCreateFolderDialog = false },
                containerColor = palette.surfaceElevated,
                title = { Text("Create Folder", color = palette.textPrimary) },
                text = {
                    AetherTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        placeholder = "Folder name (e.g. Productivity)"
                    )
                },
                confirmButton = {
                    AetherButton(
                        text = "Create",
                        onClick = {
                            val name = newFolderName.trim().ifBlank { "Folder" }
                            val folder = HomeFolder(
                                id = UUID.randomUUID().toString(),
                                name = name,
                                pageIndex = pagerState.currentPage
                            )
                            onUpdateHomeConfig(homeConfig.copy(folders = homeConfig.folders + folder))
                            newFolderName = ""
                            showCreateFolderDialog = false
                        }
                    )
                },
                dismissButton = {
                    TextButton(onClick = { showCreateFolderDialog = false }) {
                        Text("Cancel", color = palette.textSecondary)
                    }
                }
            )
        }

        // Folder Modal Sheet
        val folder = openFolder
        if (folder != null) {
            AlertDialog(
                onDismissRequest = { openFolder = null },
                containerColor = palette.surfaceElevated,
                title = { Text(folder.name, color = palette.textPrimary) },
                text = {
                    val appsInFolder = installedApps.filter { folder.packageNames.contains(it.packageName) }
                    if (appsInFolder.isEmpty()) {
                        Text("Long-press any app to add it to ${folder.name}.", color = palette.textSecondary)
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            appsInFolder.forEach { entry ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable {
                                        openFolder = null
                                        launchWithTracking(entry.packageName)
                                    }
                                ) {
                                    AetherStyledIcon(iconsConfig.effectiveStyleFor(entry.packageName), entry.label, size = 48.dp)
                                    Text(entry.label, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary, maxLines = 1)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    AetherButton("Close", onClick = { openFolder = null })
                },
                dismissButton = {
                    TextButton(onClick = {
                        onUpdateHomeConfig(homeConfig.copy(folders = homeConfig.folders.filterNot { it.id == folder.id }))
                        openFolder = null
                    }) {
                        Text("Delete Folder", color = palette.error)
                    }
                }
            )
        }

        // App Shortcut Long-Press Dialog
        val shortcutApp = selectedShortcutApp
        if (shortcutApp != null) {
            AlertDialog(
                onDismissRequest = { selectedShortcutApp = null },
                containerColor = palette.surfaceElevated,
                title = { Text(shortcutApp.label, color = palette.textPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AetherButton(
                            text = "Pin to Home Page",
                            onClick = {
                                val next = homeConfig.pinnedItems + HomeShortcutItem(
                                    shortcutApp.packageName,
                                    shortcutApp.label,
                                    pagerState.currentPage,
                                    false
                                )
                                onUpdateHomeConfig(homeConfig.copy(pinnedItems = next.distinctBy { "${it.packageName}_${it.inDock}" }))
                                selectedShortcutApp = null
                                onShowMessage("Pinned ${shortcutApp.label} to Home.")
                            },
                            leadingIcon = Icons.Rounded.Add,
                            modifier = Modifier.fillMaxWidth()
                        )
                        AetherButton(
                            text = "Customize Icon",
                            onClick = {
                                selectedShortcutApp = null
                                onRequestNavigate("icons")
                            },
                            variant = AetherButtonVariant.GLASS,
                            leadingIcon = Icons.Rounded.Palette,
                            modifier = Modifier.fillMaxWidth()
                        )
                        AetherButton(
                            text = "App Info",
                            onClick = {
                                LauncherAppsRepository.openAppInfo(context, shortcutApp.packageName)
                                selectedShortcutApp = null
                            },
                            variant = AetherButtonVariant.SECONDARY,
                            leadingIcon = Icons.Rounded.Info,
                            modifier = Modifier.fillMaxWidth()
                        )
                        homeConfig.folders.firstOrNull()?.let { targetFolder ->
                            AetherButton(
                                text = "Add to '${targetFolder.name}'",
                                onClick = {
                                    val updatedFolders = homeConfig.folders.map { f ->
                                        if (f.id == targetFolder.id) {
                                            f.copy(packageNames = (f.packageNames + shortcutApp.packageName).distinct())
                                        } else f
                                    }
                                    onUpdateHomeConfig(homeConfig.copy(folders = updatedFolders))
                                    selectedShortcutApp = null
                                    onShowMessage("Added ${shortcutApp.label} to ${targetFolder.name}.")
                                },
                                variant = AetherButtonVariant.SECONDARY,
                                leadingIcon = Icons.Rounded.Folder,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { selectedShortcutApp = null }) {
                        Text("Close", color = palette.textSecondary)
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        LauncherAppsRepository.requestUninstall(context, shortcutApp.packageName)
                        selectedShortcutApp = null
                    }) {
                        Text("Uninstall", color = palette.error)
                    }
                }
            )
        }
    }
}
