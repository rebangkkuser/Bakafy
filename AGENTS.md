AGENTS.md — Bakafy

1. Project Overview

Bakafy is an offline music player for Android, focused on local music playback, a modern user experience, performance, and privacy.

The application should allow users to play and organize music stored locally on their devices, without depending on streaming services or an internet connection for its core functionality.

2. Technology Stack

Use the following technologies:

- Programming Language: Kotlin
- UI Framework: Jetpack Compose
- Design System: Material 3 Expressive
- Dynamic Colors: Monet / Dynamic Color
- Audio Playback: AndroidX Media3
- Local Database: Room
- Architecture: MVVM
- Platform: Android
- License: GNU General Public License v3.0 (GPL-3.0)

Do not replace these technologies with alternatives without a technical justification and approval.

3. Development Guidelines

- Write idiomatic, readable Kotlin code.
- Prefer modern and actively maintained Android APIs.
- Use Jetpack Compose components whenever appropriate.
- Avoid unnecessary dependencies.
- Keep the project modular and well-organized.
- Avoid code duplication.
- Do not present incomplete or mock functionality as fully implemented.
- Do not introduce dependencies without a clear reason.
- Preserve compatibility with the Android versions supported by the project.

4. User Interface and Experience

Bakafy must use Material 3 Expressive as its visual design system.

Guidelines:

- Use Material 3 Expressive components.
- Respect Android Dynamic Color theming.
- Support light and dark themes.
- Use consistent typography, shapes, spacing, and animations.
- Prioritize accessibility and intuitive navigation.
- Avoid visually cluttered interfaces.
- Respect system accessibility settings.

Do not implement a conventional Material 3 interface when an appropriate Material 3 Expressive component is available.

5. Audio Playback

Use AndroidX Media3 to manage audio playback.

The implementation should consider:

- Local audio file playback.
- Playback controls.
- Playback queue management.
- Next and previous track controls.
- Pause and resume.
- Media notifications and system media controls.
- Background playback.
- Handling unsupported or corrupted audio files.
- Proper player lifecycle management.

Avoid implementing a custom playback engine when Media3 already provides the required functionality.

6. Storage and Music Library

Use Room for local data persistence.

Consider storing:

- Track metadata.
- Artists.
- Albums.
- Playlists.
- Playback history.
- User preferences.

Use appropriate Android APIs to access media files and respect the storage permissions and restrictions of each Android version.

Do not request unnecessary permissions.

7. Architecture

Follow MVVM with a clear separation of responsibilities.

Suggested conceptual structure:

- UI: Screens and Compose components.
- ViewModel: UI state and presentation logic.
- Repository: Data access and coordination.
- Data: Room, media sources, and persistence.
- Playback: Media3 playback management.
- Domain: Business rules, when necessary.

Avoid placing business logic directly inside UI components.

Use Kotlin Coroutines and Flow whenever appropriate.

8. Privacy and Offline Functionality

Bakafy is designed for local music playback.

Therefore:

- Do not introduce streaming service dependencies.
- Do not send personal data unnecessarily.
- Do not implement invasive telemetry.
- Do not require an internet connection to play local music.
- Never upload audio files to external servers.
- Prefer local processing and storage.

9. Testing and Code Quality

Before considering a change complete:

- Verify that the project builds successfully.
- Run available tests.
- Check for potential regressions.
- Validate relevant Android version compatibility.
- Review error handling.
- Ensure that existing functionality remains intact.

Do not claim that tests have passed unless they have actually been executed.

10. Dependency Management

- Prefer official AndroidX libraries.
- Use stable dependency versions whenever possible.
- Avoid deprecated APIs.
- Keep dependency versions consistent.
- Do not upgrade major dependencies without checking compatibility.
- Document significant dependency changes.

11. Git and Repository Guidelines

- Use clear and descriptive commit messages.
- Keep commits focused on individual changes.
- Do not commit generated build artifacts.
- Do not commit secrets, credentials, or private keys.
- Preserve the existing repository structure.
- Update documentation when introducing significant functionality.

12. Agent Behavior

When working on Bakafy:

1. Inspect the existing project structure before making changes.
2. Read relevant source files before modifying them.
3. Follow the existing coding conventions.
4. Prefer small, focused changes.
5. Avoid unnecessary refactoring.
6. Explain significant architectural decisions.
7. Report limitations and incomplete work honestly.
8. Never invent files, APIs, dependencies, or test results.
9. Do not overwrite user changes without permission.
10. Keep the project aligned with its offline-first philosophy.

13. Core Project Principles

Bakafy should prioritize:

- Offline-first functionality.
- Privacy.
- Performance.
- Reliability.
- Modern Android development.
- Material 3 Expressive design.
- Maintainable architecture.
- A consistent and accessible user experience.

Build Restrictions

- Do NOT compile, build, assemble, or run Gradle build tasks locally.
- Do NOT execute commands such as "./gradlew build", "./gradlew assemble", "./gradlew compileDebugKotlin", or equivalent build commands.
- Do NOT attempt to compile the project through alternative tools or methods.
- Builds and compilation must be performed exclusively through GitHub Actions.
- You may inspect source code, edit files, run static analysis that does not trigger compilation, and review build configuration.
- If compilation or build verification is necessary, update the relevant GitHub Actions workflow and ask the user to run it.

The goal is to build a polished, reliable, and modern Android music player that puts local music and the user experience first.
