package com.quasaryv.app.ui

import android.app.Application
import android.net.Uri
import android.provider.MediaStore
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quasaryv.app.QuasarApp
import com.quasaryv.app.data.library.FolderAccess
import com.quasaryv.app.data.model.MetaEdit
import com.quasaryv.app.data.model.Video
import com.quasaryv.app.data.prefs.UserSettings
import com.quasaryv.app.permissions.MediaAccess
import com.quasaryv.app.permissions.MediaPermissions
import com.quasaryv.app.ui.components.Tab
import com.quasaryv.app.ui.navigation.Overlay
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@OptIn(FlowPreview::class)
class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as QuasarApp).container
    private val settingsRepo = container.settingsRepository
    private val library = container.libraryRepository
    private val folderRepo = container.folderRepository
    private val imageStore = container.imageStore

    // Se lee una vez de forma síncrona para no mostrar un tema equivocado en el primer fotograma.
    val settings: StateFlow<UserSettings> = settingsRepo.settings.stateIn(
        viewModelScope, SharingStarted.Eagerly, runBlocking { settingsRepo.settings.first() },
    )

    private val _videos = MutableStateFlow<List<Video>>(emptyList())
    val videos: StateFlow<List<Video>> = _videos
    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded
    val shorts: StateFlow<List<Video>> =
        _videos.map { list -> list.filter { it.isShort } }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _scanning = MutableStateFlow(false)
    val scanning: StateFlow<Boolean> = _scanning
    private val _access = MutableStateFlow(MediaPermissions.current(app))
    val access: StateFlow<MediaAccess> = _access
    val folders: StateFlow<List<FolderAccess>> = folderRepo.folders

    private val _tab = MutableStateFlow(Tab.Home)
    val tab: StateFlow<Tab> = _tab
    private val _overlays = MutableStateFlow<List<Overlay>>(emptyList())
    val overlays: StateFlow<List<Overlay>> = _overlays
    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast

    private val refreshMutex = Mutex()
    private var toastJob: Job? = null

    init {
        viewModelScope.launch {
            library.videos.collect {
                _videos.value = it
                _loaded.value = true
            }
        }
        viewModelScope.launch { mediaStoreChanges().debounce(1500).collect { refresh(auto = true) } }
        refresh(auto = true)
    }

    // ── Navegación ────────────────────────────────────────────────────────────
    fun selectTab(tab: Tab) { _tab.value = tab }
    fun push(overlay: Overlay) { if (_overlays.value.lastOrNull() != overlay) _overlays.value = _overlays.value + overlay }
    fun pop() { _overlays.value = _overlays.value.dropLast(1) }

    // ── Biblioteca ────────────────────────────────────────────────────────────
    fun onAppStart() {
        _access.value = MediaPermissions.current(getApplication())
        folderRepo.reload()
        refresh(auto = true)
    }

    fun onPermissionResult() {
        _access.value = MediaPermissions.current(getApplication())
        if (_access.value != MediaAccess.Denied) rescan()
    }

    fun markPermissionRequested() {
        viewModelScope.launch { settingsRepo.setPermissionRequested(true) }
    }

    /** Reconstruye la biblioteca a petición del usuario (también tras «Borrar Biblioteca»). */
    fun rescan() {
        viewModelScope.launch { settingsRepo.setLibraryCleared(false) }
        refresh(auto = false)
    }

    private fun refresh(auto: Boolean) {
        viewModelScope.launch {
            if (auto && settings.value.libraryCleared) return@launch
            refreshMutex.withLock {
                _scanning.value = true
                try {
                    val access = MediaPermissions.current(getApplication())
                    _access.value = access
                    library.refresh(
                        includeMediaStore = access != MediaAccess.Denied,
                        trees = folderRepo.folders.value.map { it.uri },
                    )
                } catch (_: Exception) {
                    // Un fallo de análisis no debe tumbar la app: el índice anterior se conserva.
                } finally {
                    _scanning.value = false
                }
            }
        }
    }

    fun addFolder(uri: Uri) {
        if (folderRepo.add(uri)) {
            showToast("Carpeta añadida")
            rescan()
        } else {
            showToast("No se pudo guardar el acceso a la carpeta")
        }
    }

    fun removeFolder(folder: FolderAccess) {
        folderRepo.remove(folder.uri)
        showToast("Acceso quitado. Tus archivos no se han tocado")
        refresh(auto = false)
    }

    fun clearLibrary(alsoPersonalization: Boolean) {
        viewModelScope.launch {
            val covers = if (alsoPersonalization) library.allMeta() else emptyList()
            library.clear(alsoPersonalization)
            covers.forEach {
                imageStore.delete(it.coverVertical)
                imageStore.delete(it.coverHorizontal)
                imageStore.delete(it.creatorImage)
            }
            settingsRepo.setLibraryCleared(true)
            showToast("Biblioteca borrada")
        }
    }

    // ── Vídeos ────────────────────────────────────────────────────────────────
    fun toggleFavorite(video: Video) {
        viewModelScope.launch { library.toggleFavorite(video.id) }
    }

    fun saveMeta(video: Video, edit: MetaEdit) {
        viewModelScope.launch {
            if (video.coverVertical != edit.coverVertical) imageStore.delete(video.coverVertical)
            if (video.coverHorizontal != edit.coverHorizontal) imageStore.delete(video.coverHorizontal)
            if (video.creatorImage != edit.creatorImage) imageStore.delete(video.creatorImage)
            library.saveMeta(video.id, edit)
            showToast("Cambios guardados")
        }
    }

    fun resetMeta(video: Video) {
        viewModelScope.launch {
            imageStore.delete(video.coverVertical)
            imageStore.delete(video.coverHorizontal)
            imageStore.delete(video.creatorImage)
            library.resetMeta(video.id)
            showToast("Información original restaurada")
        }
    }

    suspend fun importImage(uri: Uri): String? = imageStore.importImage(uri)

    fun savePlayback(videoId: String, positionMs: Long, durationMs: Long) {
        val finished = durationMs > 0 && durationMs - positionMs < 3_000
        viewModelScope.launch { library.savePlayback(videoId, if (finished) 0L else positionMs.coerceAtLeast(0L)) }
    }

    // ── Ajustes ───────────────────────────────────────────────────────────────
    fun setDarkMode(value: Boolean) { viewModelScope.launch { settingsRepo.setDarkMode(value) } }
    fun setPureMode(value: Boolean) { viewModelScope.launch { settingsRepo.setPureMode(value) } }

    fun showToast(message: String) {
        toastJob?.cancel()
        _toast.value = message
        toastJob = viewModelScope.launch {
            delay(2600)
            _toast.value = null
        }
    }

    /** Emite cuando cambia el contenido de vídeo del dispositivo (se añade o elimina un archivo). */
    private fun mediaStoreChanges(): Flow<Unit> = callbackFlow {
        val resolver = getApplication<Application>().contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { trySend(Unit) }
        }
        resolver.registerContentObserver(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true, observer)
        awaitClose { resolver.unregisterContentObserver(observer) }
    }
}
