package com.biasense.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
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
import com.biasense.app.ui.theme.AccentViolet
import com.biasense.app.ui.icons.OuiIcon
import com.biasense.app.ui.text.ScrambleText
import dev.oneuiproject.oneui.R as OuiR

/**
 * Плавающая нижняя навигация с U-вырезом под центральную FAB (как в iOS / banking apps).
 * Референс: белый «остров», мягкая тень, активный пункт — чёрный, неактивный — серый #9E9E9E.
 */
@Composable
fun FloatingNotchNavBar(
    activeTab: String,
    onSelect: (String) -> Unit,
    isDark: Boolean,
    navSelected: Color,
    navUnselected: Color,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val corner = 38.dp
    val notchHalf = 54.dp
    val notchDepth = 26.dp
    val navShape = remember(corner, notchHalf, notchDepth, density) {
        floatingIslandNotchShape(
            cornerPx = with(density) { corner.toPx() },
            notchHalfPx = with(density) { notchHalf.toPx() },
            notchDepthPx = with(density) { notchDepth.toPx() }
        )
    }

    val barHeight = 72.dp
    val fabSize = 68.dp
    val fabIconSize = 32.dp
    val stackHeight = 102.dp
    val barFill = if (isDark) Color(0xFF151515) else Color(0xFFFFFFFF)
    val barBorder = if (isDark) Color(0xFF2A2A2A) else Color(0xFFF0F0F0)
    val homeIndicator = if (isDark) Color(0xFF4A4A4A) else Color(0xFFE0E0E0)

    val activeTint = if (isDark) navSelected else Color(0xFF000000)
    val inactiveTint = if (isDark) navUnselected else Color(0xFFA0A0A0)

    Box(
        modifier
            .fillMaxWidth()
            .height(stackHeight)
            .navigationBarsPadding()
            .padding(horizontal = 26.dp, vertical = 8.dp)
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
                    ambientColor = Color.Black.copy(alpha = 0.14f),
                    spotColor = Color.Black.copy(alpha = 0.22f)
                ),
            shape = navShape,
            color = barFill,
            border = BorderStroke(1.dp, barBorder.copy(alpha = if (isDark) 0.5f else 0.85f)),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp
        ) {
            Box(Modifier.fillMaxSize()) {
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 10.dp),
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
                            activeColor = activeTint,
                            inactiveColor = inactiveTint
                        )
                        NotchNavItem(
                            selected = activeTab == "calibration",
                            icon = OuiR.drawable.ic_oui_motion,
                            labelRes = R.string.nav_calibration,
                            onClick = { onSelect("calibration") },
                            activeColor = activeTint,
                            inactiveColor = inactiveTint
                        )
                    }
                    Spacer(Modifier.width(fabSize + 6.dp))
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
                            activeColor = activeTint,
                            inactiveColor = inactiveTint
                        )
                        NotchNavItem(
                            selected = activeTab == "network",
                            icon = OuiR.drawable.ic_oui_wifi,
                            labelRes = R.string.nav_network,
                            onClick = { onSelect("network") },
                            activeColor = activeTint,
                            inactiveColor = inactiveTint
                        )
                    }
                }
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 5.dp)
                        .width(128.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(homeIndicator.copy(alpha = 0.9f))
                )
            }
        }

        val homeSelected = activeTab == "home"
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-20).dp)
                .size(fabSize)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onSelect("home") }
                ),
            shape = CircleShape,
            color = AccentViolet,
            shadowElevation = 14.dp,
            tonalElevation = 0.dp,
            border = if (homeSelected) {
                BorderStroke(2.5.dp, Color.White.copy(alpha = 0.92f))
            } else {
                null
            }
        ) {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                OuiIcon(
                    OuiR.drawable.ic_oui_home,
                    modifier = Modifier.size(fabIconSize),
                    tint = Color.White
                )
            }
        }
    }
}

/**
 * Верхняя грань с плавным U-вырезом: две cubic вместо одной quadratic — мягче, ближе к референсу.
 */
private fun floatingIslandNotchShape(
    cornerPx: Float,
    notchHalfPx: Float,
    notchDepthPx: Float
): Shape = object : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val c = cornerPx.coerceIn(0f, minOf(w, h) * 0.5f)
        val cx = w / 2f
        val leftN = (cx - notchHalfPx).coerceAtLeast(c)
        val rightN = (cx + notchHalfPx).coerceAtMost(w - c)
        val path = Path().apply {
            moveTo(c, h)
            lineTo(w - c, h)
            quadraticBezierTo(w, h, w, h - c)
            lineTo(w, c)
            quadraticBezierTo(w, 0f, w - c, 0f)
            if (rightN > leftN) {
                lineTo(rightN, 0f)
                val g1 = (rightN - cx).coerceAtLeast(1f)
                val g2 = (cx - leftN).coerceAtLeast(1f)
                cubicTo(
                    rightN - g1 * 0.45f,
                    0f,
                    cx + g1 * 0.55f,
                    notchDepthPx,
                    cx,
                    notchDepthPx
                )
                cubicTo(
                    cx - g2 * 0.55f,
                    notchDepthPx,
                    leftN + g2 * 0.45f,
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
        label = "nav_item"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = tween(220),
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
                .size(30.dp)
                .scale(scale),
            tint = color
        )
        Spacer(Modifier.height(4.dp))
        ScrambleText(
            text = stringResource(labelRes),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Black else FontWeight.Medium,
            letterSpacing = 0.2.sp,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
