package com.ledgerflow.app.ui.screens

import com.ledgerflow.app.ui.components.HeroCard
import com.ledgerflow.app.ui.components.HeroText
import com.ledgerflow.app.ui.components.MoneyDisplay
import com.ledgerflow.app.ui.components.softShadow
import com.ledgerflow.app.ui.components.categoryIcon
import com.ledgerflow.app.ui.theme.SurfaceCard
import com.ledgerflow.app.ui.theme.SlateTint
import com.ledgerflow.app.ui.theme.EmeraldSoft
import com.ledgerflow.app.ui.theme.EmeraldDark
import com.ledgerflow.app.ui.theme.SlateInk
import com.ledgerflow.app.ui.theme.RoseOutflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material.icons.outlined.NorthEast
import kotlin.math.roundToInt
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ledgerflow.app.data.local.AccountEntity
import com.ledgerflow.app.domain.AccountTypeCatalog
import com.ledgerflow.app.domain.MoneyFormatter
import com.ledgerflow.app.i18n.tr
import com.ledgerflow.app.ui.components.CategoryIconBadge
import com.ledgerflow.app.ui.components.CleanCard
import com.ledgerflow.app.ui.components.FitText
import com.ledgerflow.app.ui.theme.BorderSubtle
import com.ledgerflow.app.ui.theme.EmeraldPrimary
import com.ledgerflow.app.ui.theme.LedgerThemeColors
import com.ledgerflow.app.ui.theme.MutedSlate
import com.ledgerflow.app.ui.theme.TabularStyle
import kotlin.math.abs

/** Which side of the books an account is on, for its colour and wording. Pure, so it can be tested. */
internal fun isDebtAccount(account: AccountEntity): Boolean =
    AccountTypeCatalog.showsAsOwed(account.accountType, account.balanceMinor) ||
        (AccountTypeCatalog.isLiability(account.accountType) && account.balanceMinor <= 0L)

/** The dots shown under the carousel: at most [MAX_DOTS], sliding with the current page when there are more accounts. */
internal fun dotWindow(pageCount: Int, current: Int): IntRange {
    if (pageCount <= MAX_DOTS) return 0 until pageCount
    val start = (current - MAX_DOTS / 2).coerceIn(0, pageCount - MAX_DOTS)
    return start until start + MAX_DOTS
}

private const val MAX_DOTS = 7

/**
 * Three accounts in view at a time, each its own small card; swipe sideways for the rest. The last tile adds
 * an account. The user's order decides which accounts come first. With more than three tiles a sliver of the
 * next one shows, so the swipe is discoverable.
 */
@Composable
internal fun AccountCarousel(
    accounts: List<AccountEntity>,
    masked: Boolean,
    onOpenAccount: (AccountEntity) -> Unit,
    onManageAccounts: () -> Unit,
    onAddAccount: () -> Unit,
    onSwapAccounts: (String, String) -> Unit = { _, _ -> },
) {
    // Accounts load a moment after the first frame. A fresh state then keeps the row on the first account;
    // the old one would stay anchored to the "Add account" tile that was alone on screen.
    val listState = key(accounts.isEmpty()) { rememberLazyListState() }
    val gap = 8.dp
    val density = androidx.compose.ui.platform.LocalDensity.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    // Press and hold a card, then drag it onto another to swap their places.
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragDx by remember { mutableFloatStateOf(0f) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val tiles = accounts.size + 1
            val visible = if (tiles > ACCOUNTS_PER_VIEW) ACCOUNTS_PER_VIEW + 0.2f else ACCOUNTS_PER_VIEW.toFloat()
            val cardWidth = (maxWidth - gap * (ACCOUNTS_PER_VIEW - 1)) / visible
            val stepPx = with(density) { (cardWidth + gap).toPx() }
            val fromIndex = accounts.indexOfFirst { it.id == draggingId }
            val targetIndex = if (fromIndex < 0) -1 else (fromIndex + (dragDx / stepPx).roundToInt()).coerceIn(0, accounts.lastIndex)
            LazyRow(
                state = listState,
                flingBehavior = rememberSnapFlingBehavior(listState),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                itemsIndexed(accounts, key = { _, account -> account.id }) { index, account ->
                    AccountCard(
                        account = account,
                        masked = masked,
                        position = index + 1,
                        total = accounts.size,
                        width = cardWidth,
                        onClick = { onOpenAccount(account) },
                        lifted = draggingId == account.id,
                        liftOffsetX = if (draggingId == account.id) dragDx else 0f,
                        dropTarget = fromIndex >= 0 && index == targetIndex && index != fromIndex,
                        onDragStart = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            draggingId = account.id
                            dragDx = 0f
                        },
                        onDrag = { dragDx += it },
                        onDragEnd = {
                            val from = accounts.indexOfFirst { it.id == draggingId }
                            val to = targetIndex
                            if (from >= 0 && to >= 0 && to != from) onSwapAccounts(accounts[from].id, accounts[to].id)
                            draggingId = null
                            dragDx = 0f
                        },
                    )
                }
                item(key = "add_account") { AddAccountTile(cardWidth, onAddAccount) }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (accounts.size > ACCOUNTS_PER_VIEW) {
                val first = listState.firstVisibleItemIndex.coerceIn(0, accounts.lastIndex)
                val groups = (accounts.size + ACCOUNTS_PER_VIEW - 1) / ACCOUNTS_PER_VIEW
                val current = (first / ACCOUNTS_PER_VIEW).coerceIn(0, groups - 1)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    dotWindow(groups, current).forEach { index ->
                        val active = index == current
                        Box(
                            modifier = Modifier
                                .size(if (active) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) EmeraldPrimary else MutedSlate.copy(alpha = 0.35f)),
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    tr("%d–%d of %d", first + 1, (first + ACCOUNTS_PER_VIEW).coerceAtMost(accounts.size), accounts.size),
                    fontSize = 12.sp,
                    color = MutedSlate,
                )
            } else {
                Text(tr("%d accounts", accounts.size), fontSize = 12.sp, color = MutedSlate)
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onManageAccounts) { Text(tr("Manage accounts"), fontSize = 13.sp) }
        }
    }
}

private const val ACCOUNTS_PER_VIEW = 3

@Composable
private fun AddAccountTile(width: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(width)
            .height(CARD_HEIGHT)
            .clip(RoundedCornerShape(20.dp))
            .background(EmeraldSoft.copy(alpha = 0.6f))
            .clickable(onClickLabel = tr("Add account"), onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(CircleShape).background(SurfaceCard),
            contentAlignment = Alignment.Center,
        ) {
            Text("+", fontSize = 22.sp, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(tr("Add account"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = EmeraldDark, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

private val CARD_HEIGHT = 132.dp

@Composable
private fun AccountCard(
    account: AccountEntity,
    masked: Boolean,
    position: Int,
    total: Int,
    width: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    lifted: Boolean = false,
    liftOffsetX: Float = 0f,
    dropTarget: Boolean = false,
    onDragStart: () -> Unit = {},
    onDrag: (Float) -> Unit = {},
    onDragEnd: () -> Unit = {},
) {
    val debt = isDebtAccount(account)
    // Assets carry a green icon, debts a rose one and a rose amount, so they read apart before any text is read.
    val accent = if (debt) RoseOutflow else EmeraldPrimary
    val ink = SlateInk
    val soft = MutedSlate
    val cardShape = RoundedCornerShape(20.dp)
    val type = AccountTypeCatalog.normalize(account.accountType)
    val owed = AccountTypeCatalog.showsAsOwed(type, account.balanceMinor)
    val shown = MoneyFormatter.formatMinor(
        if (owed) abs(account.balanceMinor) else account.balanceMinor, account.currency, masked = masked,
    )
    val typeLabel = AccountTypeCatalog.displayLabel(account.accountType)
    val description = buildString {
        append(account.name).append(", ").append(typeLabel).append(", ")
        append(if (owed) tr("Owed %s", shown) else shown)
        append(". ").append(tr("%d of %d", position, total))
    }
    Box(
        modifier = Modifier
            .width(width)
            .height(CARD_HEIGHT)
            .zIndex(if (lifted) 1f else 0f)
            .graphicsLayer {
                translationX = liftOffsetX
                val scale = if (lifted) 1.06f else 1f
                scaleX = scale
                scaleY = scale
                alpha = if (lifted) 0.92f else 1f
            }
            .softShadow(cardShape, elevation = 8.dp)
            .clip(cardShape)
            .background(SurfaceCard)
            .then(if (dropTarget) Modifier.border(2.dp, EmeraldPrimary, cardShape) else Modifier)
            .clickable(onClickLabel = tr("Open account details"), onClick = onClick)
            .pointerInput(account.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { onDragStart() },
                    onDrag = { change, amount ->
                        change.consume()
                        onDrag(amount.x)
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragEnd,
                )
            }
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(12.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(34.dp).clip(CircleShape).background(accent.copy(alpha = if (LedgerThemeColors.isDark) 0.2f else 0.1f)),
                    contentAlignment = Alignment.Center,
                ) {
                    androidx.compose.material3.Icon(
                        categoryIcon(AccountTypeCatalog.iconKey(account.accountType)),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(account.currency.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = soft)
            }
            Column {
                Text(
                    account.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ink,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (owed) tr("%s • owed", typeLabel) else typeLabel,
                    fontSize = 10.sp, color = soft, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                FitText(shown, style = TabularStyle, fontSize = 17.sp, color = if (debt) RoseOutflow else ink, modifier = Modifier.fillMaxWidth(), minFontSize = 9.sp)
            }
        }
    }
}

/**
 * Net worth as the hero of Home: the deep green card with the total large, what you hold and what you owe
 * underneath. It carries no trend because none is recorded.
 */
@Composable
internal fun NetWorthOverview(
    netWorth: String,
    assets: String,
    debt: String,
    assetsMinor: Long,
    debtMinor: Long,
    footnote: String?,
    fxNote: String?,
    onClick: () -> Unit,
    masked: Boolean = false,
    onToggleMasked: (() -> Unit)? = null,
) {
    HeroCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Net worth"), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = HeroText.secondary, modifier = Modifier.weight(1f))
            if (onToggleMasked != null) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(HeroText.chip)
                        .clickable(onClickLabel = if (masked) tr("Show amounts") else tr("Hide amounts"), onClick = onToggleMasked),
                    contentAlignment = Alignment.Center,
                ) {
                    androidx.compose.material3.Icon(
                        if (masked) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (masked) tr("Show amounts") else tr("Hide amounts"),
                        tint = HeroText.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        MoneyDisplay(netWorth, HeroText.primary, fontSize = 36.sp)
        Spacer(Modifier.height(16.dp))
        // How much of what you hold is owed: drawn from the two real totals, nothing estimated.
        val total = (assetsMinor + debtMinor).coerceAtLeast(1L)
        val assetShare = (assetsMinor.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(if (debtMinor > 0L) Color(0xFFFF9AAA).copy(alpha = 0.75f) else HeroText.chip),
        ) {
            if (assetShare > 0f) {
                Box(Modifier.fillMaxWidth(assetShare).height(6.dp).clip(CircleShape).background(Color(0xFF9BF0C6)))
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HeroFigure(tr("Total assets"), assets, Icons.Outlined.SouthWest, Modifier.weight(1f))
            HeroFigure(tr("Total liabilities"), debt, Icons.Outlined.NorthEast, Modifier.weight(1f))
        }
        footnote?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, fontSize = 12.sp, color = HeroText.secondary)
        }
        fxNote?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, fontSize = 11.sp, color = HeroText.secondary)
        }
    }
}

@Composable
private fun HeroFigure(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Row(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(HeroText.chip).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Icon(icon, contentDescription = null, tint = HeroText.primary, modifier = Modifier.size(15.dp))
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, fontSize = 11.sp, color = HeroText.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            FitText(value, style = TabularStyle, fontSize = 15.sp, color = HeroText.primary, modifier = Modifier.fillMaxWidth())
        }
    }
}

/** The subtle card shown when nothing waits for approval; it still opens the Pending screen. */
@Composable
internal fun PendingEmptyCard(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SlateTint)
            .clickable(onClickLabel = tr("Open pending review"), onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(EmeraldPrimary))
        Spacer(Modifier.width(10.dp))
        Text(tr("Pending review"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SlateInk)
        Spacer(Modifier.weight(1f))
        Text(tr("Nothing waiting"), fontSize = 12.sp, color = MutedSlate)
    }
}
