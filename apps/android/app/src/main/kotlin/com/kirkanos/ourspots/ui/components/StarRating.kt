package com.kirkanos.ourspots.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.ui.theme.OurSpotsTheme

/** Spiegelt .stars/.star--on/.star--off in styles.css: 5 Sterne, 1-5 gefuellt, Rest umrandet. */
@Composable
fun StarRating(rating: Int?, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 16.dp) {
    val filled = rating?.coerceIn(0, 5) ?: 0
    val gold = OurSpotsTheme.extraColors.starGold
    val off = LocalContentColor.current.copy(alpha = 0.3f)
    Row(modifier = modifier) {
        repeat(5) { index ->
            val isOn = index < filled
            Icon(
                imageVector = if (isOn) OurSpotsIcons.StarFilled else OurSpotsIcons.StarOutline,
                contentDescription = null,
                tint = if (isOn) gold else off,
                modifier = Modifier.size(size),
            )
        }
    }
}

/** Dieselbe Darstellung, aber antippbar – fuer die Bewertung beim Erfassen/Bearbeiten. */
@Composable
fun StarRatingInput(rating: Int?, onRatingChange: (Int?) -> Unit, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 28.dp) {
    val filled = rating?.coerceIn(0, 5) ?: 0
    val gold = OurSpotsTheme.extraColors.starGold
    val off = LocalContentColor.current.copy(alpha = 0.3f)
    Row(modifier = modifier) {
        repeat(5) { index ->
            val value = index + 1
            val isOn = index < filled
            IconButton(onClick = { onRatingChange(if (rating == value) null else value) }) {
                Icon(
                    imageVector = if (isOn) OurSpotsIcons.StarFilled else OurSpotsIcons.StarOutline,
                    contentDescription = "$value von 5 Sternen",
                    tint = if (isOn) gold else off,
                    modifier = Modifier.size(size),
                )
            }
        }
    }
}
