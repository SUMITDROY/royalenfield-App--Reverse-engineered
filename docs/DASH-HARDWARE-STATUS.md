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

## Deep payload and implementation audit — 6 December 2026

Scope: 22 readable Ethernet PCAPs, the RE-196 receiver/parser and navigation
handlers, our projection/encoder implementation, the cached controller trace,
and the pinned reference's protocol documentation. We have phone-side traffic;
we do not have the Dash firmware image, its UI state machine or internal crash log.
Raw captures contain private data and remain excluded from the public repository.

### Evidence that survives rechecking

- Working navigation capture: 20 incoming 09/00 events, including 06, 07, 09,
  0A, 14 and 18. The rider confirmed the map responded.
- Startup capture: route-card TLVs, 06/0C=30, projection flags, incoming 0x0B
  entry event, 06/80/0B acknowledgement and later a 0x12 event. This is an
  actual route session, not a clean idle Home-page session.
- Labelled native Home/Navigation/Home capture: no incoming 09 events and no
  varying short 0C field identifying the native page. This does not prove that
  no hidden signal exists in firmware; it means no detector can be derived
  from the observed transitions.
- Wallpaper startup can produce 0x0B, but the later user presses were not seen
  by the actual UDP receiver/button parser. The added entry acknowledgement and
  06/0C=30 experiment did not make switching work. Do not describe them as fixes.
- The traced RE Bluetooth receiver recorded no event for the native page test.
  This does not rule out every Bluetooth channel or vendor-specific path.
- One earlier capture contains 09/06=55 notifications and corresponding 06/11
  replies. Later captures containing 09/04=AA must not be described as positive
  decoded-frame confirmations: official code replies only to 55. Visible-photo
  confirmation remains independent evidence that frames can display.

### Corrections to prior assumptions

06/08 is sourced from the official `weatherIconId`, not a verified screen selector.
06/0C=30 is used by official map zoom state, not a verified general menu-unlock
command. 0x0B is observed during projection entry, not proof of a physical button
press. An EDESTADDRREQ socket failure does not establish the cause of a Dash reboot.
The official heartbeat's advertised TLV count can differ from the parsed count;
that occurs in working captures and is not unique wallpaper corruption. A one-byte
0F/04 segment is not an encrypted bike-telemetry payload. No private 0F encrypted
instrument stream was established by this audit.

### What can actually be pursued

1. A custom projected page hosted inside a known controllable official navigation
   or media session. This can use observed button codes to change between our
   content and that session's normal view. It is an engineering candidate, not a
   tested native Home wallpaper implementation. It must not fabricate route data
   or replay a rider's old route as live guidance.
2. To identify control negotiation, use a single authenticated stationary session
   with an isolated, reversible variable: preserve the official session's live
   setup, compare the media-control context, and render a photo without replacing
   session ownership. Confirm both outgoing video and physical menu behavior.
   Do not add more guessed hex flags to the idle streamer.
3. Exact automatic native Home wallpaper needs a verified native-page signal and
   supported renderer/background command, or firmware-level changes. Neither is
   available in the current evidence. A projection event and timer cannot be
   substituted for Home detection. No firmware write/flash should be inferred
   from the user's app-level request.

The pinned cotton1234/tripper TODO explicitly leaves forwarding outside media
mode unresolved. Its wallpaper UI/gallery is not proof of native Home-only
behavior. Current subtlesayak/open-dash explicitly excludes dashboard protocol and
projection implementations. These references supply leads, not validation on the
owner's firmware.

Public references:
- https://github.com/cotton1234/tripper/blob/a33d83085d3585d20473823ed5d5c88f74cd0d83/TODO.md
- https://github.com/subtlesayak/open-dash/blob/main/README.md

## Read-only firmware research — 6 December 2026

No firmware was flashed, uploaded to the Dash, or installed. No matching vendor
firmware image was obtained, so no binary-level diagnosis is claimed.

The highest clearly identified version found in the selected public sources was
13.10, reported as a compatibility-tested version by REau. That is a community
compatibility statement, not an official latest-version declaration, nor proof
that it applies to this Guerrilla hardware/region. The older reference tested
11.63. Do not conflate phone app 10.1.x versions with Dash firmware.

Royal Enfield's public app FAQ links to its firmware-update tutorial, but the
reviewed page does not publish an authoritative latest-version matrix or binary
archive. The locally decoded RE-196 metadata request uses
`otap/otap/firmwaredownload` with firmwareDeviceType, region, vehicleVariant and
currentFotaVersion. This agrees with the independent Bear 650 research, which
reports metadata containing firmwareVersion, campaignName, firmwareUrl and
checkSum. An update query must match the actual device branch; arbitrary version
numbers from another bike are insufficient.

The independent Bear 650 firmware analysis describes a manifest plus bootloader,
application and calibration images, but does not distribute the images. It is
not a Guerrilla firmware compatibility guarantee. Its hardware/OS inferences
cannot be promoted into findings about this Dash without the matching package.
The phone's locally cached preferences/Firestore records did not yield a verified
firmware download URL in this session. No access controls were bypassed and no
update action was selected. The owner cannot read the current version right now.

Research result: firmware Home-background support, Home-page telemetry and a
firmware-level cause of the reported restart remain unverified. A newer firmware
number alone does not establish a wallpaper fix. Next read-only acquisition is
the exact installed version/hardware identity and the official model-selected
metadata/release notes; then download the matching package to the computer only,
verify its checksum, and inspect its manifest/layout/render/control paths offline.

Sources:
- https://www.royalenfield.com/in/en/re-app/
- https://murkiriel.github.io/reau/pt/index.html
- https://www.mihaiblaga.dev/reverse-engineering-royal-enfields-connected-bike-stack

The owner subsequently read the installed Dash identifier as **REICVIS1702**.
Treat this as the exact owner-reported identifier, not an independently verified
mapping to decimal “17.02” or a guarantee of a firmware branch. Exact-string web
searches did not locate an indexed matching vendor package or release notes.
The earlier public 13.10 compatibility report must not be called the latest
firmware for this bike. Matching official device/variant update metadata remains
necessary before obtaining and analysing a package. No update was initiated.
