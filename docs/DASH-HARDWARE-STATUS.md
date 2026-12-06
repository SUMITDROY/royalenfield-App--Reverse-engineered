# Guerrilla 450 hardware investigation — 23 November 2026

Native instrument customization and live ECU telemetry are not implemented.
The app wallpaper/manual odometer features must not be described as native Dash
features or bike-sourced readings.

A stationary owner-authorized session on the connected Guerrilla 450 established
actual Dash-to-phone UDP traffic. A bounded passive control capture contained 229
UDP packets, 194 incoming, with 26 recurring `0x0C` subtype/length combinations.
Most payloads were zero; a few were nonzero. These are **unmapped protocol fields**,
not validated fuel, RPM, ABS, engine temperature, speed or odometer measurements.
The official version-195 parser explicitly handles only some of these fields.
Names on unrelated cloud/vehicle DTOs are not evidence of live Guerrilla telemetry.
No field is exposed as a physical bike measurement until its unit, scale, validity,
stale handling and actual instrument correspondence are verified.

An external reference at cotton1234/tripper, commit
`a33d83085d3585d20473823ed5d5c88f74cd0d83`, describes idle H.264 image projection.
This is distinct from persistent native wallpaper/firmware customization. Its
comments about unmapped telemetry are leads, not authoritative field mappings.
No reference-project source was incorporated into the released module.

A local 30-second prototype attempted idle projection through the existing official
session/encoder. An encoder-start event was observed, but the owner reported **no
visible change**. The polling worker subsequently stalled during encoder shutdown.
The attempt was stopped by restarting RE; all prototype hooks, provider controls,
test buttons and encoder code were removed from the installed build. Local version
code 11 (`0.7.1-cockpit`) restores the known app-only implementation with a higher
version code so it updates without deleting settings. No firmware was flashed and
no ECU/odometer write command was used. Private packet captures, images and logs
remain excluded from Git.

Next evidence needed: actual numeric instrument values (or an owner-supplied clear
Dash photo), firmware version and labelled stationary captures with known controlled
state changes. A list of available icons does not establish numeric mappings.
Any additional read-only investigation should preserve the official app session;
projection changes need a bounded test and physical confirmation, not just an
encoder/API success result. Engine/ABS/fuel warnings must never be synthesized
from unverified bytes or replaced with phone/manual estimates.

## 0.7.7 bounded wallpaper retest

The replacement experiment uses a dedicated `DashWallpaperEncoder` and worker,
not the official encoder's static queues or shutdown path. It uses the existing
RE-authenticated control transport and binds video UDP to the Dash Wi-Fi network.
The projection entry sends frame-on, waits 60 ms, then projection-on. H.264 is
526 × 300 Baseline L4.1 with cached SPS/PPS bundled before keyframes and FU-A RTP
fragmentation. Protocol details were cross-checked against the locally pinned
Apache-2.0 cotton1234/tripper reference above; no claim about native firmware
wallpaper support follows from that reference.

The owner's phone passed an actual AVC surface-encoding/RTP-output/close test.
The JVM framing tests cover mixed Annex-B prefixes, SPS normalization, parameter
set bundling, sequence wrap, RTP timestamps, MTU bounds and fragmentation markers.
Neither test proves that the bike displayed the image.

Use Personalise cockpit → Test wallpaper on Dash (30 seconds), with navigation
stopped and bike stationary. A saved photo is required. The test expires after
30 seconds, has a stop button, refuses an active navigation encoder, and yields
when navigation starts. Cleanup runs on its own worker; a watchdog logs
its phase if it makes no progress for 15 seconds. Technical failures go to RE navigation diagnostics;
reason codes and frame/packet counts also go to the bridge log. The owner confirmed **Photo appears** on the bike in the 30-second test. The
streamer logged 117 frames and 232 RTP packets, followed by successful worker
shutdown; a passive capture independently observed video UDP packets to port 5000.
This verifies projected photo display on this bike, not a native instrument
background or firmware change.

Version 0.7.8 adds **Show wallpaper on Dash** and **Stop Dash wallpaper**. Showing
a photo is a manual action, capped at eight hours, and stops on navigation takeover
or loss of the Dash network/transport. It does not restart automatically after
navigation or reconnect. The extended mode uses the same tested encoder, but its
long-duration and handover behavior still require ride validation.

The navigation tile's live failure after updating the companion was an unknown
provider authority: the update stopped the service and revoked the URI visibility
grant used by the unmodified RE manifest. The companion now handles its own
package-replaced broadcast and restarts an already-enabled bridge, restoring that
grant. Renderer tests remain passing. A passive capture of actual navigation RTP was
decoded locally and contained the artwork/title/artist tile. The rider then
requested bottom-right placement; the setting was changed through the app, and
the rider confirmed **Visible on the right**. This verifies the tile on the
physical Dash in that layout. Raw captures and map images remain private.
