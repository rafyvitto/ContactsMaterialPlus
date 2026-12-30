<p align="center">
  <img src="docs/icon.png" width="128" alt="ContactsMaterial+ icon" />
</p>

<h1 align="center">ContactsMaterial+</h1>

<p align="center">
  A full contacts app for Android, built with Jetpack Compose and Material 3 Expressive,<br/>
  with optional <b>Aurora Expressive</b>, <b>Material 3 Frosted</b> and <b>Liquid Glass</b> design systems.
</p>

<p align="center">
  <a href="https://github.com/rafyvitto/ContactsMaterialPlus/releases"><img src="https://img.shields.io/github/v/release/rafyvitto/ContactsMaterialPlus?include_prereleases&label=release&color=0a7bbb" alt="Latest release" /></a>
  <a href="https://github.com/rafyvitto/ContactsMaterialPlus/actions/workflows/tests.yml"><img src="https://img.shields.io/github/actions/workflow/status/rafyvitto/ContactsMaterialPlus/tests.yml?branch=main&label=tests" alt="Tests" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/rafyvitto/ContactsMaterialPlus?color=0a7bbb" alt="License: GPL-3.0" /></a>
  <a href="https://github.com/rafyvitto/ContactsMaterialPlus/stargazers"><img src="https://img.shields.io/github/stars/rafyvitto/ContactsMaterialPlus?style=social" alt="GitHub stars" /></a>
</p>

> [!WARNING]
> **ContactsMaterial+ is in heavy development and is not ready for prime time.**
> It is an early alpha: expect bugs, missing pieces and breaking changes between builds. It edits
> your real address book, so **export a backup first** (Fix & manage → Export to file, or from your
> current contacts app) and keep your stock contacts app installed.

---

<p align="center">
  <img src="docs/feature-showcase.svg" width="920" alt="Animated feature showcase of ContactsMaterial+: Contacts &amp; Search, Contact Page &amp; Quick Actions, Highlights &amp; Birthdays, Fix &amp; Manage, and Four Design Systems &amp; Foldable Two-Pane UI" />
</p>

## Screenshots

> Contact photos, names and phone numbers have been blurred for privacy. Contacts and Fix & manage use Material 3 Frosted; Settings shows Aurora Expressive.

| Contacts | Fix & manage | Settings |
|:---:|:---:|:---:|
| <img src="docs/screenshots/contacts-frosted.jpg" width="220" alt="Contacts tab: search bar, label filter chips, contact count, favorites with stars, A to Z fast scroller, create-contact button and the floating Contacts / Highlights / Fix & manage navigation bar" /> | <img src="docs/screenshots/fix-and-manage.jpg" width="220" alt="Fix & manage tab: Merge & fix with 4 suggestions, Import from file, Export to file, Labels, Trash, Contacts to display and Settings" /> | <img src="docs/screenshots/settings.jpg" width="220" alt="Settings in Aurora Expressive: Hero Banner, four design systems (Expressive, Aurora Expressive, Frosted, Liquid Glass), System / Dark / Light color mode, Aurora rim glow slider, Scalloped M3E badges toggle, and One UI navigation bar style" /> |
| Favorites on top, then everyone A–Z with a letter scroller. Filter by label with the chips. | Duplicate suggestions, import / export, labels, trash and which accounts to show. | Four design systems (including Aurora Expressive), rim glow, scalloped badges, One UI nav bar, and color mode. |

### Foldables & tablets

| Two panes on an unfolded foldable |
|:---:|
| <img src="docs/screenshots/foldable-two-pane.jpg" width="480" alt="Two-pane layout on an unfolded foldable: Fix & manage on the left, an empty detail pane on the right saying Nothing selected, pick a contact to see it here" /> |
| On the inner screen the list stays on the left and the selected contact opens on the right. |

## Features

### Contacts app basics
- **Three sections:** Contacts, Highlights and Fix & manage. Swipe between them or tap the floating navigation bar. Fix & manage shows a badge when there are duplicates to review.
- **Search** by name, nickname, phone number or email. If nothing matches a number or email you typed, you can create a contact for it right there.
- Works with **every account on the phone**: Google, phone storage, SIM and other synced accounts. You choose which ones to show and where new contacts are saved.
- **Material You** colors from your wallpaper, or a fixed accent color.

### Contact list
- **Favorites** section on top, then everyone **A–Z** with section letters and a fast **letter scroller** on the side.
- **Label chips** above the list to show only one label, plus a shortcut to create a new label.
- Contact count, photos in Material 3 Expressive shapes, and the primary number under each name.
- **Multi-select** with a long press. Then star, add to a label, share as vCard, merge, export, send a group email or delete (to Trash) in one go. Select all is in the menu.
- **Create contact** button.

### Contact page
- Big photo, name, company and label chips.
- **Call, Text, Video and Email** buttons. Calls are handed to your phone app. If you allow "make phone calls" (asked the first time you tap Call) the call starts right away; otherwise the dialer opens with the number ready.
- **Contact info:** every number (tap to call, message button), email, address (opens in your maps app) and SIP address.
- **About:** birthday and other dates, company and job title, nicknames, websites, relations and notes.
- Long-press anything to **copy** it.
- Star / unstar, **edit**, **share** (vCard), **add to a label**, **add to Home screen** (pinned shortcut), **set a ringtone**, **route all calls to voicemail**, **separate linked contacts** and **delete**.
- Shows which accounts the contact is saved in and when it was last updated.

### Create & edit
- Photo from your gallery (cropped and resized automatically), or remove the current one.
- **Save to:** pick the account for new contacts (or use your default account).
- Name with prefix, middle name, suffix, phonetic name (optional) and nickname.
- Company, job title and department.
- Phones, emails, addresses, websites, dates (with a date picker), relations and SIP, each with Android's standard types (Mobile, Work, Home...) or your own **custom label**.
- Labels and notes.
- Unsaved-changes check when you close the editor.
- Other apps' **"Add to contacts"** and **"Edit contact"** open this editor and return to the app that asked.

### Highlights
- **Birthdays and anniversaries** coming up: Today, This week and Coming up (next 60 days), with the age when the year is known.
- **Send wishes** by text or email in one tap.
- **Recently added or updated** contacts.

### Fix & manage
- **Merge & fix:** finds likely duplicates (same name, same phone number or same email, linked together) and merges them with Android's own contact linking, so nothing is lost and they can be separated again later. Merge one group, **merge all**, or dismiss a suggestion.
- **Import from file:** reads `.vcf` files (vCard 2.1, 3.0 and 4.0, including quoted-printable names and photos) into the account you choose. Opening a `.vcf` from your file manager or a chat app imports it too.
- **Export to file:** saves all your contacts, or only the selected ones, as a `.vcf` file.
- **Labels:** create (per account), rename, delete, add and remove members, and email everyone in a label.
- **Trash:** deleted contacts are kept for **30 days**. Restore them or delete them forever.
- **Contacts to display:** all accounts or a single account.

### Design & customization
- **Four design systems** (Settings → Appearance → Design system):
  - **Material 3 Expressive:** solid tonal surfaces, the default.
  - **Aurora Expressive:** velvet aubergine surfaces, scalloped M3E medallions, and luminous orchid-to-cyan gradient rims with adjustable rim glow and scalloped badge toggle.
  - **Material 3 Frosted:** milky frosted acrylic over a soft color backdrop.
  - **Liquid Glass:** clear glass that bends what's behind it, with highlights that follow the tilt of your phone.
- On the glass designs, the search bar, floating navigation bar, buttons, chips and list rows are real blurred glass over the content scrolling underneath.
- **Light / Dark / System** theme.
- **Accent color:** wallpaper (dynamic) or a choice of preset colors, with **color styles** such as Tonal Spot, Vibrant and Expressive.
- **Navigation bar style:** default or floating **One UI** pill with a feathered bottom blur and scroll-reactive fade out / fade in.
- **Search & navigation bar shape:** rounded (pill) or squared corners.
- **Expressive motion:** spring-based animations, shape-morphing buttons and haptic feedback throughout.
- Themed (monochrome) app icon for Material You home screens, and launcher shortcuts for **Create contact** and **Search contacts**.

### Foldables & tablets
- **Two panes when unfolded:** the lists stay on the left; tapping a contact opens it on the right instead of a new screen. The selected contact stays highlighted.
- The layout follows the hinge, so nothing sits in the crease. Folded phones keep the normal layout.

### Settings
- Modernized Foldate-inspired grouped Settings with an active design-system Hero Banner, wrap choice pills, raised segmented tracks, tinted 32dp icon tiles, and right-aligned live values.
- Appearance (theme, design system, Aurora rim glow & scalloped badges, One UI / Default nav bar, bar shape, accent color, color style).
- Display options: **sort by last name**, **show last name first**, **show or hide the label chips** in the Contacts tab, **phonetic names** in the editor.
- Accounts: **contacts to display** and the **default account for new contacts**.
- **System:** replayable **Welcome tour** (4-step onboarding with an interactive studio mini-device feature showcase) and **About** (developer & GitHub card, **Support me on Ko-fi**, **Credits**, and built-in **in-app GitHub updater**).

### Not included (yet)
- **Phone features** such as the dialer, call history and voicemail. Those live in [PhoneMaterial+](https://github.com/rafyvitto/PhoneMaterialPlus); ContactsMaterial+ hands calls to whichever phone app you use.
- **Google-only features** that need Google's servers: contact suggestions from Gmail ("Other contacts"), Google's own trash and "Undo changes", and moving contacts between accounts in one step.
- **"Add to an existing contact"** from other apps: "Add to contacts" always creates a new contact for now.
- The trash only keeps contacts deleted **inside ContactsMaterial+**. Android has no shared contacts trash, so contacts deleted from another app or the web are gone immediately.

## Requirements

- Android 8.0 (API 26) or newer. Glass shaders use AGSL on Android 13+; older versions get a simpler fallback look.
- Contacts permission (asked on first launch). "Accounts" lets you choose where to save new contacts; "Make phone calls" is optional.

## Install

Download the APK from the [Releases](https://github.com/rafyvitto/ContactsMaterialPlus/releases) page and install it.
You may need to allow installing apps from your browser or file manager. Release APKs are signed with the project's release key. If you previously installed a debug build you built yourself, uninstall it first: Android won't update an app signed with a different key.

## Build from source

1. Clone the repo and open it in a recent Android Studio.
2. Build with Gradle:
   ```sh
   ./gradlew :app:assembleDebug
   ```
   For a signed release build (`./gradlew :app:assembleRelease`), put a `keystore.properties` file in the project root with `storeFile`, `storePassword`, `keyAlias` and `keyPassword`. It's git-ignored. Without it, release builds come out unsigned.
3. Run the unit tests:
   ```sh
   ./gradlew :app:testDebugUnitTest
   ```

**Tech stack:** Kotlin, Jetpack Compose, Material 3 (Expressive), Material 3 adaptive, Android Contacts Provider (`ContactsContract`), DataStore, Coil 3, graphics-shapes, Haze.

## Support

ContactsMaterial+ is free and open source. If you enjoy it, you can support development on [Ko-fi](https://ko-fi.com/rafyvitto).

## Credits

ContactsMaterial+ stands on the shoulders of these projects:

- **[PhoneMaterial+](https://github.com/rafyvitto/PhoneMaterialPlus)**: my phone app, and the base of this one. The contact list, contact page, foldable two-pane layout, floating navigation, settings and About screen started there, with the telephony parts removed (GPL-3.0).
- **[MotoFoldCher / LauncherMaterialPlus](https://github.com/rafyvitto/MotoFoldCher)**: one of my other apps, the base for the theming, Material 3 Expressive components and motion system, color schemes, typography, and both glass design systems. `Material3FrostedEngine.kt` and `LiquidGlassEngine.kt` are ported from it (GPL-3.0).
- **[QWEA0 / Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android)**: the Liquid Glass lens-rim AGSL shader (rounded-rectangle SDF refraction and dispersion) and the gravity-sensor specular light controller. Ported via MotoFoldCher (MIT License).
- **[Chris Banes / Haze](https://github.com/chrisbanes/haze)**: the real-time backdrop blur (`hazeBlur`) and refractive glass (`hazeGlass`) that power the Frosted and Liquid Glass surfaces (Apache License 2.0).
- **[marodriguezd / material-3-frosted](https://github.com/marodriguezd/material-3-frosted)**: the Material 3 Frosted design guidelines (translucent blurred chrome with Haze 2 over Material 3 Expressive, accessibility fallbacks) behind the Frosted design system (MIT License).
- **[kotlalipopus / Expressive-launcher](https://github.com/kotlalipopus/expressive-launcher)**: the Liquid Glass and Material 3 Expressive design tokens and specular chrome that inspired MotoFoldCher's glass styling (MIT License).
- **[Coil](https://github.com/coil-kt/coil)**: contact photo loading (Apache License 2.0).
- **[AndroidX / Jetpack Compose & Material 3](https://developer.android.com/jetpack/androidx)** (Apache License 2.0).

Each project above keeps its own license. Please see the linked repositories for the full license texts and copyright notices.

## Status

This is a personal project in active, heavy development. Issues and feedback are welcome, but expect things to change quickly. See [CHANGELOG.md](CHANGELOG.md) for what changed in each release.

## License

ContactsMaterial+ is released under the [GNU General Public License v3.0](LICENSE). Code from the projects listed under [Credits](#credits) keeps its original license.
