package com.biasense.app.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biasense.app.R
import com.biasense.app.data.Profile
import com.biasense.app.ui.AppViewModel
import com.biasense.app.ui.icons.OuiIcon
import com.biasense.app.ui.text.ScrambleText
import com.biasense.app.ui.theme.AccentViolet
import dev.oneuiproject.oneui.R as OuiR
import kotlin.math.hypot
import kotlin.math.min

@Composable
fun CalibrationTab(
    profile: Profile,
    vm: AppViewModel,
    onBg: Color,
    muted: Color,
    card: Color,
    onShowMessage: (String) -> Unit
) {
    val ctx = LocalContext.current
    var ax by remember { mutableFloatStateOf(0f) }
    var ay by remember { mutableFloatStateOf(0f) }
    var hasAccel by remember { mutableStateOf(false) }

    DisposableEffect(ctx) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        if (sm == null) {
            hasAccel = false
            onDispose { }
        } else {
            val sensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (sensor == null) {
                hasAccel = false
                onDispose { }
            } else {
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(e: SensorEvent?) {
                        if (e == null || e.sensor.type != Sensor.TYPE_ACCELEROMETER) return
                        val a = 0.18f
                        ax = ax * (1 - a) + e.values[0] * a
                        ay = ay * (1 - a) + e.values[1] * a
                    }

                    override fun onAccuracyChanged(s: Sensor?, accuracy: Int) {}
                }
                val registered = try {
                    sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
                } catch (_: Exception) {
                    false
                }
                if (registered) {
                    hasAccel = true
                    onDispose {
                        try {
                            sm.unregisterListener(listener)
                        } catch (_: Exception) {
                        }
                    }
                } else {
                    hasAccel = false
                    onDispose { }
                }
            }
        }
    }

    val bx = profile.sensorBiasX
    val by = profile.sensorBiasY
    val dx = ax - bx
    val dy = ay - by
    val scale = 28f
    val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat()
    val ok = dist < 0.55f

    val ringStroke = if (onBg.luminance() > 0.5f) Color(0xFFE0E0E0) else Color(0xFF3A3A3A)
    val isLightUi = onBg.luminance() < 0.5f

    Column(Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                OuiIcon(OuiR.drawable.ic_oui_motion, modifier = Modifier.size(26.dp), tint = onBg)
            }
            ScrambleText(
                stringResource(R.string.calibration_title),
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = onBg
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OuiIcon(
                OuiR.drawable.ic_oui_device,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp),
                tint = muted
            )
            ScrambleText(
                stringResource(R.string.calibration_intro),
                color = muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(16.dp))
        if (!hasAccel) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OuiIcon(OuiR.drawable.ic_oui_error, modifier = Modifier.size(18.dp), tint = muted)
                ScrambleText(stringResource(R.string.calibration_no_sensor), color = muted, fontSize = 14.sp)
            }
        } else {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = card,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(168.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val canvasSize = 152.dp
                        Canvas(Modifier.size(canvasSize)) {
                            val r = min(size.width, size.height) * 0.42f
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            drawCircle(
                                color = ringStroke.copy(alpha = 0.35f),
                                radius = r,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = ringStroke,
                                radius = r,
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.dp.toPx())
                            )
                            val ox = (dx * scale).coerceIn(-r + 14f, r - 14f)
                            val oy = (dy * scale).coerceIn(-r + 14f, r - 14f)
                            val dot = if (ok) AccentViolet else AccentViolet.copy(alpha = 0.45f)
                            drawCircle(
                                color = dot,
                                radius = 9.dp.toPx(),
                                center = Offset(cx + ox, cy + oy)
                            )
                        }
                    }
                }
            }
            val status = when {
                ok -> stringResource(R.string.calibration_status_ok)
                dist < 1.4f -> stringResource(R.string.calibration_status_mid)
                else -> stringResource(R.string.calibration_status_bad)
            }
            Spacer(Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                OuiIcon(
                    OuiR.drawable.ic_oui_checkbox_checked,
                    modifier = Modifier.size(18.dp),
                    tint = if (ok) AccentViolet else muted
                )
                ScrambleText(
                    status,
                    color = onBg,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            ScrambleText(
                stringResource(R.string.calibration_hint),
                color = muted,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                modifier = Modifier.padding(top = 10.dp, start = 4.dp, end = 4.dp)
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    vm.saveSensorCalibration(ax, ay)
                    onShowMessage(ctx.getString(R.string.calibration_saved))
                },
                enabled = ok,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentViolet,
                    contentColor = Color.White,
                    disabledContainerColor = if (isLightUi) Color(0xFFE5E7EB) else Color(0xFF2A2A2A),
                    disabledContentColor = if (isLightUi) Color(0xFF9CA3AF) else Color(0xFF6B7280)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OuiIcon(OuiR.drawable.ic_oui_save, modifier = Modifier.size(18.dp), tint = Color.White)
                    ScrambleText(stringResource(R.string.calibration_save), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun Color.luminance(): Float {
    return 0.2126f * red + 0.7152f * green + 0.0722f * blue
}
