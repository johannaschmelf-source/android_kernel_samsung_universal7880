# Samsung Galaxy A5/A7 (2017) — One UI 7 Port + Custom Overclock Kernel (Exynos 7880)

**One UI 7.0 (Android 15) running on the Galaxy A5 (2017) / A7 (2017) — `SM-A520F` / `SM-A720F` — on the Exynos 7880, with a KnoxGuard framework unlock and an optional overclock kernel.**

[![Android](https://img.shields.io/badge/Android-15-3DDC84?logo=android&logoColor=white)](#)
[![One UI](https://img.shields.io/badge/One%20UI-7.0-1428A0?logo=samsung&logoColor=white)](#)
[![SoC](https://img.shields.io/badge/SoC-Exynos%207880-0a7bbb)](#)
[![Kernel](https://img.shields.io/badge/Kernel-3.18.140-E95420?logo=linux&logoColor=white)](#)
[![License](https://img.shields.io/badge/License-GPL--2.0-blue)](#license)
[![Stars](https://img.shields.io/github/stars/johannaschmelf-source/android_kernel_samsung_universal7880?style=social)](https://github.com/johannaschmelf-source/android_kernel_samsung_universal7880)

> ⭐ **If this project helps you, please star the repo** — it keeps the work on these 2017 devices alive and helps others find it.

---

## 📖 Overview

The **Galaxy A5 (2017)** officially stopped at Android 8 (Oreo). This project brings **Samsung One UI 7.0 on Android 15** to the device by porting the **Galaxy A26 Samsung GSI** on top of the actively-maintained **LineageOS 22.2 (`universal7880`)** vendor and kernel, plus a reproducible **framework-level patch that neutralises the KnoxGuard "Device Services" lock** — the single blocker that previously made modern One UI GSIs unusable on this hardware.

The A5/A7 2017 has **no Knox Guard Trusted Execution trustlet** (the hardware predates Knox Guard), so the ported client fails its integrity check and *fail-locks* the device. This repository's open patch disables only those lock code paths inside `services.jar`, so the device boots lock-free. No Samsung signing keys are used or needed.

| | |
|---|---|
| **Devices** | Galaxy A5 (2017) `a5y17lte` · Galaxy A7 (2017) `a7y17lte` |
| **Models** | SM-A520F · SM-A720F (incl. Dual-SIM) |
| **SoC** | Samsung Exynos 7880 (8× Cortex-A53) · Mali-T830 MP3 |
| **RAM** | 3 GB |
| **OS** | One UI 7.0 — Android 15 |
| **Base** | Galaxy A26 One UI 7 GSI (MysticTech) over LineageOS 22.2 |
| **Kernel** | Linux 3.18.140 (`universal7880`) — optional overclock build |
| **Bootloader** | Samsung Oreo bootloader required (e.g. `A520FXXUGCTKA`) |

---

## ✨ Features

- **One UI 7.0 / Android 15** — the full Samsung launcher, settings, blur and animations.
- **KnoxGuard unlock** — open, reproducible `services.jar` bytecode patch (via `dexlib2`). No lock codes `3010` / `8131` / `8135`.
- **Debloated** — Bixby, Facebook, AR Emoji, Samsung Pay/Wallet, DeX, SmartThings and dozens of other packages removed for a lighter system.
- **Stability fixes** — incompatible Samsung thermal (`sdhms`) and face services removed to stop reboot loops on A5/A7 hardware.
- **Hardware-key navigation** — software navigation bar disabled (`qemu.hw.mainkeys=1`), physical/capacitive keys only.
- **Modern kernel** — Linux 3.18.140 with eBPF, cgroup v2, PSI, binderfs and EROFS backports.
- **Optional Overclock Kernel** — AnyKernel3 flashable, Exynos-7880 ECT tuning *(experimental, see below)*.

---

## ✅ Working · ⚠️ Known Issues

| Working | Status |
|---|---|
| Boot / Home / Settings | ✅ |
| Display, GPU, animations | ✅ |
| Wi-Fi · Bluetooth · Audio | ✅ |
| Fingerprint · Sensors · Vibration | ✅ |
| NFC · Mobile data · GPS | ✅ |
| Google Play Store / GApps | ✅ |

| Known issue | Note |
|---|---|
| **Samsung Camera app** | ⚠️ Not working — the stock camera reads Exynos-9/A26 HAL vendor tags the Exynos 7880 does not provide. Use a third-party Camera2 app. |
| **Performance** | ⚠️ One UI 7 is heavy for a 2017 SoC; expect occasional lag in folders / quick panel. The overclock kernel helps. |
| **Some Samsung services** | ⚠️ A few Samsung apps that depend on A26-only hardware may crash silently; they are non-fatal. |
| **VoLTE / VoWiFi** | ⚠️ Experimental (inherited from LineageOS 22.2). |
| **SELinux** | Permissive (inherited from the base). |

> This is an **experimental community port** for enthusiasts and testers. Flashing is at your own risk.

---

## ⚡ Overclock Kernel Specs (experimental)

| Rail | Stock | Overclock |
|---|---|---|
| CPU (Cortex-A53) | 1898 MHz | **2002 MHz** |
| GPU (Mali-T830) | 1001 MHz | **1352 MHz** |

> ⚠️ **2002 MHz / 1352 MHz is the tested stable ceiling.** Higher CPU steps panicked under AnTuTu and higher GPU steps caused GPU resets. The overclock kernel is provided **as-is / experimental** — the stock kernel is recommended for daily use.

---

## 📥 Downloads

| Package | Where |
|---|---|
| **One UI 7 ROM** (`system` image, flash via fastbootd) | **[SourceForge](https://sourceforge.net/projects/oneui7-a5-2017/files/)** |
| **Overclock Kernel** (AnyKernel3 `.zip`) | **[GitHub Releases](https://github.com/johannaschmelf-source/android_kernel_samsung_universal7880/releases)** |
| **Kernel source** | **[This repository](https://github.com/johannaschmelf-source/android_kernel_samsung_universal7880)** |

> **The ROM is split into 8 parts** (`system_oneui7_a5.img.001` … `.008`) to fit the host's file-size limit. Download **all 8** into one folder and rejoin them into a single image before flashing:
>
> - **Windows:** `copy /b system_oneui7_a5.img.* system_oneui7_a5.img`
> - **Linux / macOS:** `cat system_oneui7_a5.img.* > system_oneui7_a5.img`

---

## 🔧 Installation

> **Important:** this ROM is flashed **over a full LineageOS 22.2 install** (it reuses LineageOS's retrofitted **dynamic partitions**). You must install LineageOS 22.2 **completely first** — not just its recovery — otherwise `fastboot flash system` fails with *"system partition size: 0 / No such file or directory"* (there is no dynamic `system` partition yet). Classic TWRP / OrangeFox do **not** support these partitions.

1. **Prerequisites** — Samsung **Oreo** bootloader + modem, OEM-unlocked bootloader, platform-tools (`adb` / `fastboot`) + Samsung USB driver on your PC.
2. **Flash the LineageOS 22.2 recovery** for `universal7880` (Odin/Heimdall), then boot straight into it.
3. **Install LineageOS 22.2 fully first:** in recovery → **Factory reset → Format data**, then **`adb sideload` the LineageOS 22.2 ZIP** and let it finish. *(This creates the dynamic `super`/`system` partitions this ROM flashes over — do not skip it.)*
4. **Reboot to recovery → Advanced → Enter fastboot** (userspace `fastbootd`; `fastboot devices` must list the phone).
5. **Flash the system image:**
   ```
   fastboot flash system system_oneui7_a5.img
   ```
6. **Reboot to recovery → Factory reset → Format data / factory reset.**
   *(Required — format `/data` from recovery, not `fastboot -w`.)*
7. **Reboot system.** First boot takes a few minutes (app optimisation).
8. *(Optional)* flash the **Overclock Kernel** AnyKernel3 zip from recovery.

---

## 🙏 Credits

- **MysticTech** — Galaxy A26 One UI 7 GSI base.
- **Option58 / filiprrs** — LineageOS 22.2 and the `universal7880` 3.18 kernel.
- **LineageOS Team** and the `android-smali` / `dexlib2` authors.
- **johannaschmelf-source** — A5/A7 port, debloat, stability fixes and the KnoxGuard framework unlock.

---

## ⚖️ Legal

This project is for **personal use on devices you own**. It uses **no Samsung private signing keys**. Samsung, Galaxy, One UI, Knox and Exynos are trademarks of Samsung Electronics; this is an unofficial, non-commercial community project and is **not affiliated with or endorsed by Samsung**. Proprietary Samsung binaries are **not** redistributed in this repository (see `.gitignore`).

## License

Kernel sources are released under the **GNU General Public License v2.0**, consistent with the upstream Linux kernel and `universal7880` sources.
