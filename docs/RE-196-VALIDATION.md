# Royal Enfield 196 compatibility — 6 December 2026

Connected phone: official app version code 196, version `10.1.27(06)`. The previous
module intentionally logged `UNSUPPORTED_VERSION 196`; RE forwarding/navigation
hooks were disabled while its separate BLE/HFP service continued independently.

Companion `0.7.2-re196` (code 12) adds explicit mappings: encoder `xqc`, wrapper
`hlg`, manager `evg`, call formatter `ob2`, media receiver `ivg`. Service button
methods remain U/y/r/e0/Z with the checked prior playback/volume semantics. The
Fragment base lifecycle callbacks, navigation pause/stop/resume paths, bitmap
callback and encoder start/stop contracts were compared locally against 195.
Unknown versions still fail closed. No official APK was repackaged or resigned.

Validated:
- Exact declared method contracts for 193, 195 and 196.
- JVM fragmented ANCS/action guard tests.
- Four isolated on-device suites: overlay, call state, ride data/GPX/privacy/safe
  restore/support export, and appearance/odometer units/wallpaper fallbacks.
- Fleet server's four role/group/retention/deletion/HTTP authorization tests.
- Companion update installed without clearing user data.
- Runtime `RUNTIME_HOOKS_READY_VERSION_196` and `IPHONE_BRIDGE_HOOKS_READY` observed.

Incomplete live validation: official app displays “Looks like you're in a new
region! Please sign-in again to continue.” User sign-in is required before testing
navigation and Dash map delivery. Phone/RE IPC, system Wi-Fi association and an
existing RE foreground service do not certify physical Dash delivery. The companion
update temporarily disrupted BLE service discovery; recovery was attempted by
restarting the service. Live readiness must be checked separately after pairing.
No real calls were initiated, answered or terminated during these isolated tests.

Screen-off navigation on 196, real iPhone call/photo flow, bike joystick/headset
buttons, automatic startup, actual GPS track, deployed fleet/group use and real
export-picker workflows remain pending. Location permission had expired at the
start of the session and must be granted through the app for live recording.
Native bike wallpaper and validated fuel/RPM/ABS/odometer telemetry remain absent;
this compatibility update does not implement those features. Private APK extracts,
logs, captures, screenshots and test results stay under ignored local directories.
