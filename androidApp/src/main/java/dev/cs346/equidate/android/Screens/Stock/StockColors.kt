package dev.cs346.equidate.android.Screens.Stock

import androidx.compose.ui.graphics.Color

private val GainColor = Color(0xFF16A34A)
private val LossColor = Color(0xFFDC2626)
private val FlatColor = Color(0xFF6B7280)

fun priceChangeColor(value: Double): Color = when {
    value > 0 -> GainColor
    value < 0 -> LossColor
    else -> FlatColor
}
