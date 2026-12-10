# Bakafy
![BakafyLogo](Bakafy.png)

A local-first, offline music player for Android.

Bakafy is an Android music player focused on simplicity, privacy, and a modern user experience. It is designed to play music stored locally on your device, without requiring an internet connection or a streaming subscription.

«Project status: Under development. Features and implementation details are subject to change.»

✨ Goals

- Play music stored locally on the device.
- Provide a clean and intuitive music library.
- Deliver a modern interface using Material 3 Expressive.
- Support Android dynamic colors (Monet).
- Keep playback and library data local.
- Avoid unnecessary network access and account requirements.

🛠️ Tech Stack

Technology| Purpose
Kotlin| Main programming language
Jetpack Compose| UI toolkit
Material 3 Expressive| Design system
AndroidX Media3| Audio playback
Room| Local database
MVVM| Architecture
Gradle| Build system

🎨 Design

Bakafy uses Material 3 Expressive, with an emphasis on:

- Expressive layouts and components.
- Dynamic color support.
- Consistent Material design patterns.
- Responsive Android interfaces.
- Accessibility and usability.

🔒 Privacy

Bakafy is designed around local music playback.

- No account required.
- No streaming infrastructure required.
- Music library stored locally.
- No unnecessary collection of personal data.

🏗️ Development

The project is currently under development.

Contributions should follow the project's "AGENTS.md" guidelines.

Build policy

Local compilation is not permitted for this project.

Builds and compilation must be performed exclusively through GitHub Actions. See the repository workflows for automated build execution.

📋 Roadmap

- [x] Project foundation and architecture
- [x] Material 3 Expressive interface
- [x] Local music library scanning
- [x] Lossless audio detection and badges
- [x] Settings hub (theme, dynamic color, audio info)
- [x] Audio playback with Media3
- [x] Playback queue
- [x] Home screen widget with playback controls
- [x] Playlists
- [x] Album and artist browsing
- [x] Room database integration
- [x] Dynamic color support
- [ ] Accessibility improvements

📄 License

Bakafy is licensed under the GNU General Public License v3.0.

See "LICENSE" (LICENSE) for details.

---

<p align="center">
  Made with Kotlin and Jetpack Compose.
</p>
