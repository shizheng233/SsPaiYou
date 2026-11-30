package com.shihcheeng.sspaiyou.ui.screen.detail

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun ArticleBanner(
    modifier: Modifier = Modifier,
    model: Any?,
    newFace: Boolean = false,
    contentDescription: String? = null
) {
    AsyncImage(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                MaterialTheme.shapes.extraExtraLarge
                    .copy(
                        topStart = CornerSize(0.dp),
                        topEnd = CornerSize(0.dp),
                        bottomEnd = if (newFace) MaterialTheme.shapes.extraExtraLarge.bottomEnd else CornerSize(0.dp),
                        bottomStart = if (newFace) MaterialTheme.shapes.extraExtraLarge.bottomStart else CornerSize(0.dp)
                    )
            )
            .aspectRatio(4f / 3f)
            .then(modifier),
        model = model,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        placeholder = ColorPainter(MaterialTheme.colorScheme.secondaryContainer)
    )
}

@Preview
@Composable
fun ArticleBannerPreivew() {
    ArticleBanner(
        model = null,
        newFace = true
    )
}