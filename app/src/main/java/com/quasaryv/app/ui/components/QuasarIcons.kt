package com.quasaryv.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Iconos de la app. Los básicos vienen de material-icons-core; el resto son vectores propios. */
object QuasarIcons {
    val Home: ImageVector get() = Icons.Filled.Home
    val Settings: ImageVector get() = Icons.Filled.Settings
    val Play: ImageVector get() = Icons.Filled.PlayArrow
    val Favorite: ImageVector get() = Icons.Filled.Favorite
    val FavoriteOutline: ImageVector get() = Icons.Filled.FavoriteBorder
    val Edit: ImageVector get() = Icons.Filled.Edit
    val Delete: ImageVector get() = Icons.Filled.Delete
    val Close: ImageVector get() = Icons.Filled.Close
    val Add: ImageVector get() = Icons.Filled.Add
    val Check: ImageVector get() = Icons.Filled.Check
    val Search: ImageVector get() = Icons.Filled.Search
    val Info: ImageVector get() = Icons.Filled.Info
    val Refresh: ImageVector get() = Icons.Filled.Refresh
    val Back: ImageVector get() = Icons.AutoMirrored.Filled.ArrowBack

    val Shorts: ImageVector by lazy {
        build("Shorts", "M7,3h10a3,3 0 0 1 3,3v12a3,3 0 0 1 -3,3H7a3,3 0 0 1 -3,-3V6a3,3 0 0 1 3,-3z M10,8.5v7l6,-3.5z", evenOdd = true)
    }
    val Library: ImageVector by lazy {
        build("Library", "M4,6H2v14c0,1.1 0.9,2 2,2h14v-2H4V6zM20,2H8C6.9,2 6,2.9 6,4v12c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V4C22,2.9 21.1,2 20,2zM12,14.5v-9l6,4.5L12,14.5z")
    }
    val Folder: ImageVector by lazy {
        build("Folder", "M10,4H4c-1.1,0 -1.99,0.9 -1.99,2L2,18c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V8c0,-1.1 -0.9,-2 -2,-2h-8l-2,-2z")
    }
    val Pause: ImageVector by lazy { build("Pause", "M6,19h4V5H6v14zM14,5v14h4V5h-4z") }
    val Fullscreen: ImageVector by lazy {
        build("Fullscreen", "M7,14H5v5h5v-2H7v-3zM5,10h2V7h3V5H5v5zM17,17h-3v2h5v-5h-2v3zM14,5v2h3v3h2V5h-5z")
    }
    val VolumeOn: ImageVector by lazy {
        build("VolumeOn", "M3,9v6h4l5,5V4L7,9H3zM16.5,12c0,-1.77 -1.02,-3.29 -2.5,-4.03v8.05c1.48,-0.73 2.5,-2.25 2.5,-4.02z")
    }
    val VolumeOff: ImageVector by lazy {
        build("VolumeOff", "M3,9v6h4l5,5V4L7,9H3zM15,9.5l1.4,-1.4 2.1,2.1 2.1,-2.1 1.4,1.4 -2.1,2.1 2.1,2.1 -1.4,1.4 -2.1,-2.1 -2.1,2.1 -1.4,-1.4 2.1,-2.1z")
    }
    val Brightness: ImageVector by lazy {
        build("Brightness", "M12,3a1,1 0 0 1 1,1v1a1,1 0 0 1 -2,0V4a1,1 0 0 1 1,-1zM12,18a1,1 0 0 1 1,1v1a1,1 0 0 1 -2,0v-1a1,1 0 0 1 1,-1zM3,12a1,1 0 0 1 1,-1h1a1,1 0 0 1 0,2H4a1,1 0 0 1 -1,-1zM18,12a1,1 0 0 1 1,-1h1a1,1 0 0 1 0,2h-1a1,1 0 0 1 -1,-1zM5.64,4.22a1,1 0 0 1 1.42,0l0.72,0.72a1,1 0 0 1 -1.42,1.42l-0.72,-0.72a1,1 0 0 1 0,-1.42zM16.22,14.8a1,1 0 0 1 1.42,0l0.72,0.72a1,1 0 0 1 -1.42,1.42l-0.72,-0.72a1,1 0 0 1 0,-1.42zM18.36,4.22a1,1 0 0 1 0,1.42l-0.72,0.72a1,1 0 0 1 -1.42,-1.42l0.72,-0.72a1,1 0 0 1 1.42,0zM7.78,14.8a1,1 0 0 1 0,1.42l-0.72,0.72a1,1 0 0 1 -1.42,-1.42l0.72,-0.72a1,1 0 0 1 1.42,0zM12,7a5,5 0 1 0 0,10a5,5 0 0 0 0,-10z")
    }
    val Replay10: ImageVector by lazy {
        build("Replay10", "M12,5V2L7,7l5,5V8a4,4 0 1 1 -3.87,3H6.05A6,6 0 1 0 12,5zM10,13h1v-3h-1v3zM13,13h2v-1h-1v-1h1v-1h-2v1h1v1h-1v1z")
    }
    val Forward10: ImageVector by lazy {
        build("Forward10", "M12,5V2l5,5-5,5V8a4,4 0 1 0 3.87,3h2.08A6,6 0 1 1 12,5zM10,13h1v-3h-1v3zM13,13h2v-1h-1v-1h1v-1h-2v1h1v1h-1v1z")
    }
    val Image: ImageVector by lazy {
        build("Image", "M21,19V5c0,-1.1 -0.9,-2 -2,-2H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2zM8.5,13.5l2.5,3.01L14.5,12l4.5,6H5l3.5,-4.5z")
    }
    val Chevron: ImageVector by lazy { build("Chevron", "M10,6L8.59,7.41 13.17,12l-4.58,4.59L10,18l6,-6z") }
    val Grid: ImageVector by lazy { build("Grid", "M3,3h8v8H3V3zM13,3h8v8h-8V3zM3,13h8v8H3v-8zM13,13h8v8h-8v-8z") }
    val List: ImageVector by lazy {
        build("List", "M3,13h2v-2H3v2zM3,17h2v-2H3v2zM3,9h2V7H3v2zM7,13h14v-2H7v2zM7,17h14v-2H7v2zM7,7v2h14V7H7z")
    }
    val Sort: ImageVector by lazy { build("Sort", "M3,18h6v-2H3v2zM3,6v2h18V6H3zM3,13h12v-2H3v2z") }

    private fun build(name: String, pathData: String, evenOdd: Boolean = false): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes(pathData),
            pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
            fill = SolidColor(Color.Black),
        ).build()
}
