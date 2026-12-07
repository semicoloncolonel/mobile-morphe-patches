# Universal SDK patches: design

Date: 2026-12-07. Status: approved, in progress.

## Goal

Patches that apply to any app bundling a given SDK, the way "Reject OneTrust
consent" does, instead of being written again for each app. The seam is the
SDK's public API, whose names R8 keeps because host apps call the SDK as a
library.

## Decisions

- **One patch per SDK.** Each is off by default, has no `compatibleWith`, and
  throws a `PatchException` naming the SDK when the app does not bundle it.
- **Consolidate gradually.** The per-app patches (Braze in WSJ, Reuters, Movies
  Anywhere, Fox Local; the per-app rating and Airship patches) stay as they
  are. Each moves onto the shared helper during its next app-update test on a
  phone.
- **Braze hook: rewrite the listener's answer.** Inside
  `BrazeInAppMessageManager`, after each call to
  `beforeInAppMessageDisplayed(IInAppMessage)`, a `DISPLAY_NOW` answer becomes
  `DISCARD`. `DISPLAY_LATER` and `DISCARD` pass through. The app's listener,
  default or custom, still runs, so messages used as commands keep their side
  effects, and nothing is drawn. Push and Content Cards are separate channels
  and are not touched.

## Patches

| Patch | Anchor | Mechanism |
|---|---|---|
| Hide Braze in-app messages | `com.braze.ui.inappmessage.BrazeInAppMessageManager` | Override the listener's answer after `move-result-object` |
| Hide rating prompt (any app) | Play `ReviewManager.launchReviewFlow` call sites | Reuse `blockPlayReviewSheet()`; throw when there is no call site |
| Hide Airship in-app messages | Airship's in-app feed fingerprints | Reuse the Airship helper |
| Block AppsFlyer, Block Adjust, Block Kochava | Each SDK's public start and event methods | Return early |

Branch is left out because it also delivers deep links.

The work for each lives in a shared helper (`BytecodePatchContext` extension
function) that per-app patches can call later. Runtime code is one small Java
class per SDK under `extension/shared/`, kept in `proguard-rules.pro`.

## Failure handling

- Anchor class missing: throw "This app does not bundle <SDK>".
- Anchor present, no hook site: throw "this <SDK> version is not supported",
  never apply silently.
- Extension methods return their input unchanged on any `Throwable`, so an SDK
  change can at worst let a message show, not crash the app.
- Logs use the tag `MSP-UNIVERSAL`.

## Verification

1. Pull 8 to 10 stock Play builds per SDK into a local folder outside the repo,
   plus one app without the SDK.
2. Run the Morphe CLI with only the universal patch; record applied or
   refused; read the patched smali back for two builds.
3. Device-test one app with a custom Braze listener (WSJ) and one with the
   default listener (Reuters). Anything not device-tested ships experimental.
4. Write `docs/audits/universal-sdk-patches.md`, add a Universal patches
   section to `docs/patches.md`, and regenerate `patches-list.json`.

## Order

Braze first (the only new mechanism), then the rating, Airship, and
attribution wrappers, then the audit, then a pull request to `dev`.
