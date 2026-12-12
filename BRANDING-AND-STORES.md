# PennyMere — Branding, Free Stores & Awareness Plan
Created 2026-12-12. Goal: get real users WITHOUT the $25 Google Play fee (for now).

## What PennyMere is (one-liner)
**"Know where every rupee goes, before it's gone."** — free, private, offline-first UPI money tracker for Android. No bank login, no SMS access, no account needed. Catches UPI payments, warns before bills/EMIs/SIPs, splits bills, English + Hindi/Hinglish.

Target user: Indian Android users (UPI-heavy) who distrust big finance apps, students & young earners, families sharing expenses. Secondary: privacy/FOSS crowd, small shopkeepers tracking cash+UPI.

## Brand position (your 3 rules, built in)
1. **100% free, forever** — no Pro tier, no paywall, no limits. Say it loudly on every listing.
2. **Private by design** — your money stays on your phone. No bank login. Works offline. This is the differentiator vs every paid tracker.
3. **Open for change / open source spirit** — users can ask, suggest, report; app updates itself in-app. Invite feedback everywhere (email + in-app Help & feedback button already exists).

Voice: calm, honest, a little desi humour (Hinglish reminders already do this — extend it to marketing copy). Never dark patterns, never "download now download now!!!" spam.

Tagline options (pick/rank):
- ⭐ Know where every rupee goes, before it's gone.
- Paise ka hisaab, bina bank login ke.
- Your money. Your phone. No account needed.
- Free forever. Private by design.

---

## 1) FREE STORES — where to publish first (no $25)

### Tier 1 — do these first (free, no company needed)
| Store | Cost | Why | Catch |
|---|---|---|---|
| **GitHub Releases + website (pennymere.pages.dev)** | Free (already live) | Your owned channel. APK + SHA-256 already published. Add QR + "Install in 30 sec" guide. | Users must sideload — Play Protect friction. Your `direct` flavour already avoids restricted permissions. |
| **F-Droid** | Free, no account | Trusted FOSS store. Privacy crowd = your perfect early users + feedback. | App must be FOSS-licensed + buildable from source by volunteers; **AdMob/GMS code must be removed or in a separate flavour**; review takes weeks. PennyMere currently has NO LICENSE file and still links `play-services-ads` → fix both first (see checklist). |
| **IzzyOnDroid** (F-Droid-compatible repo) | Free | More lenient than main F-Droid: accepts APK binaries, faster inclusion. Great bridge while F-Droid review runs. | Still needs libre license; ads/trackers in a finance app = rejection risk. **Finance/privacy apps must have zero ads/trackers.** → ship an `fdroid` flavour with ads fully stripped. |
| **Obtainium** (user-side) | Free | Not a store you submit to — users add your GitHub Releases as a source and get auto-updates. Promote it in your README/website as the "smart way to install outside Play". | Educational — needs a 3-line guide + screenshots. |
| **APKPure / APKMirror (upload)** | Free to upload | High search traffic in India; people googling "PennyMere APK" land here. APKMirror is reputable (verifies signatures). | Trust: must be your official upload, keep version synced; users may get old versions if you forget to update. |

### Tier 2 — OEM stores on Indian phones (free account, worth it)
| Store | Cost | Why | Catch |
|---|---|---|---|
| **Xiaomi GetApps** | Free developer account | Redmi/POCO = huge share of Indian Android. Pre-installed on those phones. | Review queue; listing in English (+ Hindi helps). |
| **Huawei AppGallery** | Free (individual account OK) | Huge in some markets, 1–3 day review. | Check Google-services deps — PennyMere is mostly offline/Google-free, AdMob aside → use the no-ads flavour. |
| **Samsung Galaxy Store** | No fee, BUT solo devs are blocked | Pre-installed on Galaxy phones. | Needs **commercial seller status + D-U-N-S number** for individuals outside China → SKIP until you have a company. Revisit later. |
| **Amazon Appstore** | Free | Fire tablets/TV reach, low effort. | Small audience for a UPI finance app. Low priority. |

### Skip for now
- **Google Play ($25 one-time):** not forever — it's still the biggest store. Treat it as Phase 2 once you have ~200-500 users proving demand; $25 then pays for itself in trust. Your `playStore` flavour (with notification listener) is already prepared for it.
- Aptoide / random APK sites: spammy, unofficial mirrors hurt trust. Only upload to APKMirror/APKPure yourself.

### ⚠️ Pre-publish engineering checklist (blocks F-Droid/Izzy, helps everywhere)
- [ ] Add a `LICENSE` file (GPL-3.0 or Apache-2.0 — pick one, F-Droid needs OSI-approved). Currently none exists.
- [ ] Add `fastlane/metadata/android/en-US/` : short_description (<80 chars), full_description, icon.png, phoneScreenshots/, changelogs/. (F-Droid pulls from your repo automatically. You already have logo + 4 screenshots in `docs/assets/`.)
- [ ] Tag releases in git (`v2.4.0` etc.) matching versionName.
- [ ] New `fdroid` flavour: strip `play-services-ads` dependency + AdMob code, strip UpdateCheckWorker self-update? (updater needs consent framing) — simplest: ads OFF, keep updater but document it. Izzy explicitly rejects ads in finance apps.
- [ ] Keep the signed APK you publish identical everywhere (same signing cert `40413065…` already pinned).

---

## 2) BRANDING ASSETS — mostly done, polish list
Already have: logo.png, icon.svg, QR download code, 4 phone screenshots, emerald theme, website live.
To make:
- [ ] **Store kit**: 512×512 icon, feature graphic 1024×500, 4–6 screenshots (phoneScreenshots), short+full description (EN + HI).
- [ ] **Social kit**: 1080×1080 post templates ("Paise kahan gaye?" series), 9:16 reel covers, X/LinkedIn banner.
- [ ] **30-second demo video**: pay via UPI → tap confirm → forecast warning before EMI. Phone screen-record, no voiceover needed.
- [ ] **"Why free?" trust page** on the website: how it stays free (no ads in store builds, optional anonymous count, your time) — turns the weakness into the brand.
- [ ] Consistent signature line everywhere: *PennyMere — free forever, private by design.*

## 3) AWARENESS PLAN (₹0 budget, ₹0-fee channels)

**Week 1 — listings live**
1. Publish to IzzyOnDroid + APKPure + APKMirror (your official uploads), Xiaomi GetApps, Huawei AppGallery.
2. Submit F-Droid RFP issue in parallel (slow, start the clock now).
3. Update README/website: store badges row + Obtainium guide + QR.

**Week 2 — communities (where Indian Android/finance users actually are)**
- Reddit: r/india, r/personalfinanceindia, r/androidapps — "I built a free UPI tracker, no bank login, needs testers" (value first, link second; honest indie story works).
- X/Twitter thread: the problem (paid apps want bank login/SMS) → demo GIF → free download.
- Telegram/WhatsApp fintech & FOSS groups, college finance clubs.
- Product Hunt launch day (free) + AlternativeTo listing ("PennyMere — free alternative to Wallet apps").

**Ongoing content (1 post/week, sustainable)**
- "Paise kahan gaye?" series: a real (sample) month breakdown in screenshots.
- Short reels: EMI reminder speaking Hinglish, bill-split with friends, voice shopping list "2 kg atta…".
- Build-in-public: release notes as posts ("v2.5: you asked, we shipped X") — your in-app feedback button feeds this loop.
- Ask every happy user for a review on each store (reviews = rankings on APKPure/GetApps/AppGallery).

**Trust builders**
- Public checksum page (already in README) + "verify your download" 3-line guide.
- Privacy promise repeated everywhere: No bank login • No SMS • Offline • Anonymous count removable in 1 tap.

## Success metric (first 90 days)
- 3+ unofficial-free stores live + F-Droid accepted.
- 200+ installs (anonymous count dashboard already exists), 10+ written reviews, 5+ feature requests acted on.
- Then decide: pay the $25 Play fee with proof of demand.

## Next actions (suggested order)
1. Pick license (GPL-3.0 recommended for F-Droid) → add LICENSE + fastlane metadata.
2. I build the no-ads `fdroid` flavour + store kit (descriptions EN/HI, feature graphic spec).
3. Submit IzzyOnDroid + APKPure/APKMirror + GetApps + AppGallery; file F-Droid RFP.
4. Launch posts (Reddit/X/Product Hunt) with the 30-sec demo.
