package com.quasaryv.app.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quasaryv.app.data.library.FolderAccess
import com.quasaryv.app.data.prefs.UserSettings
import com.quasaryv.app.ui.components.GlassButton
import com.quasaryv.app.ui.components.GlassIconButton
import com.quasaryv.app.ui.components.GlassRow
import com.quasaryv.app.ui.components.GlassSection
import com.quasaryv.app.ui.components.GlassSegmented
import com.quasaryv.app.ui.components.GlassSwitch
import com.quasaryv.app.ui.components.QIcon
import com.quasaryv.app.ui.components.QText
import com.quasaryv.app.ui.components.QuasarDialog
import com.quasaryv.app.ui.components.QuasarIcons
import com.quasaryv.app.ui.components.SheetScaffold
import com.quasaryv.app.ui.components.glass
import com.quasaryv.app.ui.theme.Q
import com.quasaryv.app.ui.theme.QType

@Composable
fun SettingsScreen(
    settings: UserSettings,
    folderCount: Int,
    versionName: String,
    versionCode: Int,
    onClose: () -> Unit,
    onDarkMode: (Boolean) -> Unit,
    onPureMode: (Boolean) -> Unit,
    onClearLibrary: (Boolean) -> Unit,
    onOpenFolders: () -> Unit,
) {
    var confirmClear by remember { mutableStateOf(false) }

    SheetScaffold(title = "Ajustes", onClose = onClose) {
        GlassSection("Biblioteca") {
            GlassRow(
                title = "Borrar Biblioteca",
                subtitle = "Elimina el catálogo de vídeos de QuasarYV",
                icon = QuasarIcons.Delete,
                onClick = { confirmClear = true },
            )
            GlassRow(
                title = "Acceso a Carpetas",
                subtitle = if (folderCount == 0) "Ninguna carpeta autorizada" else "$folderCount carpeta(s) autorizada(s)",
                icon = QuasarIcons.Folder,
                onClick = onOpenFolders,
                trailing = { QIcon(QuasarIcons.Chevron, tint = Q.colors.textSecondary) },
            )
        }

        GlassSection("Apariencia") {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                QText("Modo de la aplicación", style = QType.bodyStrong)
                Spacer(Modifier.height(10.dp))
                GlassSegmented(
                    options = listOf("Día", "Noche"),
                    selectedIndex = if (settings.darkMode) 1 else 0,
                    onSelect = { onDarkMode(it == 1) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            GlassRow(
                title = "Modo Puro",
                subtitle = if (settings.darkMode) "Fondo en negro puro, sin degradados" else "Fondo en blanco puro, sin degradados",
                onClick = { onPureMode(!settings.pureMode) },
                trailing = { GlassSwitch(settings.pureMode, onPureMode) },
            )
        }

        GlassSection("Información") {
            GlassRow(title = "Aplicación", subtitle = "QuasarYV · Quasar: Your Videos")
            GlassRow(title = "Versión instalada", subtitle = "$versionName (compilación $versionCode)")
            GlassRow(
                title = "Sobre el proyecto",
                subtitle = "Reproductor de vídeos locales para Android. Esta primera etapa funciona sin conexión; " +
                    "el contenido online y el autocompletado desde un enlace están previstos para más adelante.",
            )
        }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmClear) {
        ClearLibraryDialog(
            onDismiss = { confirmClear = false },
            onConfirm = { alsoPersonalization ->
                confirmClear = false
                onClearLibrary(alsoPersonalization)
            },
        )
    }
}

@Composable
private fun ClearLibraryDialog(onDismiss: () -> Unit, onConfirm: (Boolean) -> Unit) {
    var alsoPersonalization by remember { mutableStateOf(false) }
    QuasarDialog(onDismiss = onDismiss) {
        QText("¿Borrar la biblioteca?", style = QType.title)
        Spacer(Modifier.height(10.dp))
        QText("Se borrará:", style = QType.bodyStrong)
        QText("• El catálogo e índice de vídeos de QuasarYV (miniaturas detectadas, duraciones y datos del archivo).", color = Q.colors.textSecondary)
        Spacer(Modifier.height(8.dp))
        QText("No se borrará:", style = QType.bodyStrong)
        QText("• Ningún archivo de tu teléfono.", color = Q.colors.textSecondary)
        QText("• Las carpetas autorizadas.", color = Q.colors.textSecondary)
        QText("• Tus personalizaciones, favoritos y progreso, salvo que lo marques abajo.", color = Q.colors.textSecondary)
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp), elevation = 4.dp).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QText("Borrar también mis personalizaciones", style = QType.caption, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            GlassSwitch(alsoPersonalization, { alsoPersonalization = it })
        }
        QText(
            "Después podrás reconstruir la biblioteca con «Analizar de nuevo».",
            style = QType.caption, color = Q.colors.textTertiary, modifier = Modifier.padding(top = 10.dp),
        )
        Spacer(Modifier.height(18.dp))
        GlassButton("Borrar biblioteca", { onConfirm(alsoPersonalization) }, Modifier.fillMaxWidth(), icon = QuasarIcons.Delete, primary = true)
        Spacer(Modifier.height(10.dp))
        GlassButton("Cancelar", onDismiss, Modifier.fillMaxWidth())
    }
}

@Composable
fun FoldersScreen(
    folders: List<FolderAccess>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onRemove: (FolderAccess) -> Unit,
) {
    SheetScaffold(title = "Acceso a Carpetas", onClose = onBack) {
        QText(
            "QuasarYV solo lee las carpetas que autorices aquí. Quitar una carpeta no borra ningún archivo; solo retira el acceso y sus vídeos salen de la biblioteca.",
            style = QType.caption, color = Q.colors.textSecondary,
        )
        GlassButton("Añadir carpeta", onAdd, Modifier.fillMaxWidth(), icon = QuasarIcons.Add, primary = true)
        if (folders.isEmpty()) {
            QText("Todavía no has autorizado ninguna carpeta.", color = Q.colors.textTertiary)
        } else {
            GlassSection("Carpetas autorizadas") {
                folders.forEach { folder ->
                    GlassRow(
                        title = folder.name,
                        subtitle = folder.path,
                        icon = QuasarIcons.Folder,
                        trailing = { GlassIconButton(QuasarIcons.Close, { onRemove(folder) }, size = 40.dp, description = "Quitar carpeta") },
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
