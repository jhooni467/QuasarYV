package com.quasaryv.app.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quasaryv.app.BuildConfig
import com.quasaryv.app.core.findActivity
import com.quasaryv.app.data.model.Video
import com.quasaryv.app.permissions.MediaAccess
import com.quasaryv.app.permissions.MediaPermissions
import com.quasaryv.app.ui.components.AccessActions
import com.quasaryv.app.ui.components.FloatingNavBar
import com.quasaryv.app.ui.components.GlassButton
import com.quasaryv.app.ui.components.QText
import com.quasaryv.app.ui.components.QuasarBackground
import com.quasaryv.app.ui.components.QuasarDialog
import com.quasaryv.app.ui.components.QuasarToast
import com.quasaryv.app.ui.components.SettingsFab
import com.quasaryv.app.ui.components.Tab
import com.quasaryv.app.ui.components.VideoActions
import com.quasaryv.app.ui.edit.EditVideoScreen
import com.quasaryv.app.ui.home.HomeScreen
import com.quasaryv.app.ui.library.LibraryScreen
import com.quasaryv.app.ui.library.VideoActionsDialog
import com.quasaryv.app.ui.navigation.Overlay
import com.quasaryv.app.ui.navigation.depth
import com.quasaryv.app.ui.player.PlayerScreen
import com.quasaryv.app.ui.settings.FoldersScreen
import com.quasaryv.app.ui.settings.SettingsScreen
import com.quasaryv.app.ui.shorts.ShortsScreen
import com.quasaryv.app.ui.theme.Motion
import com.quasaryv.app.ui.theme.Q
import com.quasaryv.app.ui.theme.QType
import com.quasaryv.app.ui.theme.QuasarTheme
import kotlin.math.abs

@Composable
fun AppRoot(vm: MainViewModel) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val videos by vm.videos.collectAsStateWithLifecycle()
    val shorts by vm.shorts.collectAsStateWithLifecycle()
    val loaded by vm.loaded.collectAsStateWithLifecycle()
    val scanning by vm.scanning.collectAsStateWithLifecycle()
    val access by vm.access.collectAsStateWithLifecycle()
    val folders by vm.folders.collectAsStateWithLifecycle()
    val tab by vm.tab.collectAsStateWithLifecycle()
    val overlays by vm.overlays.collectAsStateWithLifecycle()
    val toast by vm.toast.collectAsStateWithLifecycle()

    QuasarTheme(dark = settings.darkMode, pure = settings.pureMode) {
        LifecycleEventEffect(Lifecycle.Event.ON_START) { vm.onAppStart() }
        BackHandler(enabled = overlays.isNotEmpty()) { vm.pop() }
        BackHandler(enabled = overlays.isEmpty() && tab != Tab.Home) { vm.selectTab(Tab.Home) }

        val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            vm.onPermissionResult()
        }
        val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) vm.addFolder(uri)
        }
        var showRationale by remember { mutableStateOf(false) }
        var actionsVideoId by remember { mutableStateOf<String?>(null) }

        val accessActions = remember(vm) {
            AccessActions(
                request = { showRationale = true },
                addFolder = { folderPicker.launch(null) },
                rescan = { vm.rescan() },
            )
        }
        val videoActions = remember(vm) {
            VideoActions(
                play = { vm.push(Overlay.Player(it.id)) },
                edit = { vm.push(Overlay.Edit(it.id)) },
                toggleFavorite = { vm.toggleFavorite(it) },
                more = { actionsVideoId = it.id },
            )
        }

        val homeListState = rememberLazyListState()
        val libraryGridState = rememberLazyGridState()
        val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val tabPadding = PaddingValues(top = topInset, bottom = bottomInset + 112.dp)

        val overlayProgress by animateFloatAsState(
            targetValue = if (overlays.isNotEmpty()) 1f else 0f,
            animationSpec = tween(Motion.SheetInMs, easing = Motion.Emphasized),
            label = "overlayProgress",
        )

        QuasarBackground {
            Box(Modifier.fillMaxSize()) {
                // Base: los tres apartados. Al abrir una hoja se encogen y atenúan, como en iOS.
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val s = 1f - 0.10f * overlayProgress
                            scaleX = s
                            scaleY = s
                            alpha = 1f - 0.55f * overlayProgress
                            clip = overlayProgress > 0.01f
                            shape = RoundedCornerShape((38 * overlayProgress).dp)
                        }
                ) {
                    TabHost(selected = tab) { current ->
                        when (current) {
                            Tab.Home -> HomeScreen(
                                videos = videos, loaded = loaded, scanning = scanning, access = access,
                                hasFolders = folders.isNotEmpty(), listState = homeListState,
                                contentPadding = tabPadding, actions = videoActions, accessActions = accessActions,
                            )
                            Tab.Shorts -> ShortsScreen(
                                shorts = shorts, libraryEmpty = videos.isEmpty(), access = access,
                                active = tab == Tab.Shorts && overlays.isEmpty(),
                                contentPadding = tabPadding, actions = videoActions, accessActions = accessActions,
                            )
                            Tab.Library -> LibraryScreen(
                                videos = videos, loaded = loaded, scanning = scanning, access = access,
                                hasFolders = folders.isNotEmpty(), gridState = libraryGridState,
                                contentPadding = tabPadding, actions = videoActions, accessActions = accessActions,
                            )
                        }
                    }
                }

                // Barra flotante + Ajustes: se hunden al abrir una hoja.
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp)
                        .graphicsLayer {
                            translationY = overlayProgress * 260.dp.toPx()
                            alpha = 1f - overlayProgress
                        },
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FloatingNavBar(selected = tab, onSelect = vm::selectTab)
                    SettingsFab(onClick = { vm.push(Overlay.Settings) })
                }

                // Zona atenuada: tocar fuera de la hoja la cierra.
                if (overlays.isNotEmpty() && overlays.last() !is Overlay.Player) {
                    Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { vm.pop() } })
                }

                OverlayHost(top = overlays.lastOrNull()) { overlay ->
                    when (overlay) {
                        Overlay.Settings -> SettingsScreen(
                            settings = settings,
                            folderCount = folders.size,
                            versionName = BuildConfig.VERSION_NAME,
                            versionCode = BuildConfig.VERSION_CODE,
                            onClose = vm::pop,
                            onDarkMode = vm::setDarkMode,
                            onPureMode = vm::setPureMode,
                            onClearLibrary = vm::clearLibrary,
                            onOpenFolders = { vm.push(Overlay.Folders) },
                        )
                        Overlay.Folders -> FoldersScreen(
                            folders = folders,
                            onBack = vm::pop,
                            onAdd = accessActions.addFolder,
                            onRemove = vm::removeFolder,
                        )
                        is Overlay.Player -> {
                            val video = videos.firstOrNull { it.id == overlay.videoId }
                            if (video != null) {
                                PlayerScreen(
                                    video = video,
                                    onClose = vm::pop,
                                    onSavePosition = { pos, dur -> vm.savePlayback(video.id, pos, dur) },
                                )
                            }
                        }
                        is Overlay.Edit -> {
                            val video = videos.firstOrNull { it.id == overlay.videoId }
                            if (video != null) {
                                EditVideoScreen(
                                    video = video,
                                    onClose = vm::pop,
                                    onSave = { edit -> vm.saveMeta(video, edit); vm.pop() },
                                    onReset = { vm.resetMeta(video); vm.pop() },
                                    importImage = vm::importImage,
                                )
                            }
                        }
                    }
                }

                QuasarToast(
                    message = toast,
                    modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 12.dp),
                )
            }
        }

        if (showRationale) {
            val activity = context.findActivity()
            val blocked = settings.permissionRequested && access == MediaAccess.Denied && activity != null &&
                !androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(activity, MediaPermissions.primaryPermission())
            PermissionRationale(
                blocked = blocked,
                onContinue = {
                    showRationale = false
                    if (blocked) {
                        MediaPermissions.openAppSettings(context)
                    } else {
                        vm.markPermissionRequested()
                        permissionLauncher.launch(MediaPermissions.required())
                    }
                },
                onPickFolder = { showRationale = false; folderPicker.launch(null) },
                onDismiss = { showRationale = false },
            )
        }

        val actionsVideo: Video? = actionsVideoId?.let { id -> videos.firstOrNull { it.id == id } }
        if (actionsVideo != null) {
            VideoActionsDialog(
                video = actionsVideo,
                actions = videoActions,
                onDismiss = { actionsVideoId = null },
            )
        }
    }
}

/** Explicación propia antes del permiso del sistema. */
@Composable
private fun PermissionRationale(blocked: Boolean, onContinue: () -> Unit, onPickFolder: () -> Unit, onDismiss: () -> Unit) {
    QuasarDialog(onDismiss = onDismiss) {
        QText("Analizar contenido multimedia", style = QType.title)
        QText(
            "QuasarYV necesita acceder a los vídeos que selecciones o autorices para construir tu biblioteca local. " +
                "Todo se queda en tu dispositivo: no se sube ni se comparte nada.",
            color = Q.colors.textSecondary,
            modifier = Modifier.padding(top = 10.dp),
        )
        QText(
            "Puedes dar acceso a todos tus vídeos, solo a los que elijas (Android 14 o superior) o, sin ningún permiso, " +
                "autorizar una carpeta concreta.",
            color = Q.colors.textSecondary,
            modifier = Modifier.padding(top = 10.dp),
        )
        if (blocked) {
            QText(
                "El sistema ya no muestra el diálogo. Abre los ajustes de la app y permite el acceso a vídeos.",
                color = Q.colors.accentAlt,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
        GlassButton(
            text = if (blocked) "Abrir ajustes de la app" else "Continuar",
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
            primary = true,
        )
        GlassButton("Elegir una carpeta", onPickFolder, Modifier.fillMaxWidth().padding(top = 10.dp))
        GlassButton("Ahora no", onDismiss, Modifier.fillMaxWidth().padding(top = 10.dp))
    }
}

private val TabEasing get() = Motion.Smooth

/**
 * Cambio de apartado en 3D: la pantalla saliente gira y se aleja hacia un lado mientras la
 * entrante gira desde el otro, con escala, desvanecido y desplazamiento claramente visibles.
 */
@Composable
private fun TabHost(selected: Tab, content: @Composable (Tab) -> Unit) {
    val transition = updateTransition(targetState = selected, label = "tabs")
    Box(Modifier.fillMaxSize()) {
        Tab.entries.forEach { tab ->
            key(tab) {
                val position by transition.animateFloat(
                    transitionSpec = { tween(durationMillis = Motion.TabDurationMs, easing = TabEasing) },
                    label = "tabPosition",
                ) { target -> (tab.ordinal - target.ordinal).toFloat().coerceIn(-1f, 1f) }
                val visible = tab == transition.currentState || tab == transition.targetState
                if (visible) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val p = position
                                val a = abs(p)
                                translationX = p * size.width * 0.55f
                                rotationY = p * Motion.TabTilt
                                cameraDistance = 18f * density
                                transformOrigin = TransformOrigin(if (p > 0f) 0f else 1f, 0.5f)
                                val s = 1f - 0.18f * a
                                scaleX = s
                                scaleY = s
                                alpha = (1f - 1.3f * a).coerceIn(0f, 1f)
                            }
                    ) { content(tab) }
                }
            }
        }
    }
}

/** Hojas y subpantallas: entran desde abajo (o de lado) con escala y desvanecido. */
@Composable
private fun OverlayHost(top: Overlay?, content: @Composable (Overlay) -> Unit) {
    AnimatedContent(
        targetState = top,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = { overlayTransition() },
        label = "overlays",
    ) { overlay ->
        if (overlay != null) content(overlay) else Box(Modifier)
    }
}

private fun AnimatedContentTransitionScope<Overlay?>.overlayTransition(): ContentTransform {
    val fromDepth = initialState.depth()
    val toDepth = targetState.depth()
    val noResize = SizeTransform(clip = false) { _, _ -> snap() }
    return when {
        fromDepth == 0 -> {
            (slideInVertically(tween(Motion.SheetInMs, easing = Motion.Emphasized)) { it } +
                fadeIn(tween(320)) + scaleIn(tween(Motion.SheetInMs, easing = Motion.Emphasized), initialScale = 0.92f))
                .togetherWith(fadeOut(tween(1)))
        }
        toDepth == 0 -> {
            fadeIn(tween(1)).togetherWith(
                slideOutVertically(tween(Motion.SheetOutMs, easing = Motion.Emphasized)) { it } +
                    fadeOut(tween(Motion.SheetOutMs, delayMillis = 80)) +
                    scaleOut(tween(Motion.SheetOutMs), targetScale = 0.94f)
            ).apply { targetContentZIndex = -1f }
        }
        toDepth > fromDepth -> {
            (slideInHorizontally(tween(Motion.SheetInMs - 60, easing = Motion.Emphasized)) { it } + fadeIn(tween(300)))
                .togetherWith(
                    slideOutHorizontally(tween(Motion.SheetInMs - 60, easing = Motion.Emphasized)) { -it / 3 } +
                        fadeOut(tween(300)) + scaleOut(tween(Motion.SheetInMs - 60), targetScale = 0.9f)
                ).apply { targetContentZIndex = 1f }
        }
        toDepth < fromDepth -> {
            (slideInHorizontally(tween(Motion.SheetOutMs, easing = Motion.Emphasized)) { -it / 3 } +
                fadeIn(tween(300)) + scaleIn(tween(Motion.SheetOutMs), initialScale = 0.9f))
                .togetherWith(
                    slideOutHorizontally(tween(Motion.SheetOutMs, easing = Motion.Emphasized)) { it } + fadeOut(tween(260))
                ).apply { targetContentZIndex = -1f }
        }
        else -> fadeIn(tween(300)).togetherWith(fadeOut(tween(200)))
    }.using(noResize)
}
