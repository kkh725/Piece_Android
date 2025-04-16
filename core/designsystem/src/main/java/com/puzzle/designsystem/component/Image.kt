package com.puzzle.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import com.puzzle.designsystem.R

@Composable
fun PieceImage(
    model: Any?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Inside,
) {
    AsyncImage(
        model = model ?: R.drawable.ic_profile_default,
        placeholder = painterResource(R.drawable.ic_profile_default),
        contentScale = contentScale,
        error = if (LocalInspectionMode.current) painterResource(R.drawable.ic_profile_default) else null,
        contentDescription = null,
        modifier = modifier,
    )
}
