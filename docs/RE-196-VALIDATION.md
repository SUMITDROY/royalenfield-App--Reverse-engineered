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

## 0.7.3 media availability correction

The owner reported missing music banners on native and map screens. The bridge
received title/artist and invoked RE's metadata method, but it did not explicitly
send the separate `05/17` music-availability flag used by official media-controller
initialization. The forwarding path now publishes availability when an active
bridge has media metadata, clears it when unavailable, and refreshes presence at
10-second intervals while connected. It does not assert iPhone playback is active
merely because metadata exists. This is distinct from native display confirmation.
A bounded passive capture confirmed outgoing `05/17 = 55` after recovery of BLE;
physical display confirmation remains pending. A projected map card still requires
an active navigation encoder; the observed encoder was stopped during diagnosis.
Protocol tests check length, TLV on/off values and fresh-buffer isolation. No
telemetry/wallpaper functionality was added by this fix.

The owner subsequently reported neither banner visible after the availability
change. A follow-up local build (code 14, `0.7.4-media-test`) retries unchanged
metadata at 10-second intervals to handle connection/screen transitions. A second
bounded capture observed both `05/17=55` and `05/0D` metadata on the wire. This
establishes outgoing forwarding only: native display remains unresolved. The
reported iPhone playback state was paused, and navigation encoder state stopped;
active-playback and map-overlay display still need physical testing. The previous
availability change is therefore not recorded as a successful banner fix.

## Artwork investigation and 0.7.5 corrections

Git history confirmed `ArtworkLookup.java` was byte-identical to the initial
published implementation before this investigation. No removed iPhone-image
transport was found in committed history. There were two delivery weaknesses:
art version was consumed before an image read succeeded, and native metadata used
the same cached bitmap held for the navigation overlay. The hook now retries a
missing/recycled bitmap without waiting for a new version and supplies an independent
native bitmap. An isolated device test passed retry and native-recycle ownership.
A user-triggered lookup retry is available. Failed lookups can retry on later
metadata events rather than remaining permanently keyed to a failed attempt.

Catalog search now tries the phone's network/locale storefront plus US fallback,
examines up to 50 results, and tolerates explicit official-video/audio/lyrics label
suffixes while still requiring the same normalized title and artist. Live/remix
edition differences and publisher-vs-artist mismatches are not fuzzy-matched.
Protocol/matching tests passed formatting, Unicode, edition/artist isolation and
storefront validation. Missing YouTube catalog matches remain an honest limitation;
this is catalog art, not the exact iPhone thumbnail.

Real Apple Music test: owner played “Endhar Hobo Nuware” / Zubeen Garg. The bridge
logged `ARTWORK_CATALOG_MATCH_READY`, followed by RE hook
`IPHONE_ARTWORK_IPC_LOADED`. The Dash transport was disconnected at that moment;
physical cover display must still be confirmed after reconnect. No user-selected
image or private phone data is included in the repository.

### 0.7.6 navigation music tile

The rider confirmed that cover art appeared with 0.7.5. Version 0.7.6 retains that delivery path and adds explicit Now Playing/Paused status to the compact navigation tile, alongside cover art, title and artist. Left/right placement and call priority remain supported. The on-device renderer test passed, including original-frame preservation, left placement and call priority. Installed on the connected phone; the RE process must reload the module before the updated tile is visible. Physical Dash rendering remains pending.

Fullscreen artwork on the native Music screen is not implemented. The inspected RE 196 formatter sends album art through the existing native image channel; no verified size/layout command or reliable Music-screen selection event has been established. The failed idle projection experiment must not be represented as a working fullscreen mode.


### 0.7.8 wallpaper and bridge recovery

A real 30-second idle projection test displayed the selected photo on the rider's
Dash (owner response: “Photo appears”). The independent encoder logged 117 input
frames / 232 RTP packets and completed shutdown without stalling the bridge.
The device AVC/RTP test and JVM packetization tests passed. The compact renderer
test passed on the phone again. The enabled bridge restarted automatically after
package replacement, restored RE provider visibility, reconnected AMS/ANCS/HFP,
and loaded artwork. The actual navigation RTP stream was decoded privately and contained the tile.
After moving the saved overlay setting from left to right through the UI, the
owner confirmed “Visible on the right” on the physical bike display.

Normal wallpaper start/stop controls use that stream with an eight-hour cap,
connection checks and navigation takeover. They do not modify instrument firmware
or auto-resume a stopped session. Extended-duration testing remains pending.

### 0.7.9 translucent cards

The renderer now composites a translucent dark background over navigation even
when an older saved colour was opaque. Rider tools → Navigation overlay → Tile
transparency offers light glass, balanced glass (default) and high contrast.
Bottom-right placement remains saved. The call card uses a caller avatar/photo,
prominent caller name, short call-phase label and separate available action chips.
The current bike-button selection has a border and chevron; no touch capability
is implied. Active calls show the available disconnect action. Unavailable remote
actions are not synthesized.

On-device rendering tests passed for background blending, legacy colours,
caller-photo placement, incoming/active state rendering, source preservation,
Unicode, dimensions and call priority. Generated previews use a synthetic map
and fictional contact, not a real call. The signed 0.7.9 companion was installed
and RE reloaded after the rider stopped navigation. AMS/ANCS/HFP and artwork
recovered. Physical appearance of the redesigned call card remains to be checked
on the next real incoming call; this styles the projected overlay, not the
firmware's native call screen.


A subsequent real incoming-call test was passively captured from outgoing video
and decoded locally. The actual frame contained the translucent bottom-right
incoming-call card, caller name, initial avatar, separate Answer/Decline controls
and selected Answer indicator. The long name was ellipsized. No caller photo was
present in that frame; no reason for the missing photo was established. No call
action was invoked during this inspection. HFP ringing and call clearing were
observed in logs. This confirms transmitted content; the bike display was not
photographed. Raw call/video/map data remains private and excluded from Git.

### 0.7.10 duplicate call surface fix

The rider's physical Dash photo revealed a native firmware Incoming Call panel
covering the custom projected card. Passive video captures cannot show this
firmware layer and therefore did not establish an unobstructed physical layout.

The bridge now selects one call presentation. During active navigation with an
enabled, healthy overlay it clears the native display status and retains the
custom card. Bridge/HFP call state and action handling are unchanged. A short
first-frame grace avoids flashing the native panel on initial ringing; a stale
or mismatched custom frame restores native presentation after that grace.
Native alerts remain outside navigation and when the custom overlay is off or
failed. JVM presentation-policy tests and RE-196 hook-contract checks passed.
Installed on the phone; physical retest remains pending.

### 0.7.11 post-call notification text

The rider confirmed the duplicate native call popup fix works. A subsequent
locked-phone report identified raw `com.apple…` text after call completion.
The non-call ANCS renderer previously prepended the bundle identifier even when
iOS provided no title. Notifications with empty or identifier-only titles are
now ignored, recognized apps have human-readable labels and other apps use
“iPhone”. Removing an ANCS notification clears its matching displayed alert.
JVM notification-format tests passed. Installed without restarting active RE
navigation; the locked-phone post-call sequence still needs physical retesting.
Joystick call/music routing during full navigation remains a separate unresolved
item; this update does not claim to fix it.

### 0.7.12 caller ID latency

Incoming ANCS requests now take priority over queued ordinary notifications (an
already outstanding request is not unsafely interrupted). Android contact lookup
retrieves a name alongside the existing caller-photo lookup and ties its result
to the current HFP call token. It can show a local name without waiting for iOS
notification attributes. Existing contacts permission, caller-photo opt-in and
privacy gating apply. Unknown numbers still show the number; iPhone-only names
remain dependent on iOS delivery. RE bridge polling is reduced to 250 ms on next
RE restart. On-device call-state/action-isolation tests passed and 0.7.12 was
installed. No measured before/after real-call latency is claimed yet.

### 0.7.13 wallpaper exit controls

Photo projection previously kept sending frame heartbeats when the rider tried
to switch Dash screens. RE-196's verified joystick TLV dispatcher now cancels the
wallpaper worker on any valid button event without consuming it. RE continues
normal dispatch/acknowledgement. Incoming calls also cancel wallpaper. Existing
cleanup sends projection-off, and the same request cannot auto-restart. A first
press may exit projection; a second may be necessary for the destination screen.
This does not turn wallpaper into a native instrument background. The added
parser signature passes the original APK contract check. Installed; RE restart
and physical switching verification remain pending.

### 0.7.14 wallpaper startup cancellation

Two failed starts showed joystick dispatch during codec startup, before any video
packet. The 0.7.13 exit hook cancelled both sessions and the empty-stream check
misreported them as encoder failures. Exit controls now arm one second after the
first encoded packets. Cancellation/navigation takeover with zero packets is not
reported as an encoder failure. Build and RE-196 contract check passed; installed
and reloaded while navigation was inactive. Physical startup/exit retest pending.

### 0.7.15 wallpaper receive-path exit

The owner reported an automatic Dash restart followed by failed screen switching.
Logs show EDESTADDRREQ on a video send in one session, and continued frame progress
without a joystick-yield event in a later session. This does not establish the
cause of the firmware restart. The wallpaper session was stopped, not restarted.

Exit detection now observes incoming DatagramSocket control payloads from the
Dash directly, using the captured eight-byte incoming envelope and 09/00
single-byte button TLV. It no longer depends on NavigationRoot's parser being
registered while idle. Buffers and RE event dispatch are untouched. Video sends
explicitly include the destination address/port. Build passed and the updated
module was installed/reloaded. No new wallpaper session was started by the agent;
physical exit behavior and restart cause remain unverified.

Live wallpaper exit capture after the repeated failure contained 189 incoming
control packets and no 09/00 button events during the requested joystick test.
Thus an Android callback hook alone is not established as a solution. The stream
was stopped. A draft alternate receiver hook was not installed and was discarded.
Projection-mode control negotiation/other transport paths require investigation;
the joystick exit feature must be treated as non-working on this tested session.

### 0.7.17 entry acknowledgement investigation

Version 0.7.16 traced the actual RE-196 `xfm.k` UDP receiver, `yfm.Q`
button dispatch and Bluetooth `ck1.m` packet shapes. During the bounded test,
09/00 code 0x0B arrived at startup on both raw UDP and parsed paths. No later
button event was recorded; the owner reported wallpaper remained. The worker
expired after 30 seconds and closed cleanly.

The official NavigationRootFragment.J0 handler sends 06/80/0B for that entry event.
Version 0.7.17 now explicitly acknowledges it once through the existing transport,
without treating it as an exit press. Actual later button codes can cancel the
stream. The trace contains only event types/lengths/codes, not Bluetooth payloads.
Build and explicit receiver hook contracts passed. Installed/reloaded for a
bounded physical retest; this is a hypothesis under test, not a verified exit fix.

The 0.7.17 bounded retest logged WALLPAPER_ENTRY_ACK_SENT, followed by
119 frames / 299 packets and clean timeout shutdown. No later joystick event
appeared in the traced Wi-Fi/button/Bluetooth paths. The owner again reported
buttons do not work. Entry acknowledgement is therefore insufficient and is not
a verified fix. A known-working official navigation control session is required
for a comparative setup trace; no additional guessed commands were sent.

### 0.7.18 bounded zoom-control setup test

A capture beginning before official navigation startup showed 06/0C=30 before
projection entry, route-card setup, entry event 0x0B/ack, then projection-on.
Earlier working navigation also produced 20 joystick events. The 06/08 difference
was traced to `weatherIconId` and ruled out as a control fix. Official map code
uses 06/0C=30 when zoom is available in both directions. The test build adds that
observed command before wallpaper entry. This is a hypothesis, not an established
screen-switch command; route data is not fabricated or replayed. Build and RE-196
hook-contract checks passed. Installed/reloaded for an owner-operated 30-second
stationary test; result pending.

### Native Home screen detection check

The owner's labelled Home → right to Navigation → Home Wi-Fi capture showed no
09 button event or changing short telemetry field identifying those transitions.
Version 0.7.19 enabled a two-minute packet-shape trace in RE-196's Bluetooth
`ck1.m` receiver even with wallpaper stopped. The owner repeated the transition
during the trace; zero Bluetooth receive events were logged, and no hook setup
failure was found. This is evidence only for the traced receiver/session, not
proof that all firmware/transport variants lack a screen signal. No native Home
state detector was established. Automatic Home-only wallpaper remains unimplemented.

Further reference review: the locally pinned cotton1234/tripper TODO explicitly
lists joystick forwarding outside media mode as unresolved, despite documenting
idle wallpaper gallery controls. It must not be cited as proof of automatic
native Home-only wallpaper support. The phone's available cached HCI trace was
read privately; it contained classic ACL/signalling traffic but no decoded fixed
ATT-channel packets in this capture. This does not establish a Home-state signal
or rule out every Bluetooth transport. No firmware interface or native Home
background command has been verified. Raw controller traces stay private.

### 0.7.20 official-session photo view (alternative under test)

A separate bounded photo view replaces pixels in the official encoder's existing
frame callback. It starts no encoder, socket or projection control sequence and
requires an already-active RE full-map session. The live RE route/instrument
panels are retained; no guidance data is fabricated. It covers the projected map
for at most 30 seconds while stationary, explicitly labelled PHOTO VIEW.

The RE-196 parsed button callback exits locally before normal dispatch, without
consuming the event or altering RE's acknowledgement/action. Calls, projection
ending, expiry, Return to map and image/frame errors also exit. A cancelled
request is not revived by stale provider snapshots. Unknown/unsupported versions
refuse the view. Native Home auto-start/return is not implemented.

The on-device renderer test passed photo fill, dimensions, source preservation
and missing-image/invalid-size fallback alongside the existing translucent-card
suite. RE-196 exact hook-contract checks passed and the APK built. This is not
physical switching verification; installation/reload awaits the rider stopping
navigation. Legacy idle projection remains labelled unresolved in the UI.

Physical 0.7.20 test passed: the rider reported the photo appeared inside
navigation and a joystick press returned to navigation. Logs independently show
HOSTED_PHOTO_REQUESTED at 18:53:30, READY/FRAME_SUBMITTED immediately afterward,
and HOSTED_PHOTO_BUTTON_EXIT at 18:53:48. This verifies the bounded official-session
photo view and its button exit on this bike. It does not establish native Home
wallpaper or automatic return when the rider visits Home.
