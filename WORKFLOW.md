# LedgerFlow branch workflow

| Branch    | Purpose                                   | Rules |
|-----------|-------------------------------------------|-------|
| `release` | Production. What users get. Frozen at v2.2.0. | LOCKED. No direct commits. Only updated by a deliberate release. |
| `develop` | Day-to-day work and local testing.        | All new work and experiments happen here (or in feature branches off it). |
| `main`    | Update feed. The installed app falls back to `pennymere-update.json` on `main` when the GitHub Release feed cannot be reached. | PROTECTED. Do NOT delete or retire (installed apps hard-code this URL). Its manifest is updated by step 4 of every release. |

## Two app IDs, two feeds
Up to 2.5.0 the app ID was `com.ledgerflow.app`. It is now `com.pennymere.app`, because another developer owns the old ID
on Google Play. Android treats the two as different apps, so the old one can never update into the new one.

- `pennymere-update.json` is the feed of `com.pennymere.app`. Every release writes it.
- `update-manifest.json` is the feed of the old installs. It stays at 2.5.0 on `main` for good. Never attach a file with
  that name to a new GitHub Release, and never update it: the old app would download the new APK and fail to install it.
- People on the old app move by exporting a full backup, installing the new app, restoring, then removing the old app.

## Daily work
    git checkout develop
    # edit, run local test build, commit

## Releasing (only when satisfied with testing)
The order matters: the manifest needs the SHA-256 of the signed APK, which exists only after signing, and installed
apps read the manifest, so it must go live only after the APK can be downloaded.

1. On `develop`: bump `versionCode`/`versionName` in `android/app/build.gradle.kts`, add
   `releases/release-notes-vX.Y.Z.txt`, commit, then `android/gradlew.bat assembleDirectRelease`.
2. `powershell releases/sign-release.ps1 -ApplyToWorkingTree` (still on `develop`). It refuses a dirty tree, the dev
   build, a debuggable APK, a version that is not newer than the manifest, and a certificate pin inside the APK that
   differs from the signing key. It writes the signed APK and `pennymere-update.json` to `releases/dist/vX.Y.Z/` and
   updates `pennymere-update.json` and the README download table in the working tree. It never rewrites tracked files on
   the `release` branch (it refuses to). Commit those two files on `develop`.
3. Create the GitHub Release `vX.Y.Z` and attach `PennyMere-vX.Y.Z.apk` and `pennymere-update.json`. This is the primary
   feed (`releases/latest/download/pennymere-update.json`).
4. Only now update the fallback feed on `main`: put the same `pennymere-update.json` on the `main` branch, commit and push
   (`git checkout main`, copy the file, commit, push, `git checkout develop`). Until this is done, apps that cannot reach
   the GitHub Release feed keep seeing the previous version.
5. Fast-forward and tag:

       git checkout release
       LEDGERFLOW_RELEASE=1 git merge --ff-only develop
       bash releases/check-manifest.sh --release
       git tag vX.Y.Z
       LEDGERFLOW_RELEASE=1 git push origin release --tags

6. Keep the R8 `mapping.txt` of the release (CI uploads it as the `r8-mapping-<sha>` artifact; locally it is in
   `android/app/build/outputs/mapping/directRelease/`) together with the signed APK.

CI (`.github/workflows/ci.yml`) builds the unsigned `assembleDirectRelease` variant on every push and pull request, so R8
and the proguard rules are exercised before a release, and `releases/check-manifest.sh` stops a manifest that is ahead
of the app.

## The signing key (single point of failure)
Installed apps accept updates only from the key whose certificate is pinned in `build.gradle.kts`. If the keystore or its
password is lost, nobody can update in-app again: users would have to uninstall (losing local-only debts, goals and
shopping lists) and reinstall. This happened once: `ledgerflow-release.jks` was damaged on 16 Dec 2026 with no copy, so
2.6.0 (`com.pennymere.app`) is signed with a new key, `D:\dev\keystores\pennymere-release.jks` (certificate
`f062b5eb…cb218b`). Keep copies of it and its password off this PC. Back it up now: see `audit/fixes/11-updater-security-release.md` (REL-3) for the steps.

## The lock
Local git hooks (`.git/hooks/reference-transaction`, `pre-push`) reject any change to
`release` unless `LEDGERFLOW_RELEASE=1` is set. Hooks are local-only: for a real lock,
also enable GitHub branch protection on `release`.

## Test app vs real app
- Debug builds install as **LedgerFlow Dev** (`com.pennymere.app.dev`, version `x.y.z-dev`) beside the real app, with separate data.
- The Dev app never self-updates and has **sync off** (it does not use the production Supabase).
  To test sync, create a separate Supabase project and add `DEV_SUPABASE_URL`, `DEV_SUPABASE_PUBLISHABLE_KEY`
  (and optionally `DEV_RENDER_API_URL`) to `android/local.properties`.
- The installed real app updates only from the latest GitHub Release manifest, falling back to
  `pennymere-update.json` on **`main`**. Do not change `main`'s manifest or publish a Release until you mean to ship.
- Known: `LedgerInvariantTest.twoPhonesAlwaysEndUpWithTheSameBooks` times out (also on v2.2.0).
