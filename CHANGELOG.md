# Changelog

All notable changes to ContactsMaterial+ are listed here. Versions follow the app's `versionName`;
alpha builds are published as GitHub pre-releases.

## [0.1.6-alpha] - 2026-12-30

### Added
- **Studio Welcome Onboarding & Feature Showcase (`WelcomeOnboardingScreen.kt`, `WelcomeFeatureShowcase.kt`)**:
  - 4-step Foldate-inspired onboarding flow (Feature Tour, Visual Style, Navigation & List, Contacts Access) with
    a 4-segment pill progress track, centered `720.dp` readable column, and replay access from **Settings → System → Welcome tour**.
  - Interactive obsidian studio showcase card with 5 animated mini-device stages (**Themes**, **One UI Nav**,
    **Contacts**, **Highlights**, and **Foldables** hinge-angle two-pane preview), quick-jump pill tabs, play/pause
    toggle, and reduced-motion support.

### Improved
- **Modernized Foldate-Inspired Settings (`SettingsFoldateKit.kt`, `SettingsScreen.kt`)**:
  - Redesigned Settings with a luminous active-style **Hero Banner**, uppercase section kickers, `24.dp` grouped
    section cards (**Appearance**, **Display options**, **Accounts**, **System**), centered `32.dp` tinted
    `SettingsIconTile`s (scalloped Cookie medallions in Aurora), `1.dp` inset dividers, right-aligned live values,
    wrap choice pills, and raised segmented pill tracks adapting dynamically to all 4 design systems.

## [0.1.5-alpha] - 2026-12-29

### Added
- **Proactive in-app GitHub updater (`GitHubUpdateDialog.kt`, `InAppApkInstaller.kt`, `GitHubUpdateManager`)**:
  - Automatically checks GitHub Releases at most once every 12 hours and shows a Material 3 Expressive update
    dialog with release notes, **Update now**, **Later** (dismiss for session), **Skip version**, and a browser
    download fallback.
  - Streams release APKs into `cacheDir/updates/` with live download progress and cancellation, verifies the
    APK's package name matches `ContactsMaterial+`, guides users through the one-time Android "Install unknown
    apps" permission with automatic resume on return, and installs via Android's `PackageInstaller` session API
    (with `FileProvider` fallback).
  - Upgraded **Settings → About** to share the same live in-app download and install flow.
- Added unit tests for 12h auto-check throttling, skipped/dismissed dialog suppression, APK filename sanitization,
  and download progress math in `GitHubUpdateTest`.

## [0.1.4-alpha] - 2026-12-28

### Added
- **One UI navigation bar style** (Settings → Appearance → Navigation bar style): optional floating One UI
  capsule pill with a feathered progressive bottom blur and scroll-reactive fade out / fade in.
- Smooth outlined-to-filled crossfade and bloom animation for selected navigation tab icons.
- Unit tests (`OneUiNavTest`) for the One UI scroll-fade state machine.

## [0.1.3-alpha] - 2026-12-27

### Added
- **Aurora Expressive** signature design system (Settings → Appearance → Design system): velvet aubergine surfaces,
  scalloped M3E medallions, luminous orchid-to-cyan gradient rims, an **Aurora rim glow** slider, and a
  **Scalloped M3E badges** toggle, with harmonized dark and light palettes.

### Changed
- Redesigned the app icon and Material You monochrome icon to the **Deep Cookie** Material 3 Expressive style
  with a `Cookie9Sided` tonal seat and magenta-to-cyan gradient person silhouette.

## [0.1.2-alpha] - 2026-12-26

### Added
- **Support me on Ko-fi** button on the About screen, in a new "Support development" card.

### Changed
- Credits moved from the bottom of About to their own **Credits** page, opened from a card on About.

## [0.1.1-alpha] - 2026-12-23

### Added
- **Show labels** option (Settings → Display options): hide the label filter chips at the top of the Contacts tab.
  It's on by default; turning it off also clears any active label filter so the list goes back to all contacts.

## [0.1.0-alpha] - 2026-12-23

First public alpha. ContactsMaterial+ is built on [PhoneMaterial+](https://github.com/rafyvitto/PhoneMaterialPlus)
with all the telephony parts (dialer, call log, in-call screens, voicemail, call blocking and spam screening)
removed and a full contacts app built in their place.

### Added
- **Contacts tab:** favorites, A–Z list with section letters and a letter scroller, label filter chips,
  contact count, and multi-select (star, add to label, share, merge, export, group email, delete).
- **Search** by name, nickname, number or email, with "Create contact for …" when nothing matches.
- **Contact page:** Call / Text / Video / Email buttons, all contact info and "About" details, long-press to copy,
  share as vCard, add to label, add to Home screen, custom ringtone, route to voicemail,
  separate linked contacts, and delete.
- **Editor** for new and existing contacts: photo, account to save to, full name fields (prefix, middle, suffix,
  phonetic, nickname), company, phones, emails, addresses, websites, dates, relations, SIP, labels and notes,
  with standard or custom types.
- **Highlights tab:** upcoming birthdays and anniversaries (today, this week, next 60 days) with "send wishes"
  by text or email, plus recently added or updated contacts.
- **Fix & manage tab:**
  - Merge & fix: duplicate suggestions by name, phone number or email; merge one, merge all, or dismiss.
  - Import `.vcf` files (vCard 2.1 / 3.0 / 4.0) into the account you choose; export all or selected contacts.
  - Labels: create per account, rename, delete, add and remove members, email a whole label.
  - Trash: deleted contacts are kept for 30 days and can be restored.
  - Contacts to display: all accounts or a single account.
- **Settings:** sort by last name, last name first, phonetic names, default account for new contacts,
  plus the Appearance options from PhoneMaterial+ (theme, Expressive / Frosted / Liquid Glass, bar shape,
  accent color, color style).
- **Works with other apps:** opens contacts from other apps, handles "Add to contacts" and "Edit contact"
  requests (and returns to the app that asked), and imports `.vcf` files opened from a file manager or chat.
- Launcher shortcuts for **Create contact** and **Search contacts**.
- **Foldables & tablets:** two-pane layout with the list on the left and the contact on the right, following the hinge.
- New app icon, with a themed (monochrome) version for Material You home screens.
- About screen with credits and a GitHub update checker pointing at this repository.
- Unit tests for the vCard parser, duplicate detection, birthday dates and search.

### Removed (compared to PhoneMaterial+)
- Default phone app role, dialpad, call log, incoming / in-call screens, voicemail, call blocking,
  spam & call screening, RTT, nearby places and libphonenumber. Calls are handed to your phone app.

### Known limitations
- "Add to contacts" from another app always creates a new contact (no "add to existing" picker yet).
- The trash only covers contacts deleted inside ContactsMaterial+.
- Editing a contact that is linked across several accounts changes one copy (the Google one when there is one).

[0.1.6-alpha]: https://github.com/rafyvitto/ContactsMaterialPlus/releases/tag/v0.1.6-alpha
[0.1.5-alpha]: https://github.com/rafyvitto/ContactsMaterialPlus/releases/tag/v0.1.5-alpha
[0.1.4-alpha]: https://github.com/rafyvitto/ContactsMaterialPlus/releases/tag/v0.1.4-alpha
[0.1.3-alpha]: https://github.com/rafyvitto/ContactsMaterialPlus/releases/tag/v0.1.3-alpha
[0.1.2-alpha]: https://github.com/rafyvitto/ContactsMaterialPlus/releases/tag/v0.1.2-alpha
[0.1.1-alpha]: https://github.com/rafyvitto/ContactsMaterialPlus/releases/tag/v0.1.1-alpha
[0.1.0-alpha]: https://github.com/rafyvitto/ContactsMaterialPlus/releases/tag/v0.1.0-alpha
