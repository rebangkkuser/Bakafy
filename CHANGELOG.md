# Changelog

All notable changes to Bakafy are documented in this file.

## [0.3.1] - 2026-12-10

### Added

- Added adaptive home screen widgets with compact square, landscape, and portrait layouts that can be resized freely.
- Added Material Symbols Rounded (M3) playback icons and Material You monochrome app icon support.

### Changed

- Improved widget synchronization so layouts follow resizes, playback changes update immediately, and outdated renders are discarded.

### Release

- Set the app version to **0.3.1**.

## [0.3.0] - 2026-12-10

### Added

- Added a home screen widget showing the current track and artist with previous, play/pause, and next controls, including album artwork and light/dark styling.

### Release

- Set the app version to **0.3.0**.

## [0.2.0] - 2026-12-09

### Added

- Added lossless audio detection for FLAC, WAV, ALAC, AIFF, APE, PCM, and DSD formats.
- Added lossless badges to track rows and an **All songs / Lossless** filter in the songs library.
- Added a settings screen with system, light, and dark theme options, plus a dynamic color toggle on supported Android versions.
- Added audio information in settings, including the number of detected lossless tracks and the current track's codec, sample rate, and channel count when available.
- Added an option to show or hide lossless badges; appearance and badge preferences are persisted locally.
- Added an in-app help screen with library, playback, playlist, and offline-use tips, plus links to the source repository, issue tracker, and About screen.

### Changed

- Adopted Material 3 Expressive theming and components across navigation, app bars, buttons, progress indicators, and player controls.
- Updated the library scanning indicator to use a wavy progress animation and improved the empty library state while scanning.
- Smoothed the waveform seek bar and stopped its animation while playback is paused.
- Updated the README roadmap to reflect the completed expressive UI, lossless detection, and settings hub.

### Release

- Set the app version to **0.2.0**.
