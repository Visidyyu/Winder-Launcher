package com.biasense.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.biasense.app.R

/** Внутри приложения — векторный логотип [R.drawable.ic_logo_brand]. */
@Composable
fun BiaLogo(
    modifier: Modifier = Modifier,
    tint: Color? = null,
    contentScale: ContentScale = ContentScale.Fit
) {
    val filter = if (tint != null) ColorFilter.tint(tint) else null
    Image(
        painter = painterResource(R.drawable.ic_logo_brand),
        contentDescription = stringResource(R.string.app_name),
        modifier = modifier,
        contentScale = contentScale,
        colorFilter = filter
    )
}
