package com.guyteichman.mageknightbuddy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guyteichman.mageknightbuddy.domain.CardColor

/** "Red"/"Green"/"Blue"/"White" - [CardColor]'s enum name, capitalized for display. */
internal val CardColor.label: String
    get() = name.lowercase().replaceFirstChar { it.uppercase() }

/**
 * The app's canonical Red/Green/Blue/White palette for [CardColor], shared by every place a card
 * color needs a swatch (the Dummy Player tab's deck/crystal icons, the Score Calculator's
 * color-coded checkboxes).
 */
internal val CardColor.swatch: Color
    get() = when (this) {
        CardColor.RED -> Color(0xFFB5423A)
        CardColor.GREEN -> Color(0xFF3E7C4A)
        CardColor.BLUE -> Color(0xFF3768A6)
        CardColor.WHITE -> Color(0xFFFBFAFF)
    }

/**
 * A small upright rounded rectangle standing in for one card of [color] - portrait like a real
 * card, so it reads differently from [ManaDieMarker]'s square (a die face) and [CrystalIcon]'s
 * diamond (a crystal). [size] is the nominal size it's drawn relative to: the marker is 0.72x that
 * wide and 1.15x that tall. White gets an outline so it doesn't vanish into a light background.
 */
@Composable
internal fun CardColorMarker(color: CardColor, size: Dp = 10.dp) {
    val shape = RoundedCornerShape(2.dp)
    Box(
        modifier = Modifier
            // wrapContentSize() lets the marker keep its own width/height (centred) even when its
            // container forces a larger fixed size on it - an InlineTextContent placeholder, for
            // example, measures its child with exactly the placeholder's size, which would
            // otherwise stretch the rectangle into whatever shape the placeholder is.
            .wrapContentSize()
            .size(width = size * 0.72f, height = size * 1.15f)
            .clip(shape)
            .background(color.swatch)
            .then(if (color == CardColor.WHITE) Modifier.border(1.dp, MaterialTheme.colorScheme.outline, shape) else Modifier),
    )
}

/**
 * The inline-text placeholder for a [CardColorMarker] drawn at `size = 12.dp` inside a sentence
 * (Dummy/Proxy Player and Volkare logs): narrower than tall to match the marker, and tall enough
 * (14sp) that the 13.8dp-tall rectangle isn't clipped. Centred on the text line like the other
 * inline glyphs.
 */
internal val CardMarkerInlinePlaceholder = Placeholder(
    width = 10.sp,
    height = 14.sp,
    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
)

/**
 * A small diamond standing in for one crystal in the Inventory, sized to fill exactly a [size] x
 * [size] box.
 * Drawn as an explicit [DiamondShape] rather than a rotated square: a rotated square's rendered
 * pixels extend past its own layout bounds (rotate() doesn't change reported layout size), which
 * left it up to whatever container this sits in (e.g. FilterChip's icon slot) whether that
 * overflow is visible or clipped - too fragile to guarantee a consistent size reliably.
 */
@Composable
internal fun CrystalIcon(color: CardColor, size: Dp = 17.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(DiamondShape)
            .background(color.swatch)
            .then(if (color == CardColor.WHITE) Modifier.border(1.dp, MaterialTheme.colorScheme.outline, DiamondShape) else Modifier),
    )
}

/** A diamond/rhombus shape filling its full bounding box - the [CrystalIcon] glyph. */
internal val DiamondShape = GenericShape { size, _ ->
    moveTo(size.width / 2f, 0f)
    lineTo(size.width, size.height / 2f)
    lineTo(size.width / 2f, size.height)
    lineTo(0f, size.height / 2f)
    close()
}
