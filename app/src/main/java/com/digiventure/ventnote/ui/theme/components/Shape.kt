package com.digiventure.ventnote.ui.theme.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Standardized Material 3 shape hierarchy aligned to an 8dp grid:
 * - [extraSmall] (8dp): format toggles & micro badges
 * - [small] (12dp): chips, tonal icon boxes, secondary buttons
 * - [medium] (16dp): note cards, backup cards, FABs, primary buttons
 * - [large] (20dp): dialogs & elevated menus
 * - [extraLarge] (28dp): search capsule & top-rounded modal bottom sheets
 */
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)
