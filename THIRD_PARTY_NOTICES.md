# Third-party notices

- **REA**, https://github.com/morluto/rea, pinned as the `rea/` Git submodule:
  MIT, copyright 2026 morluto. Its full license remains in `rea/LICENSE`.
- **XposedBridge API 82**, https://github.com/rovo89/XposedBridge: compile-only
  API fetched from the pinned upstream Maven tree. Upstream is Apache-2.0;
  consult its LICENSE/NOTICE. API classes are not embedded in the module APK.
- **Android SDK tools/framework**: installed separately from Google/Android;
  subject to their respective SDK and upstream licenses. Not redistributed here.
- **Apple ANCS/AMS specifications**: external protocol references, not bundled code.
  https://developer.apple.com/library/archive/documentation/CoreBluetooth/Reference/AppleNotificationCenterServiceSpecification/Specification/Specification.html
  https://developer.apple.com/library/archive/documentation/CoreBluetooth/Reference/AppleMediaService_Reference/Specification/Specification.html
- **ultra** by MarcoPeretti, https://github.com/MarcoPeretti/ultra: investigation
  reference for ANCS peripheral pairing; not vendored or required at runtime.
- **LightBlue**, **KernelSU/KernelSU Next**, **LSPosed/Vector**, **Royal Enfield** and
  **Tripper Dash** are separately distributed products/projects. Their names are
  used for compatibility/setup identification. No vendor APK or firmware is
  included, and this project does not claim affiliation or their trademarks.

The root MIT license covers project-authored code, not third-party products or
user-supplied artifacts. The historical analysis tooling requires your own lawful
copies of application artifacts; those artifacts are not licensed by this repo.

- **cotton1234/tripper** (OpenDash-derived protocol reference),
  https://github.com/cotton1234/tripper at
  `a33d83085d3585d20473823ed5d5c88f74cd0d83`, Apache-2.0.
  The Java wallpaper encoder/framing/control implementation was developed against
  its documented Dash projection timing and H.264/RTP interoperability behavior.
  These new Java files are Apache-2.0: `DashWallpaperEncoder.java`,
  `DashVideoProtocol.java`, `DashWallpaperProjection.java`. See
  `licenses/tripper-reference-Apache-2.0.txt`. The reference's full application,
  third-party map SDKs and media assets are not redistributed.
