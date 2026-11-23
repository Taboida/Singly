package com.singlydevs.singly.ui.screeens.search

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.singlydevs.singly.R

@Composable
fun MusicImage(
    imageUrl: String,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        contentDescription = "Аватар пользователя",
        placeholder = painterResource(R.drawable.nota),
        error = painterResource(R.drawable.error),
        contentScale = ContentScale.Crop,
        modifier = modifier
//            .size(72.dp)
//            .clip(CircleShape)
    ) //
}
