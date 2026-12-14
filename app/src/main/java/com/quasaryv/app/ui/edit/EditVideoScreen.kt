package com.quasaryv.app.ui.edit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.quasaryv.app.data.model.MetaEdit
import com.quasaryv.app.data.model.Video
import com.quasaryv.app.data.model.VideoCategories
import com.quasaryv.app.ui.components.GlassButton
import com.quasaryv.app.ui.components.GlassChip
import com.quasaryv.app.ui.components.GlassTextField
import com.quasaryv.app.ui.components.QIcon
import com.quasaryv.app.ui.components.QText
import com.quasaryv.app.ui.components.QuasarIcons
import com.quasaryv.app.ui.components.SheetScaffold
import com.quasaryv.app.ui.components.glass
import com.quasaryv.app.ui.theme.Q
import com.quasaryv.app.ui.theme.QType
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditVideoScreen(
    video: Video,
    onClose: () -> Unit,
    onSave: (MetaEdit) -> Unit,
    onReset: () -> Unit,
    importImage: suspend (Uri) -> String?,
) {
    var title by rememberSaveable(video.id) { mutableStateOf(video.title) }
    var creator by rememberSaveable(video.id) { mutableStateOf(video.creator) }
    var description by rememberSaveable(video.id) { mutableStateOf(video.description.orEmpty()) }
    var category by rememberSaveable(video.id) { mutableStateOf(video.category) }
    var coverVertical by rememberSaveable(video.id) { mutableStateOf(video.coverVertical) }
    var coverHorizontal by rememberSaveable(video.id) { mutableStateOf(video.coverHorizontal) }
    var creatorImage by rememberSaveable(video.id) { mutableStateOf(video.creatorImage) }

    val scope = rememberCoroutineScope()
    fun picker(onResult: (String) -> Unit) = { uri: Uri? ->
        if (uri != null) scope.launch { importImage(uri)?.let(onResult) }
        Unit
    }
    val pickVertical = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), picker { coverVertical = it })
    val pickHorizontal = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), picker { coverHorizontal = it })
    val pickCreator = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), picker { creatorImage = it })
    val imageOnly = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)

    SheetScaffold(title = "Editar información", onClose = onClose, modifier = Modifier.imePadding()) {
        Field("Título") { GlassTextField(title, { title = it }, "Título del vídeo", Modifier.fillMaxWidth()) }
        Field("Canal o creador") { GlassTextField(creator, { creator = it }, "Nombre del canal", Modifier.fillMaxWidth()) }

        Field("Imagen del canal o creador") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ImagePreview(creatorImage, Modifier.size(72.dp).clip(CircleShape))
                Spacer(Modifier.width(14.dp))
                ImageButtons(
                    onPick = { pickCreator.launch(imageOnly) },
                    onClear = { creatorImage = null },
                    hasImage = creatorImage != null,
                )
            }
        }

        Field("Categoría o género") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                VideoCategories.forEach { name ->
                    GlassChip(name, category == name, { category = if (category == name) null else name })
                }
            }
        }

        Field("Descripción") {
            GlassTextField(description, { description = it }, "Cuéntanos de qué va", Modifier.fillMaxWidth(), singleLine = false, minLines = 4)
        }

        Field("Portada vertical (Shorts y Biblioteca)") {
            Row(verticalAlignment = Alignment.Bottom) {
                ImagePreview(coverVertical, Modifier.width(110.dp).aspectRatio(3f / 4f).clip(RoundedCornerShape(18.dp)))
                Spacer(Modifier.width(14.dp))
                ImageButtons({ pickVertical.launch(imageOnly) }, { coverVertical = null }, coverVertical != null)
            }
        }
        Field("Portada horizontal (Inicio)") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ImagePreview(coverHorizontal, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(22.dp)))
                ImageButtons({ pickHorizontal.launch(imageOnly) }, { coverHorizontal = null }, coverHorizontal != null)
            }
        }

        GlassButton(
            text = "Guardar cambios",
            onClick = {
                onSave(
                    MetaEdit(
                        title = title.takeIf { it.trim() != video.defaultTitle },
                        creator = creator.takeIf { it.trim() != video.folderName },
                        creatorImage = creatorImage,
                        category = category,
                        description = description,
                        coverVertical = coverVertical,
                        coverHorizontal = coverHorizontal,
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            icon = QuasarIcons.Check,
            primary = true,
        )
        GlassButton("Restablecer información original", onReset, Modifier.fillMaxWidth())
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun Field(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        QText(label, style = QType.label, color = Q.colors.textSecondary, modifier = Modifier.padding(start = 6.dp))
        content()
    }
}

@Composable
private fun ImagePreview(model: String?, modifier: Modifier) {
    Box(modifier.glass(RoundedCornerShape(18.dp), elevation = 4.dp), contentAlignment = Alignment.Center) {
        if (model != null) {
            AsyncImage(model = model, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            QIcon(QuasarIcons.Image, tint = Q.colors.textTertiary, size = 30.dp)
        }
    }
}

@Composable
private fun ImageButtons(onPick: () -> Unit, onClear: () -> Unit, hasImage: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassButton(if (hasImage) "Cambiar imagen" else "Elegir imagen", onPick, icon = QuasarIcons.Image)
        if (hasImage) GlassButton("Quitar", onClear)
    }
}
