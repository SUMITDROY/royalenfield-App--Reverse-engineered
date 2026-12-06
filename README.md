# Tripper Dash: screen-off navigation and iPhone bridge

An experimental Android Xposed/LSPosed module for the Royal Enfield Tripper Dash.
Keep navigation running from Android with its screen off, and relay iPhone music
and call information through the Android phone to the Dash.

**Keep the official, originally signed Royal Enfield app installed.** This project
builds a separate companion/module APK. Re-signing the official app broke backend
account access during the investigation; that approach is not the installation path.
No Royal Enfield APKs, firmware, decompiled application sources, personal logs or
private signing keys are included in this repository.

## Royal Enfield update compatibility

Companion `0.7.8-wallpaper` supports official RE version code 196
(`10.1.27(06)`), alongside 193/195. Unknown versions stay disabled.
See [validation status](docs/RE-196-VALIDATION.md).

## Dash photo projection and navigation music tile (0.7.8)

The owner confirmed that a saved photo appeared on the Guerrilla 450 Tripper Dash
in a 30-second streaming test. Open **Personalise cockpit**, choose a photo, then
**Show wallpaper on Dash** while stationary with navigation stopped. The phone
must remain connected: this is projected video, not a persistent native
speedometer wallpaper. Stop it with **Stop Dash wallpaper**; it also stops when
navigation starts or the connection is lost, with an eight-hour session limit.
**Known hardware limitation:** joystick exit/screen switching during idle photo
projection failed in repeated owner tests. Automatic native Home-only wallpaper
is not implemented, and the reported Dash restart remains unexplained. Use the
phone Stop control; do not treat the experimental exit hooks as a working feature.
Long-duration and automatic handover validation remain pending.

The compact navigation card shows artwork, song, artist and playing/paused state.
The owner confirmed it visible on the physical Dash with bottom-right placement.
It follows the overlay enable/side settings and gives calls priority. Version
0.7.8 also restores bridge/provider access automatically after an enabled
companion is updated. See [hardware evidence](docs/DASH-HARDWARE-STATUS.md).

## App appearance (0.7)

The Android companion now supports user-picked wallpaper, built-in backgrounds,
and a custom manual odometer card with three designs, accent colours and km/miles
units. Open **Personalise cockpit** from the command centre. This changes the
Android app only; it does not alter native Dash wallpaper or the bike’s odometer.
See [appearance setup](docs/RIDER-TOOLS.md#07-app-wallpaper-and-manual-odometer).

## Rider tools update (0.5)

The companion now includes local trip/GPX history, profiles, Android contact-photo
lookup, maintenance/fuel records, parking location, configurable navigation cards,
privacy/emergency/guest tools, compatibility and redacted support export. Optional
fleet/group functionality uses the included self-hosted HTTPS relay; it is not a
preconfigured hosted service. See [RIDER-TOOLS.md](docs/RIDER-TOOLS.md) for all setup,
permission, validation and data-removal details. Android recording/contact lookup
and fleet sharing remain off until explicitly enabled. RE **193 and 195** have
explicit hook mappings; unknown versions still fail closed.

## Current status

This is a version-pinned prototype, not universal Android support.

- Screen-off navigation: reported working by the owner on the tested OnePlus 13
  and Tripper Dash after the lifecycle fix. Battery, thermal and wider-device
  behavior are not certified.
- iPhone media: ANCS/AMS pairing, metadata and command forwarding implemented;
  the owner reported the media bridge working. Physical Dash button mappings
  still need explicit validation for the call-controls update.
- Calls: a real incoming iPhone call was detected, Answer was sent and confirmed
  by an active-call state, then Disconnect was sent and confirmed by call removal.
  This verifies the bridge path, not every bike/headset button combination.
- **Known unresolved issue:** the owner reported that earphone call and music
  buttons stopped working with the earphones connected to the iPhone. The Android
  HFP channel was temporarily disconnected for an isolation test; its result is
  pending. Do not assume simultaneous headset controls are solved.
- Cover art: optional exact artist/title matching against Apple's catalog;
  downloaded artwork is not an image supplied by the iPhone. End-to-end artwork
  delivery was confirmed by the owner on the tested Dash.
- Custom native speedometer/clock wallpaper, photos fetched directly from iPhone, iPhone video
  streaming and arbitrary outbound dialing are **not implemented**.

See [testing evidence and open issues](docs/TESTING.md),
[installation](docs/SETUP.md), [build instructions](docs/BUILDING.md),
[architecture](docs/ARCHITECTURE.md) and [troubleshooting](docs/TROUBLESHOOTING.md).

## Requirements

- Original Royal Enfield Android package `com.royalenfield.reprime`, **version codes
  193 (`10.1.23(45)`) and 195 (`10.1.26(06)`)**. Hooks deliberately disable on other app versions.
- Android 12/API 31 or newer for the module; **only OnePlus 13 on Android 15/API 35
  has been used for this setup**. The optional Bluetooth compatibility hook is
  restricted to API 35. API support in the manifest does not establish device support.
- A rooted Android phone with a compatible LSPosed/Vector runtime. The tested
  installation uses KernelSU/KernelSU Next and Vector. Rooting/framework
  installation itself is outside this repository's setup automation.
- Tripper Dash and the original app's normal navigation/network permissions.
- For iPhone integration: BLE peripheral support on Android, an iPhone supporting
  ANCS/AMS, notification sharing and initial pairing through LightBlue.
- For full call state/Disconnect: the ROM must contain a working HFP client, and
  KernelSU must separately grant Superuser to **Tripper iPhone Bridge**. ADB root
  permission alone is insufficient.

## Build and install

A device-tested experimental APK and its SHA-256 are available under
[GitHub Releases](https://github.com/SUMITDROY/royalenfield-App--Reverse-engineered/releases).
Read the release notes and signing guidance before installing. CI artifacts use
new development signing keys and cannot be assumed to update an existing install.


Install Python 3.10+, JDK 17+ and the Android SDK, then:

```sh
git clone --recurse-submodules https://github.com/SUMITDROY/royalenfield-App--Reverse-engineered.git
cd royalenfield-App--Reverse-engineered
export JAVA_HOME=/path/to/jdk
export ANDROID_SDK_ROOT=/path/to/android-sdk
sdkmanager 'platform-tools' 'platforms;android-35' 'build-tools;36.1.0'
python3 scripts/bootstrap.py
python3 runtime-module/tests/run.py
python3 runtime-module/build.py
adb install -r output/tripper-screen-off-lsposed.apk
```

These commands target macOS/Linux. Windows builds are not tested; use a Linux
build environment if needed. `bootstrap.py` downloads only the pinned,
checksum-verified compile-only Xposed API. The build creates a **local development
signing key** under ignored `.local/`; maintainers can configure their own key.
A newly generated key cannot update an APK signed by someone else's key. Read
[signing and reproducibility](docs/BUILDING.md) before replacing an existing module.

In LSPosed/Vector, enable the module and select Royal Enfield. Restart Royal
Enfield after finishing any current navigation session. For optional HFP calls,
read the Bluetooth scope and rollback instructions **before enabling that scope**.
Continue with the [full setup guide](docs/SETUP.md).

## How it works

```text
 iPhone -- BLE ANCS/AMS --> Android bridge -- private IPC --> official RE app --> Dash
        -- optional HFP -> root call worker ------^
 iPhone -- call/music audio --> iPhone or headset
```

Version-pinned runtime hooks retain selected navigation/rendering lifecycle
callbacks while the Dash encoder is running and the Android display is off.
The separate BLE service publishes iPhone media/call state. Hooks in the official
app forward controls and add an optional overlay to its navigation projection.
This does not change Dash firmware or its native wallpaper.

The optional root worker uses Android's HFP client for actual call state and
per-call Answer/Disconnect. Android call audio routing is disabled, but an extra
HFP connection can still interact with iPhone/headset behavior. See the known
issue above; the repository does not claim a transparent headset experience.

## Logs and failure reports

On Android, tap **Export bridge logs**. Logs persist locally without USB and
rotate; Android may kill a process without giving it a chance to record a final
cause. Warnings about old frames or missing callbacks are observations, not proof
of an exact cause.

With an authorized USB connection:

```sh
python3 patches/export_iphone_bridge_logs.py --output output/my-bridge-report
python3 patches/export_logs.py --output output/my-navigation-report
python3 patches/check_device.py --output output/my-device-check
```

Specify `--serial` when multiple devices are attached. Private bridge file export
requires authorized ADB root; the in-app export is the fallback. Exports can
contain personal/device data from system or vendor logs. Review and redact them
before attaching to an issue. Read [privacy](docs/PRIVACY.md).

## Source layout

- `runtime-module/`: Android bridge, Xposed hooks, resources and tests.
- `patches/java/`: shared navigation diagnostics used by the module.
- `patches/export_*.py`, `patches/check_device.py`: local diagnostic helpers.
- `patches/prepare_screen_off.py`, `add_diagnostics.py`, `package_base.py`,
  `install_patch.py`: historical re-packaging experiments, **not the supported
  install route**. They require user-supplied artifacts and are retained as research.
- `iphone-companion/`: optional Swift pairing-helper source; unsigned build was
  checked, device installation was not completed. LightBlue is the tested route.
- `rea/`: pinned [REA](https://github.com/morluto/rea) investigation tool submodule,
  with its own license and installation instructions; not needed to build the module.
- `scripts/`: portable dependency/build configuration.
- `fleet-server/`: optional self-hosted fleet/group relay, manager UI and tests.
- `docs/`: setup, design, validation, privacy and known limitations.

## Contributing and license

See [CONTRIBUTING.md](CONTRIBUTING.md) for validation and issue-report requirements,
[SECURITY.md](SECURITY.md) for private reporting, and
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for dependency attribution.
Project-authored source is available under the [MIT License](LICENSE). Third-party
software retains its own license. Royal Enfield names identify the compatible
product; this project is independent and is not affiliated with Royal Enfield.
Test interactions while stationary.
