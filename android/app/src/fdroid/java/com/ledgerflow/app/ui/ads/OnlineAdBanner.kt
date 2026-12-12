package com.ledgerflow.app.ui.ads

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * F-Droid / IzzyOnDroid build: ads are fully removed for this flavour.
 * No proprietary Google ads SDK, no trackers, no ad unit. The store
 * delivers updates itself, so there is also no self-updater here.
 */
object AdMobGate {
    fun isConfiguredAdUnit(): Boolean = false
    fun offersPrivacyChoices(context: Context): Boolean = false
    fun showPrivacyChoices(context: Context) = Unit
}

@Composable
fun OnlineOnlyAdBanner(modifier: Modifier = Modifier) {
    // No-op by design in the fdroid flavour.
}
