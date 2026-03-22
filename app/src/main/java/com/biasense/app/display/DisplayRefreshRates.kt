package com.biasense.app.display

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import kotlin.math.roundToInt

object DisplayRefreshRates {

    /** Доступные целевые FPS (60 / 90 / 120) с учётом режимов дисплея. */
    fun supportedFpsTiers(context: Context): Set<Int> {
        val display = getDisplay(context) ?: return setOf(60)
        val rates = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            display.supportedModes.map { it.refreshRate.roundToInt() }.distinct()
        } else {
            listOf(60)
        }.filter { it >= 30 }
        val max = rates.maxOrNull() ?: 60
        val tiers = mutableSetOf<Int>()
        tiers.add(60)
        if (max >= 89) tiers.add(90)
        if (max >= 119) tiers.add(120)
        return tiers
    }

    private fun getDisplay(context: Context): Display? {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        return dm.getDisplay(Display.DEFAULT_DISPLAY)
    }
}
