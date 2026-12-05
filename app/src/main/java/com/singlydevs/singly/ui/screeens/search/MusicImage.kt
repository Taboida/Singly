package com.singlydevs.singly.ui.screeens.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.singlydevs.singly.R

@Composable
fun MusicImage(
    imageUrl: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageRequest = remember(imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .size(160) // Жестко ограничиваем размер декодируемого изображения (в пикселях)
            .crossfade(false) // Отключаем crossfade для плавного скролла в списках
            .build()
    }

    AsyncImage(
        model = imageRequest,
        contentDescription = null,
        placeholder = painterResource(R.drawable.nota),
        error = painterResource(R.drawable.error),
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}
