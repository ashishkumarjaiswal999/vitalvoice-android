package com.vitalvoice.app.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Represents a single module card displayed on the Dashboard.
 *
 * @param id          Unique identifier for the module
 * @param title       Display name shown on the card
 * @param description Short subtitle shown under the title
 * @param icon        Material icon for visual identity
 * @param route       Navigation route string (matches Screen.kt)
 * @param cardColor   Unique background color for the card
 * @param iconColor   Tint color for the icon
 * @param tag         Optional badge text (e.g. "Emergency", "New")
 */
data class ModuleItem(
    val id          : Int,
    val title       : String,
    val description : String,
    val icon        : ImageVector,
    val route       : String,
    val cardColor   : Color,
    val iconColor   : Color,
    val tag         : String? = null
)
