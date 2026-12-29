<p align="center">
  <img src="AudioSphere/res/drawable-nodpi/audiosphere_banner.jpg" alt="AudioSphere banner" width="100%">
</p>

<h1 align="center">AudioSphere</h1>

<p align="center">
  A standalone sound-effects, equalizer and Dolby enhancement package for custom Android ROMs.
</p>

<p align="center">
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android%20Custom%20ROMs-3DDC84?style=for-the-badge&logo=android&logoColor=white">
  <img alt="Language" src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
  <img alt="Build" src="https://img.shields.io/badge/Build-Soong%20%2F%20AOSP-4285F4?style=for-the-badge&logo=android&logoColor=white">
  <img alt="License" src="https://img.shields.io/badge/License-Apache--2.0-blue?style=for-the-badge">
</p>

## Overview

**AudioSphere** is a privileged system application and audio-effect controller
designed for AOSP-based custom ROMs. It combines intelligent sound modes,
device- and scene-aware profiles, a 10-band equalizer with curve and slider
editors, spatial audio controls and the Dolby Volume Leveler in a modern
Jetpack Compose interface with light and dark themes.

The package is device-agnostic and integrates cleanly into a ROM through its
product makefile. It is intended for custom ROMs that ship the OPlus/Sony Dolby
audio effect stack and spatializer support.

## Features

- **Sound modes**: Intelligent, Enveloping, Fidelity, Games and Custom.
- **Sound profiles**: Auto, Standard, Video, Music, Gaming, Spoken word and
  Short video.
- **10-band equalizer** with interactive frequency curve, per-band sliders,
  Band Tuner, presets and JSON preset import/export.
- **Sound signature orb** that visualizes the active profile in real time.
- **Spatial audio** controls and speaker rotation support.
- **Dolby Volume Leveler** integration through the Dolby DAP CPDP interface.
- **Enhance sound** option and automatic output-device detection for speaker,
  headphones and Bluetooth.
- **Light and dark themes** with a frosted-glass UI and full localization.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/light-main.png" width="270" alt="AudioSphere light theme main screen"><br><sub>Light · Main</sub></td>
    <td align="center"><img src="docs/screenshots/light-equalizer.png" width="270" alt="AudioSphere light theme equalizer curve"><br><sub>Light · Equalizer curve</sub></td>
    <td align="center"><img src="docs/screenshots/light-sliders.png" width="270" alt="AudioSphere light theme sliders and enhancements"><br><sub>Light · Sliders &amp; enhancements</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/dark-main.png" width="270" alt="AudioSphere dark theme main screen"><br><sub>Dark · Main</sub></td>
    <td align="center"><img src="docs/screenshots/dark-equalizer.png" width="270" alt="AudioSphere dark theme equalizer curve"><br><sub>Dark · Equalizer curve</sub></td>
    <td align="center"><img src="docs/screenshots/dark-sliders.png" width="270" alt="AudioSphere dark theme sliders and enhancements"><br><sub>Dark · Sliders &amp; enhancements</sub></td>
  </tr>
</table>

## Compatibility

AudioSphere is built for **AOSP-based custom ROMs** and is not tied to any
specific device tree. To operate correctly, the ROM should provide:

- The AudioSphere audio effect (`41f6c0f4-5d8f-11ec-bf63-0242ac130002`).
- A compatible Dolby DAP audio effect (`9d4921da-8225-4f29-aefa-39537a04bcaa`)
  for the Dolby Volume Leveler, such as the OPlus/Sony Dolby or LunarisDolby
  stacks.
- Spatializer support with `ro.audio.spatializer_enabled=true` and
  `ro.audio.monitorRotation=1`.
- The `ax_compose` Compose theme module and the AndroidX Compose libraries
  declared in `AudioSphere/Android.bp`.

On ROMs with a different Dolby or audio-effects stack, adapt
`AudioSphereEffect.java` and `DolbyEffect.java` to the effect UUIDs and
parameters exposed by that stack.

## Integration

`vendor/sony/dolby/sonydolby.mk` inherits the AudioSphere product makefile, so
the device `device.mk` only needs to inherit the Sony Dolby makefile:

```make
$(call inherit-product, vendor/sony/dolby/sonydolby.mk)
```

The AudioSphere makefile adds the privileged platform app `AudioSphere` and
the spatializer properties required by the effect controller.

## Project structure

```text
AudioSphere/
├── AudioSphere.mk                 # Product makefile (app + spatializer properties)
├── AudioSphere/
│   ├── Android.bp                 # Soong app and permission module definitions
│   ├── AndroidManifest.xml
│   ├── privapp-permissions-audiosphere.xml
│   ├── proguard.flags
│   ├── src/org/lineageos/audiosphere/
│   │   ├── audio/                 # Controller, effect wrappers and app profiles
│   │   ├── ui/                    # Compose screen, scaffold and theme
│   │   ├── SoundEffectsActivity.kt
│   │   ├── AudioSphereService.kt
│   │   └── BootCompletedReceiver.kt
│   └── res/                       # Localized strings, icons, banner and XML profiles
└── docs/screenshots/              # Light and dark theme screenshots
```

## Credits & authorship

- **AudioSphere** — created and maintained by **franlop77**.
- **Dolby integration** — the Dolby effect implementation and Dolby Volume
  Leveler support were created by **franlop77**.
- Built for AOSP-based custom ROMs, with thanks to the LineageOS and Android
  open-source communities.

## License

Licensed under the **Apache License 2.0**. See the SPDX headers in the source
files for details.

Dolby, Dolby Atmos and the Dolby logo are trademarks of Dolby Laboratories.
