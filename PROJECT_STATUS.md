# Status v0.2.0 — 2026-12-04
- Stage 1: inspected repo, confirmed write access, backup branch backup/pre-universal-20261204, documented research.
- Stages 2–5: universal web resolver, keyless Commons/MusicBrainz, Archive link, Spotify/SoundCloud official embeds, local files, playlists, theme, volume/speed and Android supported links implemented in source.
- Stage 6: fixture tests added. Live 50-query accuracy, browser/device playback, PWA installation, mobile visual QA and production link verification pending; no invented metrics.
- Stages 7–8: existing CI and Pages workflows retained. Check actual runs for results.
- Pending: React migration not needed for MVP; Android playlist parity, Commons/Archive/metadata search parity, full link metadata, robust transliteration, HLS.js/DASH web, recommendations/artist/album pages, playlist export/import, equalizer/lyrics, dependency auditing and production signing. No paid integrations enabled.
Follow-up: Openverse adapter and relevance ordering added; 50-query benchmark and HTTPS Pages smoke check configured. Benchmark does not play or download media; coverage is a candidate measure only. Verify actual CI results separately.

## v0.2.1 design and source matching
Backup: backup/pre-frontend-20261204. Prior 50-query live benchmark finished: top1 2%, top5 14%, matching candidate coverage 8%, 25 failed provider requests, no playback measured. Redesigned web UI and refreshed native palette/nav. Apple text catalog metadata and MusicBrainz related official embed links implemented; Audius official resolve. New tests and deployment verification pending. No universal commercial catalog license, no yt-dlp, no cross-device playback guarantee.

Native catalog parity: Apple song text identification in Android, external official source actions instead of fake play, catalog entries excluded from native queue. Follow-up benchmark triggered by updated benchmark script. Browser/device playback is not verified.

## v0.2.2
Reviewed srcecde/python-youtube-api README/search source; added original implementation of metadata and player diagnostics. Prior 50-query benchmark finished: 64% top1, 90% top5, 8% matching playback candidates, 16 failed requests; playback success unmeasured. New tests and deployment pending at commit. Optional Worker not deployed. Native keyless metadata added; batch filtering is web only.

Authorized audio expansion: web Archive search and Jamendo adapter added, validation tests included. Jamendo live search requires user client ID; Android parity and physical playback not verified. No paid service activated.

## v0.3.0
Reviewed GitHub android-music-player topic, Spotube plugin architecture, Musify and Retro/Symphony local playback. Backup branch pre-native-library. Native open audio adapter and local library/playlists implemented. Android build and device verification pending; web local files are session-only. No unrestricted commercial streaming.

## v0.3.1
Navidrome official upstream release v0.65.0 verified November 29, 2026. Added private server compose, isolated independent OpenSubsonic web client, Android server launch and upstream container smoke workflow. No live user server or library credentials available. Authenticated real audio playback remains unverified. Existing search and local playback retained.

YouTube Music discovery: optional private ytmusicapi adapter with authenticated search, rate limiting, memory cache, official player results. Web and Android reuse existing private search configuration. Fixture tests and dependency check configured; live upstream search and audio playback not verified. No permanent service deployed.

## v0.4.0
Backup branch pre-brave-edition. New browser UI and Android launcher. Fixture tests and deployment verification configured; physical Android handoff and background playback unverified. Private metadata backend still not deployed.
