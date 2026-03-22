package com.biasense.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biasense.app.R
import com.biasense.app.ui.icons.OuiIcon
import com.biasense.app.ui.text.ScrambleText
import dev.oneuiproject.oneui.R as OuiR
import kotlin.math.min

/**
 * Плавающая нижняя навигация с U-образным вырезом под центральную FAB (как в iOS / banking apps).
 * Светлая тема: белая панель, активный таб — чёрный, неактивный — ~#9E9E9E.
 */
@Composable
fun FloatingNotchNavigationBar(
    activeTab: String,
    onSelect: (String) -> Unit,
    isDark: Boolean,
    navSelected: Color,
    navUnselected: Color,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val corner = 36.dp
    val notchHalf = 46.dp
    val notchDepth = 22.dp
    val navShape = remember(corner, notchHalf, notchDepth, density) {
        floatingNotchBarShape(
            cornerPx = with(density) { corner.toPx() },
            notchHalfPx = with(density) { notchHalf.toPx() },
            notchDepthPx = with(density) { notchDepth.toPx() }
        )
    }

    val barHeight = 62.dp
    val fabSize = 58.dp
    val stackHeight = 88.dp

    val barFill = if (isDark) Color(0xFF151515) else Color(0xFFFFFFFF)
    val barBorder = if (isDark) Color(0xFF2A2A2A) else Color(0xFFE8E8E8)
    val homeIndicator = if (isDark) Color(0xFF4A4A4A) else Color(0xFFD4D4D4)

    // Референс: неактивные иконки серые #9E9E9E (светлая тема)
    val inactive = if (isDark) navUnselected else Color(0xFF9E9E9E)
    val active = if (isDark) navSelected else Color(0xFF000000)

    Box(
        modifier
            .fillMaxWidth()
            .height(stackHeight)
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(barHeight)
                .shadow(
                    elevation = 26.dp,
                    shape = navShape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.10f),
                    spotColor = Color.Black.copy(alpha = 0.16f)
                ),
            shape = navShape,
            color = barFill,
            border = BorderStroke(1.dp, barBorder.copy(alpha = if (isDark) 0.35f else 0.65f)),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp
        ) {
            Box(Modifier.fillMaxSize()) {
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NotchNavItem(
                            selected = activeTab == "settings",
                            icon = OuiR.drawable.ic_oui_settings,
                            labelRes = R.string.nav_settings,
                            onClick = { onSelect("settings") },
                            activeColor = active,
                            inactiveColor = inactive
                        )
                        NotchNavItem(
                            selected = activeTab == "calibration",
                            icon = OuiR.drawable.ic_oui_motion,
                            labelRes = R.string.nav_calibration,
                            onClick = { onSelect("calibration") },
                            activeColor = active,
                            inactiveColor = inactive
                        )
                    }
                    Spacer(Modifier.width(72.dp))
                    Row(
                        Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NotchNavItem(
                            selected = activeTab == "profile",
                            icon = OuiR.drawable.ic_oui_contact,
                            labelRes = R.string.nav_profile,
                            onClick = { onSelect("profile") },
                            activeColor = active,
                            inactiveColor = inactive
                        )
                        NotchNavItem(
                            selected = activeTab == "network",
                            icon = OuiR.drawable.ic_oui_wifi,
                            labelRes = R.string.nav_network,
                            onClick = { onSelect("network") },
                            activeColor = active,
                            inactiveColor = inactive
                        )
                    }
                }
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 7.dp)
                        .width(34.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(homeIndicator.copy(alpha = 0.85f))
                )
            }
        }

        val homeSelected = activeTab == "home"
        val fabScale by animateFloatAsState(
            targetValue = if (homeSelected) 1.04f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
            label = "fab_scale"
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-14).dp)
                .size(fabSize)
                .scale(fabScale)
                .shadow(
                    elevation = 18.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.18f),
                    spotColor = Color.Black.copy(alpha = 0.24f)
                )
                .clip(CircleShape)
                .background(Color(0xFF000000))
                .border(
                    width = if (homeSelected) 2.5.dp else 0.dp,
                    color = if (homeSelected) Color.White.copy(alpha = 0.92f) else Color.Transparent,
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onSelect("home") }
                ),
            contentAlignment = Alignment.Center
        ) {
            OuiIcon(
                OuiR.drawable.ic_oui_home,
                modifier = Modifier.size(27.dp),
                tint = Color.White
            )
        }
    }
}

@Composable
private fun NotchNavItem(
    selected: Boolean,
    icon: Int,
    labelRes: Int,
    onClick: () -> Unit,
    activeColor: Color,
    inactiveColor: Color
) {
    val color by animateColorAsState(
        targetValue = if (selected) activeColor else inactiveColor,
        animationSpec = tween(220),
        label = "nav_item_color"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = tween(200),
        label = "nav_icon_scale"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        OuiIcon(
            icon,
            modifier = Modifier
                .size(25.dp)
                .scale(iconScale),
            tint = color
        )
        Spacer(Modifier.height(3.dp))
        ScrambleText(
            text = stringResource(labelRes),
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            letterSpacing = 0.2.sp
        )
    }
}

/**
 * Верхняя грань с плавным U-вырезом (два сегмента кубики Безье вместо одной квадратики).
 */
private fun floatingNotchBarShape(
    cornerPx: Float,
    notchHalfPx: Float,
    notchDepthPx: Float
): Shape = object : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val c = cornerPx.coerceIn(0f, min(w, h) * 0.5f)
        val cx = w / 2f
        val path = Path().apply {
            moveTo(c, h)
            lineTo(w - c, h)
            quadraticBezierTo(w, h, w, h - c)
            lineTo(w, c)
            quadraticBezierTo(w, 0f, w - c, 0f)
            val leftN = (cx - notchHalfPx).coerceAtLeast(c)
            val rightN = (cx + notchHalfPx).coerceAtMost(w - c)
            if (rightN > leftN) {
                lineTo(rightN, 0f)
                val midY = notchDepthPx
                // Правая половина вогнутости
                cubicTo(
                    rightN - (rightN - cx) * 0.28f,
                    0f,
                    cx + (rightN - cx) * 0.42f,
                    midY * 0.92f,
                    cx,
                    midY
                )
                // Левая половина вогнутости
                cubicTo(
                    cx - (cx - leftN) * 0.42f,
                    midY * 0.92f,
                    leftN + (cx - leftN) * 0.28f,
                    0f,
                    leftN,
                    0f
                )
            }
            lineTo(c, 0f)
            quadraticBezierTo(0f, 0f, 0f, c)
            lineTo(0f, h - c)
            quadraticBezierTo(0f, h, c, h)
            close()
        }
        return Outline.Generic(path)
    }
}
