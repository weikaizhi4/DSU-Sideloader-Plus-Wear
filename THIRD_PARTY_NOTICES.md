# Third-party notices

DSU Sideloader Plus is distributed under the Apache License 2.0 (see `LICENSE`).

## BakaSU — Wear manager UI

The watch build (`:app` `wear` product flavour) ports the Wear manager interface of
**BakaSU** (`https://github.com/Hanhanawa/BakaSU`, branch `wear_manager`).

- Copyright (C) 2026 Hanhan_awa and BakaSU contributors
- Licensed under the GNU General Public License, version 3 (GPL-3.0)

The following files are derived from that project (adapted, trimmed and, where noted,
rewritten for DSU Sideloader Plus):

```
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/WearTheme.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/component/WearChrome.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/component/WearList.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/component/WearCards.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/component/WearChip.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/component/WearAutoMarqueeText.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/component/WearSettingsWidgets.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/component/WearCrownStepper.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/component/WearToast.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/component/WearLoadingIndicator.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/component/WearTextInputPage.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/screen/WearFilePage.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/file/WearFileRepository.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/file/WearFileViewModel.kt
app/src/wear/java/yangfentuozi/dsusideloaderplus/ui/wear/WearFilePickerActivity.kt
```

Because GPL-3.0 code is combined with the Apache-2.0 application, **any binary distribution of
the wear variant (and any source distribution containing the files above) must comply with
GPL-3.0**. The phone variant contains no GPL-3.0 code and remains Apache-2.0.

The full GPL-3.0 text is available at <https://www.gnu.org/licenses/gpl-3.0.txt>.
