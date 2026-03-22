package com.biasense.app.ui.components



import androidx.annotation.DrawableRes

import androidx.compose.foundation.background

import androidx.compose.foundation.border

import androidx.compose.foundation.clickable

import androidx.compose.foundation.interaction.MutableInteractionSource

import androidx.compose.foundation.layout.Arrangement

import androidx.compose.foundation.layout.Box

import androidx.compose.foundation.layout.Row

import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.layout.size

import androidx.compose.foundation.layout.width

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.runtime.remember

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.draw.alpha

import androidx.compose.ui.draw.clip

import androidx.compose.ui.draw.shadow

import androidx.compose.ui.geometry.Offset

import androidx.compose.ui.graphics.Brush

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.graphics.Shadow

import androidx.compose.ui.text.TextStyle

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.Dp

import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.sp

import com.biasense.app.ui.icons.OuiIcon



@Composable

fun PremiumPrimaryButton(

    text: String,

    onClick: () -> Unit,

    modifier: Modifier = Modifier,

    enabled: Boolean = true,

    height: Dp = 56.dp,

    @DrawableRes leadingIconRes: Int? = null

) {

    val shape = RoundedCornerShape(14.dp)

    val brush = remember {

        Brush.verticalGradient(

            colors = listOf(

                Color.White.copy(alpha = 0.1f),

                Color(0xFF2C2F38),

                Color(0xFF121418)

            )

        )

    }

    val interaction = remember { MutableInteractionSource() }

    // Тень снаружи, без clip на том же слое — иначе при открытии клавиатуры/рекомпозиции фон может «сбрасываться».

    Box(

        modifier = modifier

            .fillMaxWidth()

            .height(height)

            .shadow(

                elevation = 6.dp,

                shape = shape,

                spotColor = Color.Black.copy(alpha = 0.22f),

                ambientColor = Color.Black.copy(alpha = 0.18f)

            ),

        contentAlignment = Alignment.Center

    ) {

        Box(

            modifier = Modifier

                .fillMaxSize()

                .clip(shape)

                .border(1.dp, Color.White.copy(alpha = 0.15f), shape)

                .background(brush)

                .alpha(if (enabled) 1f else 0.42f)

                .clickable(

                    enabled = enabled,

                    interactionSource = interaction,

                    indication = null,

                    onClick = onClick

                )

                .padding(horizontal = 36.dp),

            contentAlignment = Alignment.Center

        ) {

            Row(

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.Center

            ) {

                if (leadingIconRes != null) {

                    OuiIcon(

                        resId = leadingIconRes,

                        modifier = Modifier.size(18.dp),

                        tint = Color.White

                    )

                    Spacer(Modifier.width(10.dp))

                }

                Text(

                    text = text,

                    style = TextStyle(

                        color = Color.White,

                        fontWeight = FontWeight.SemiBold,

                        fontSize = 15.sp,

                        letterSpacing = 0.2.sp,

                        shadow = Shadow(

                            color = Color.Black.copy(alpha = 0.4f),

                            offset = Offset(0f, 4f),

                            blurRadius = 4f

                        )

                    )

                )

            }

        }

    }

}

