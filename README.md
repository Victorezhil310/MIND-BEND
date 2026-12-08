# MIND BEND ∞ — Perceptual Optical Illusion Tap Game (v3.0)

[![Live Game Preview](https://img.shields.io/badge/Live%20Preview-Vercel-00E5FF?style=for-the-badge&logo=vercel)](https://mind-bend-five.vercel.app/)
[![Target SDK 36](https://img.shields.io/badge/Target%20SDK-36%20(Android)-76FF03?style=for-the-badge&logo=android)](https://mind-bend-five.vercel.app/)
[![License](https://img.shields.io/badge/License-MIT-FF007A?style=for-the-badge)](LICENSE)

**MIND BEND ∞ v3.0** is an ad-free, 60FPS perceptual optical-illusion tap odyssey built for **Mobile & PC**, featuring 14 morphing track geometries, 16 optical illusions, 5 procedural textures, **VS CPU AI** rival duels, Ascension Tiers (`TIER I → TIER ∞`), and infinite procedural stages (`1 → ∞`) across Web and Android (Jetpack Compose).

---

## Core Gameplay & Features

- **3 Playable Modes**:
  - **Infinity Odyssey**: 3 Reality Shields, escalating perceptual twists, and infinite Ascension Tiers.
  - **VS CPU AI**: Race head-to-head on the same morphing track against a neural CPU AI rival orb with live quantum energy tethers.
  - **Pure Zen ∞**: Uninterrupted endless optical flow without shield loss.

- **14 Morphing Track Geometries & 16 Optical Illusions**:
  - Tracks: `Orbital Ring`, `Penrose Loop`, `Tesseract Square`, `Möbius ∞ Loop`, `Dual Reality Rings`, `Hexaprism`, `Star Wave`, `Vortex Spiral`, `Infinity Knot ∞`, `Hyper Butterfly ∞`, `3D Hyper-Loop`, `Cosmic Rose ∞`, `Helix Infinity`, and `Hyper-Star 8`.
  - Illusions: `Penrose Loop`, `Fraser Vortex`, `Café Wall`, `Moiré Matrix`, `Hermann Phantom`, `Ames Paradox`, `Infinity Tube`, `Ouchi Drift`, `Kaleido Nexus`, `Quantum Prism`, `Zöllner Warp`, `Ebbinghaus Pulse`, `Sacred Torus ∞`, `Neon Mandala ∞`, `Chroma Checker`, and `Gravity Well ∞`.

- **Animations, Effects & Mobile + PC Controls**:
  - Center 3D rotating Tesseract core, beat resonance pulse rings, orbiting combo micro-satellites (`3x+`), chromatic RGB splits, hyperspace warp streaks, and Web Audio / Android `AudioTrack` pentatonic synth + haptics.
  - **Mobile**: Safe-area insets, zero-delay touch input, hardware haptic vibration, and comfort/reduced-motion toggle.
  - **PC / Keyboard**: `Space` / `Enter` / `Up` / `W` to Phase Lock & Start, `Esc` to return to Start or close Settings, `M` to Mute, `1/2/3` to switch modes.

---

## Live Endpoints

- **Web Game**: [https://mind-bend-five.vercel.app/](https://mind-bend-five.vercel.app/)
- **Live Status API**: [https://mind-bend-five.vercel.app/api/status](https://mind-bend-five.vercel.app/api/status)
- **Privacy Policy**: [https://mind-bend-five.vercel.app/privacy](https://mind-bend-five.vercel.app/privacy)
- **Terms of Service**: [https://mind-bend-five.vercel.app/terms](https://mind-bend-five.vercel.app/terms)
- **Asset Links**: [https://mind-bend-five.vercel.app/.well-known/assetlinks.json](https://mind-bend-five.vercel.app/.well-known/assetlinks.json)

---

## Android SDKs & Build Configuration

- **Application ID**: `com.mindbend.optical.game`
- **Version**: `3.0` (`versionCode = 12`)
- **SDKs**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`
- **Integrated Services**:
  - **Google Play Games Services v2** (`play-services-games-v2:20.1.2`)
  - **Firebase BoM (`33.1.0`), Firebase Analytics & Cloud Firestore Sync**

### Build Signed Android App Bundle & APK

1. Copy `keystore.properties.example` to `keystore.properties` (never commit `keystore.properties` or `*.jks`).
2. Run:

```powershell
.\gradlew.bat bundleRelease assembleRelease
```

Outputs are written to `app/build/outputs/bundle/release/app-release.aab` and `app/build/outputs/apk/release/app-release.apk`.

### Run Local Web Server

```powershell
python -m http.server 3464 --bind 127.0.0.1
```

---

## License

Licensed under the MIT License.
