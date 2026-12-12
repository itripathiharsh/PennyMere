# Agent Handoff — Store Push Preparation (`app-push-to-stores`)

This document is a handoff note for future agents or contributors continuing the free-store publishing push for **PennyMere** (`com.ledgerflow.app`).

---

## 1. What Was Done (and Why)

### A. F-Droid & IzzyOnDroid Compliance (`fdroid` flavour)
- **Added [LICENSE](LICENSE) (GNU GPL v3)**
  - *Why:* F-Droid and IzzyOnDroid require an OSI-approved open-source license at the repository root.
- **Added `fdroid` product flavour & isolated AdMob SDKs in [android/app/build.gradle.kts](android/app/build.gradle.kts)**
  - *Why:* F-Droid forbids proprietary binaries/SDKs (`play-services-ads`, `user-messaging-platform`), and IzzyOnDroid rejects finance/privacy apps that contain ads or ad trackers.
  - `directImplementation` and `playStoreImplementation` pull `play-services-ads` and `user-messaging-platform`; `fdroid` uses a no-op stub at [android/app/src/fdroid/java/com/ledgerflow/app/ui/ads/OnlineAdBanner.kt](android/app/src/fdroid/java/com/ledgerflow/app/ui/ads/OnlineAdBanner.kt) (moved from `src/main/...` into `src/direct/...` and `src/playStore/...`).
  - `fdroid` sets `SELF_UPDATE = false`, `ADS_ENABLED = false`, `USAGE_COUNT_ALLOWED = false`.
- **Created [android/app/src/fdroid/AndroidManifest.xml](android/app/src/fdroid/AndroidManifest.xml)**
  - *Why:* `src/main/AndroidManifest.xml` still declares `REQUEST_INSTALL_PACKAGES` (for `direct` in-app self-updates) and `com.google.android.gms.ads.APPLICATION_ID` / `DELAY_APP_MEASUREMENT_INIT` meta-data. The `fdroid` manifest removes all three with `tools:node="remove"` so store scanners and manifest checks see zero install-package permissions and zero AdMob metadata.
- **Disabled daily usage telemetry in `fdroid` ([UsageCount.kt](android/app/src/main/java/com/ledgerflow/app/usage/UsageCount.kt), [SettingsScreen.kt](android/app/src/main/java/com/ledgerflow/app/ui/screens/SettingsScreen.kt))**
  - *Why:* `UsageCount` pings Supabase (`record_app_open`) once a day by default. F-Droid flags default-on telemetry with the `Tracking` AntiFeature, and IzzyOnDroid rejects trackers in finance/privacy apps. Gating `isEnabled()`, `sendIfDue()`, and the Settings toggle behind `BuildConfig.USAGE_COUNT_ALLOWED` (`false` in `fdroid`) keeps `fdroid` 100% telemetry-free while preserving the toggle in `direct` and `playStore`.

### B. Repo Rename & Distribution Docs
- **Fixed stale `LedgerFlow` URLs in [android/app/build.gradle.kts](android/app/build.gradle.kts) and [README.md](README.md)**
  - *Why:* `UPDATE_MANIFEST_URL`, `FALLBACK_UPDATE_MANIFEST_URL`, and the README release badge still pointed to `itripathiharsh/LedgerFlow` instead of `itripathiharsh/PennyMere`.
- **Added Obtainium instructions to [README.md](README.md)**
  - *Why:* Lets users outside Google Play get automatic GitHub Release updates via Obtainium (`https://github.com/itripathiharsh/PennyMere`, App ID `com.ledgerflow.app`).

### C. Store Metadata & Assets
- **Added Fastlane metadata under `fastlane/metadata/android/`**
  - `en-US/`: `title.txt`, `short_description.txt` (63 chars), `full_description.txt`, `changelogs/25.txt`, `images/icon.png` (512x512), `images/featureGraphic.png` (1024x500, generated from `docs/assets/logo.png` + emerald theme), and 4 `images/phoneScreenshots/` (900x2000).
  - `hi-IN/`: `title.txt`, `short_description.txt` (69 chars), `full_description.txt`.
  - *Why:* F-Droid and IzzyOnDroid automatically ingest `fastlane/metadata/android/` from Git, and Xiaomi GetApps / Huawei AppGallery / APKPure use the EN+HI copy, icon, feature graphic, and screenshots.
- **Store copy & strategy docs:** [STORE-LISTINGS.md](STORE-LISTINGS.md) and [BRANDING-AND-STORES.md](BRANDING-AND-STORES.md).

---

## 2. What Was NOT Done (and Why)

1. **Gradle build & unit test verification (`:app:assembleFdroidRelease`, `:app:testFdroidReleaseUnitTest`)**
   - *Why:* `gradlew.bat` and `curl.exe` both timed out / stalled downloading `gradle-8.14.6-bin.zip` from `services.gradle.org` (~48 KB/s on this network).
   - *Next agent action:* Ensure `GRADLE_USER_HOME=F:\gradle-home`, `TEMP=F:\temp`, `ANDROID_HOME=F:\Android\sdk`, and Java 17 are set, finish downloading `gradle-8.14.6-bin.zip`, and run:
     ```powershell
     .\gradlew.bat :app:assembleFdroidRelease :app:testFdroidReleaseUnitTest --no-daemon
     ```
2. **APK signing & version bump / git tag (`v2.4.1`)**
   - *Why:* Not run because the `fdroid` APK has not been built yet, and keystore `ledgerflow-release.jks` (`40413065bb787030d0bdc97f3afda5c9e3017b2adb5ec07fc502e376defb02a0`) was not present/unlocked in this environment.
   - *Note:* Existing tag `v2.4.0` points to commit `f8e18cc` (before `LICENSE`, `fastlane/`, and `fdroid`). Before submitting to F-Droid / IzzyOnDroid, merge `app-push-to-stores` to `main`, bump `versionCode` -> `26` / `versionName` -> `"2.4.1"` (plus `fastlane/metadata/android/en-US/changelogs/26.txt`), tag `v2.4.1`, and build + sign both `fdroid` and `direct` APKs.
3. **Marketing / website assets from `BRANDING-AND-STORES.md`**
   - 30-second demo video, `1080x1080` / `9:16` social templates, and the `"Why free?"` trust section on `pennymere.pages.dev` were not created (out of scope for local code/metadata prep).
4. **Actual store submissions**
   - No accounts were created or submissions filed on external portals.

---

## 3. Target Stores & Status

| Store | Tier | Cost | APK Flavour to Use | Status & Notes |
|---|---|---|---|---|
| **GitHub Releases + `pennymere.pages.dev`** | Tier 1 | Free | `direct` | **Live** (`v2.4.0` APK + SHA-256 already published). |
| **Obtainium** | Tier 1 | Free | `direct` (via GitHub Releases) | **Ready** — instructions added to `README.md`. |
| **APKPure** | Tier 1 | Free | `direct` (signed) | **Ready to upload** — use `v2.4.0` signed APK + `STORE-LISTINGS.md` copy + `fastlane` images. |
| **APKMirror** | Tier 1 | Free | `direct` (signed) | **Ready to upload** — signature must match GitHub Release (`40413065...`). |
| **IzzyOnDroid** | Tier 1 | Free | `fdroid` (signed) | **Needs build + merge/tag** — `LICENSE`, `fastlane/`, `fdroid` manifest & zero-telemetry are ready; build/sign `fdroid` APK and submit via IzzyOnDroid inclusion. |
| **F-Droid (main)** | Tier 1 | Free | Built from source by F-Droid (`fdroid`) | **Needs build check + merge/tag `v2.4.1`** — file RFP issue on GitLab `fdroiddata` once `main` has these commits and a matching tag. |
| **Xiaomi GetApps** | Tier 2 | Free | `direct` or `fdroid` (signed) | **Ready to submit** — EN+HI copy, 512x512 icon, 1024x500 feature graphic, and 4 screenshots ready. |
| **Huawei AppGallery** | Tier 2 | Free (individual) | `fdroid` (no GMS/AdMob) | **Needs `fdroid` APK build/sign** — EN+HI copy & graphics ready. |
| **Amazon Appstore** | Tier 2 | Free | `fdroid` or `direct` | **Low priority** — small audience for a UPI tracker. |
| **Samsung Galaxy Store** | Skip | Free | — | **Blocked for solo devs** — requires commercial seller status + D-U-N-S number outside China. |
| **Google Play** | Phase 2 | $25 one-time | `playStore` | **Deferred** until ~200–500 users validate demand (`playStore` flavour is already prepared). |
| **Aptoide / random APK sites** | Skip | — | — | **Do not submit** — unofficial mirrors hurt trust. |
