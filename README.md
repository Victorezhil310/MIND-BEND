# MIND BEND ∞ — Perceptual Optical Illusion Tap Game (v2.0)

[![Live Game Preview](https://img.shields.io/badge/Live%20Preview-Vercel-00E5FF?style=for-the-badge&logo=vercel)](https://mind-bend-five.vercel.app/)
[![Target SDK 36](https://img.shields.io/badge/Target%20SDK-36%20(Android)-76FF03?style=for-the-badge&logo=android)](https://mind-bend-five.vercel.app/)
[![License](https://img.shields.io/badge/License-MIT-FF007A?style=for-the-badge)](LICENSE)

**MIND BEND ∞ v2.0** is a 60FPS perceptual optical-illusion tap odyssey featuring morphing Infinity Loop tracks, procedural optical textures, reality-warping twists, **VS CPU AI** rival duels, Settings & Haptics, Live API / Cloud Sync, and infinite procedural stages (`1 → ∞`) across Web and Android (Jetpack Compose).

---

## Core Gameplay & Mechanics

- **3 Playable Modes**:
  - **Infinity Odyssey**: 3 Reality Shields, escalating perceptual twists, and infinite stage progression.
  - **VS CPU AI**: Race head-to-head on the same morphing track against a neural CPU AI rival orb with live quantum energy tethers.
  - **Pure Zen ∞**: Uninterrupted endless optical flow without shield loss.

- **8 Morphing Track Geometries**:
  `Orbital Ring`, `Penrose Loop`, `Tesseract Square`, `Möbius ∞ Loop`, `Dual Reality Rings`, `Hexaprism`, `Star Wave`, and `Vortex Spiral`.

- **10 Optical Illusions & 5 Procedural Textures**:
  - Illusions: `Penrose Loop`, `Fraser Vortex`, `Café Wall`, `Moiré Matrix`, `Hermann Phantom`, `Ames Paradox`, `Infinity Tube`, `Ouchi Drift`, `Kaleido Nexus`, and `Quantum Prism`.
  - Textures: `Radial Mandala`, `Scanline Lattice`, `Moiré Interference Mesh`, `Hex Lattice`, and `Voronoi Prism Shards`.

- **Perceptual Mind-Bend Twists**:
  - `Reverse Spin` (polarity-flip gates), `Ring Swap` (dual-ring teleport), `Phantom Decoys`, `Time Shear` (sinusoidal speed warp), `Troxler Ghost` (fading track), `Kaleidoscope` (4-way mirror echoes), and `Chroma Invert`.

- **Infinite Procedural Stages (`1 → ∞`)**:
  - 14 curated signature stages followed by a deterministic procedural infinity engine combining tracks, illusions, textures, and stacked twists endlessly.

- **Tactile FX & Harmonic Synth**:
  - Chromatic RGB split flashes, micro hit-stop recoil, hyperspace starfield streaks, 360° particle bursts, and Web Audio / Android `AudioTrack` pentatonic chimes + sub-bass pulses.

---

## Live Endpoints

- **Web Game**: [https://mind-bend-five.vercel.app/](https://mind-bend-five.vercel.app/)
- **Privacy Policy**: [https://mind-bend-five.vercel.app/privacy](https://mind-bend-five.vercel.app/privacy)
- **Terms of Service**: [https://mind-bend-five.vercel.app/terms](https://mind-bend-five.vercel.app/terms)
- **AdSense `ads.txt`**: [https://mind-bend-five.vercel.app/ads.txt](https://mind-bend-five.vercel.app/ads.txt)
- **Asset Links**: [https://mind-bend-five.vercel.app/.well-known/assetlinks.json](https://mind-bend-five.vercel.app/.well-known/assetlinks.json)

---

## Android SDKs & Build Configuration

- **Application ID**: `com.mindbend.optical.game`
- **Version**: `2.0` (`versionCode = 11`)
- **SDKs**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`
- **Integrated Services**:
  - **Google Play Games Services v2** (`play-services-games-v2:20.1.2`)
  - **Google Mobile Ads / AdMob** (`play-services-ads:23.1.0` — App Open, Banner, Interstitial, Native Advanced)
  - **Firebase BoM (`33.1.0`), Firebase Analytics & Cloud Firestore Sync**

### Build Signed Android App Bundle & APK

1. Copy `keystore.properties.example` to `keystore.properties` and `admob.properties.example` to `admob.properties` (never commit `keystore.properties`, `admob.properties`, or `*.jks`).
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
