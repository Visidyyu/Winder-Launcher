package com.biasense.app.ui.icons

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource

/**
 * One UI Icons (`io.github.oneuiproject:icons`, ресурсы `dev.oneuiproject.oneui.R`) —
 * Samsung One UI / themed-стиль (близко к визуалу тематических пакетов вроде OneYou).
 */
@Composable
fun OuiIcon(
    @DrawableRes resId: Int,
    modifier: Modifier = Modifier,
    tint: Color,
    contentDescription: String? = null
) {
    Icon(
        painter = painterResource(resId),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}
