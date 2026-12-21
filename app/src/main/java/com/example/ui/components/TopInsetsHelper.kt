package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Calculates safe top padding for Edge-to-Edge with transparent status bar.
 * Ensures top UI controls (headers, back buttons, titles, coins counters)
 * clear the status bar icons and any camera cutout cleanly.
 */
@Composable
fun getTopSafePadding(basePadding: Dp = 12.dp): Dp {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val cutoutTop = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
    val systemTop = maxOf(statusBarTop, cutoutTop)
    return if (systemTop > 0.dp) {
        systemTop + basePadding
    } else {
        maxOf(cutoutTop + 16.dp, 44.dp + basePadding)
    }
}
