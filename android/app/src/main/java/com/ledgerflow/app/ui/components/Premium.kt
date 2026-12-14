package com.ledgerflow.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ledgerflow.app.ui.theme.EmeraldDark
import com.ledgerflow.app.ui.theme.EmeraldPrimary
import com.ledgerflow.app.ui.theme.EmeraldSoft
import com.ledgerflow.app.ui.theme.LedgerThemeColors
import com.ledgerflow.app.ui.theme.MutedSlate
import com.ledgerflow.app.ui.theme.OnEmerald
import com.ledgerflow.app.ui.theme.SlateInk
import com.ledgerflow.app.ui.theme.SlateTint
import com.ledgerflow.app.ui.theme.SurfaceCard

/*
 * The premium layer of the design system: pieces every screen reaches for so they all look of one family.
 * Round icon buttons, pill chips and tabs, the hero card, quick actions and the bottom bar.
 */

/** A 44dp round button on the card colour, used for the menu, back and header actions. */
@Composable
fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = SlateInk,
    container: Color = SurfaceCard,
) {
    val shape = CircleShape
    Surface(
        onClick = onClick,
        modifier = modifier.size(44.dp).softShadow(shape, elevation = 6.dp),
        shape = shape,
        color = container,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(22.dp))
        }
    }
}

/**
 * The app's filter chip: a pill, filled deep green when chosen and a soft tint when not, with no outline.
 * It keeps Material's parameters so every screen can use it unchanged; [colors], [border] and [shape] are
 * accepted for compatibility and replaced by the house style.
 */
@Composable
fun FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    @Suppress("UNUSED_PARAMETER") shape: Shape? = null,
    @Suppress("UNUSED_PARAMETER") colors: SelectableChipColors? = null,
    @Suppress("UNUSED_PARAMETER") elevation: Any? = null,
    @Suppress("UNUSED_PARAMETER") border: Any? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    androidx.compose.material3.FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        modifier = modifier.heightIn(min = 36.dp),
        enabled = enabled,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = SlateTint,
            labelColor = SlateInk,
            iconColor = MutedSlate,
            selectedContainerColor = EmeraldPrimary,
            selectedLabelColor = OnEmerald,
            selectedLeadingIconColor = OnEmerald,
            selectedTrailingIconColor = OnEmerald,
        ),
        border = null,
        interactionSource = interactionSource,
    )
}

/**
 * Pill tabs on a soft track, the selected one raised on the card colour. Scrolls sideways when the labels
 * do not fit.
 */
@Composable
fun PillTabs(
    titles: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = titles.size > 3,
) {
    val track = Modifier
        .clip(CircleShape)
        .background(SlateTint)
        .padding(4.dp)
    Row(
        modifier = if (scrollable) {
            modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).then(track)
        } else {
            modifier.fillMaxWidth().then(track)
        },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        titles.forEachIndexed { index, title ->
            val active = index == selected
            val bg by animateColorAsState(if (active) SurfaceCard else Color.Transparent, label = "tab")
            Box(
                modifier = (if (scrollable) Modifier else Modifier.weight(1f))
                    .heightIn(min = 40.dp)
                    .then(if (active) Modifier.softShadow(CircleShape, elevation = 4.dp) else Modifier)
                    .clip(CircleShape)
                    .background(bg)
                    .selectable(selected = active, role = Role.Tab, onClick = { onSelect(index) })
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    title,
                    fontSize = 14.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) SlateInk else MutedSlate,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * The deep green gradient card that leads a screen, with two soft circles for depth. Text on it should be
 * white or [HeroText] colours.
 */
@Composable
fun HeroCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LedgerThemeColors
    val shape = RoundedCornerShape(26.dp)
    val brush = remember(palette) { Brush.linearGradient(listOf(palette.heroStart, palette.heroEnd), start = Offset.Zero, end = Offset.Infinite) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(shape, elevation = 18.dp)
            .clip(shape)
            .background(brush)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        HeroGlow()
        Column(modifier = Modifier.padding(20.dp), content = content)
    }
}

@Composable
private fun BoxScope.HeroGlow() {
    Canvas(modifier = Modifier.matchParentSize()) {
        drawCircle(Color.White.copy(alpha = 0.07f), radius = size.height * 0.75f, center = Offset(size.width * 1.02f, -size.height * 0.05f))
        drawCircle(Color.White.copy(alpha = 0.05f), radius = size.height * 0.55f, center = Offset(size.width * 0.82f, size.height * 1.05f))
    }
}

object HeroText {
    val primary = Color.White
    val secondary = Color.White.copy(alpha = 0.74f)
    val chip = Color.White.copy(alpha = 0.14f)
}

/**
 * A money figure set the premium way: the whole part large and bold, the paise smaller and lighter.
 * Masked or non-numeric text is shown as it is.
 */
@Composable
fun MoneyDisplay(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 34.sp,
) {
    val cut = text.lastIndexOf('.')
    val hasPaise = cut > 0 && cut >= text.length - 3 && text.substring(cut + 1).all { it.isDigit() }
    // Large figures shrink to fit the line instead of being cut off.
    var size by androidx.compose.runtime.remember(text, fontSize) { androidx.compose.runtime.mutableStateOf(fontSize) }
    val shown = buildAnnotatedString {
        if (hasPaise) {
            append(text.substring(0, cut))
            withStyle(SpanStyle(fontSize = size * 0.55f, fontWeight = FontWeight.SemiBold, color = color.copy(alpha = 0.72f))) {
                append(text.substring(cut))
            }
        } else {
            append(text)
        }
    }
    Text(
        shown,
        modifier = modifier,
        color = color,
        fontSize = size,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.8).sp,
        maxLines = 1,
        softWrap = false,
        style = com.ledgerflow.app.ui.theme.TabularStyle,
        onTextLayout = { layout ->
            if (layout.hasVisualOverflow && size.value > 16f) size = (size.value * 0.9f).sp
        },
    )
}

/** A round tinted icon with a short label under it; a row of these sits under a hero card. */
@Composable
fun QuickAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = EmeraldDark,
    container: Color = EmeraldSoft,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(52.dp).softShadow(CircleShape, elevation = 6.dp).clip(CircleShape).background(container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlateInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** A small stat on a soft tile: icon in a circle, label, then the value. */
@Composable
fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    valueColor: Color = SlateInk,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(accent.copy(alpha = if (LedgerThemeColors.isDark) 0.14f else 0.08f))
            .padding(12.dp),
    ) {
        Box(
            modifier = Modifier.size(30.dp).clip(CircleShape).background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(label, fontSize = 12.sp, color = MutedSlate, maxLines = 1, overflow = TextOverflow.Ellipsis)
        FitText(value, style = com.ledgerflow.app.ui.theme.TabularStyle, fontSize = 16.sp, color = valueColor, modifier = Modifier.fillMaxWidth())
    }
}

/** One destination in [BottomNavBar]. */
data class BottomNavItem(val route: String, val label: String, val icon: ImageVector, val selectedIcon: ImageVector = icon)

/**
 * The bottom bar: two destinations, a raised round add button in the middle, two more destinations.
 * It sits on the card colour with rounded top corners and a soft shadow.
 */
@Composable
fun BottomNavBar(
    items: List<BottomNavItem>,
    currentRoute: String?,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit,
    addLabel: String,
) {
    val shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    val half = items.size / 2
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp).softShadow(shape, elevation = 20.dp),
            shape = shape,
            color = SurfaceCard,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().height(68.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.take(half).forEach { BottomNavEntry(it, it.route == currentRoute, Modifier.weight(1f)) { onSelect(it.route) } }
                Spacer(Modifier.weight(1f))
                items.drop(half).forEach { BottomNavEntry(it, it.route == currentRoute, Modifier.weight(1f)) { onSelect(it.route) } }
            }
        }
        val fabShape = CircleShape
        Surface(
            onClick = onAdd,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(60.dp)
                .softShadow(fabShape, elevation = 14.dp)
                .semantics { contentDescription = addLabel },
            shape = fabShape,
            color = EmeraldPrimary,
        ) {
            val dark = LedgerThemeColors.isDark
            val fill = if (dark) {
                Modifier.fillMaxSize()
            } else {
                Modifier.fillMaxSize().background(Brush.linearGradient(listOf(LedgerThemeColors.heroEnd, LedgerThemeColors.heroStart)))
            }
            Box(modifier = fill, contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = if (dark) OnEmerald else Color.White, modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
private fun BottomNavEntry(item: BottomNavItem, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val color by animateColorAsState(if (selected) EmeraldPrimary else MutedSlate, label = "nav")
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (selected) EmeraldSoft else Color.Transparent)
                .padding(horizontal = 14.dp, vertical = 3.dp),
        ) {
            Icon(if (selected) item.selectedIcon else item.icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(3.dp))
        Text(
            item.label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** A thin rounded progress bar on a soft track. */
@Composable
fun SoftProgress(ratio: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(SlateTint),
    ) {
        val r = ratio.coerceIn(0f, 1f)
        if (r > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(r)
                    .height(height)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}
