package com.ledgerflow.app.guards

import com.ledgerflow.app.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** com.ledgerflow.app belongs to another developer on Google Play, and its old installs have their own update feed. */
class AppIdGuardTest {
    @Test
    fun theAppIdIsPennyMeres() {
        assertEquals("com.pennymere.app", BuildConfig.APPLICATION_ID.removeSuffix(".dev"))
    }

    @Test
    fun theUpdateFeedIsNotTheOneOldInstallsRead() {
        for (url in listOf(BuildConfig.UPDATE_MANIFEST_URL, BuildConfig.FALLBACK_UPDATE_MANIFEST_URL)) {
            assertTrue(url, url.endsWith("/pennymere-update.json"))
            assertFalse(url, url.contains("LedgerFlow"))
        }
    }
}
