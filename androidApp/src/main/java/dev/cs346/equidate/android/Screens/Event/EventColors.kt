package dev.cs346.equidate.android.Screens.Event

import androidx.compose.ui.graphics.Color
import dev.cs346.equidate.model.EventType

private val CompanyBadgeColor = Color(0xFFF97316)
private val PersonalBadgeColor = Color(0xFF2563EB)

fun EventType.badgeColor(): Color = when (this) {
    EventType.Company -> CompanyBadgeColor
    EventType.Personal -> PersonalBadgeColor
}
