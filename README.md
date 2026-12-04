# Jamify (EchoFlow Music)

An independent Android and web music discovery MVP. Streams authorized audio from Audius and radio, and uses a visible official YouTube embedded player. No media is hosted here.

## Run
- Android: Java 17, SDK 35, Gradle 8.9. Run `gradle -p android assembleDebug`.
- Web: `python3 -m http.server 8080 --directory web`.
- YouTube title search requires a restricted API key; direct video links do not. Keys remain in session. Never commit an unrestricted key.

## Deployment
Use GitHub Actions for the debug APK and Settings > Pages > GitHub Actions for the web. Debug builds are for testing only.

## Limitations
No guarantee of catalog or streaming availability. YouTube foreground playback only, with provider ads and restrictions intact. Browser background behavior varies. Android sleep timer is activity-scoped. Advanced lyrics, playlists, equalizer and recommendations are pending. Native compilation and device tests must be verified separately. Web uses lightweight JS rather than React.

## Architecture
Search providers → audio player (Media3 or Web Media Session) or visible YouTube embed → local favorites/history.

## Search upgrade (0.1.2)
- Type a song or artist to see matching song/artist metadata from the iTunes Search API (India storefront). Suggestions are not Google popularity rankings and are not playable audio. Web also suggests matches from existing local library/results. Requests are debounced, rate limited and cached in memory.
- Ranked results prioritize exact title, artist, word coverage and near-spelling matches; radio is lower for song queries. Actual provider matching still limits results.
- Use the explicit Google video search link without an API key. Copy a YouTube video URL back into the app to play it with the official player.
- Optional website Google Programmable Search: create a search engine at https://programmablesearchengine.google.com/ for relevant music/video domains, enable autocomplete in its control panel, then enter the public engine ID in Settings. This is site-specific Google search, not the entire Google web autocomplete feed. Android uses the browser Google discovery link.
- For direct YouTube catalog results inside the app, configure a restricted YouTube Data API key.

## Search coverage update (0.1.3)
YouTube search now targets India, syndicated/embeddable videos, and retries without the music category when no result exists. Optional private web-search service in `search-worker/` uses official YouTube or Brave web search to return video IDs for official in-app playback. Deployment and keys are required; no provider keys are included. Android accepts shared YouTube links. Without a configured search provider, commercial music discovery is still limited; use the explicit Google/YouTube discovery links. Brave Search credits are subject to the provider's conditions. No full catalog or playback guarantee.

## Universal discovery v0.2.0
Web: keyless MusicBrainz metadata and licensed Commons audio search, SoundCloud/Spotify official link embeds, Internet Archive licensed link resolution, direct authorized audio, local files, playlists, theme, volume and speed. Android retains native Media3 and adds Spotify/SoundCloud/direct link playback candidates. See PROVIDERS.md and PROJECT_STATUS.md for precise limits. No catalog or device playback guarantee.

Openverse extends keyless open music discovery; exact metadata matches can rank ahead of unrelated playable candidates. Automated benchmark workflow records real provider search results for 50 queries (no audio download or fake playback metrics).

## v0.2.1
Original red-accent compact music interface, mobile bottom navigation and desktop sidebar. Apple catalog text metadata links (no Apple previews/artwork), MusicBrainz linked provider player lookup and official Audius URL resolver. Search favors catalog identity and demotes explicitly marked alternate versions unless requested. YTDLnis-inspired single search/link entry, no yt-dlp extraction. Prior 50-query baseline: top1 2%, top5 14%, matching playback candidates 8%; not playback verification. New benchmark pending.

Android now includes text-only catalog song matches with official source links, and filters metadata out of its audio queue.

## v0.2.2 YouTube metadata and diagnostics
Known video links attempt public oEmbed metadata (browser CORS can prevent it; optional private Worker provides a metadata-only route). Android uses native HTTPS. Configured YouTube search batches video details to filter nonembeddable, regional and age-restricted candidates. Catalog results can request official linked players using MusicBrainz relations or configured search. Player errors explain restrictions. No unrestricted streaming or extraction. Prior live benchmark: 64% top1, 90% top5, 8% matching playback candidates; no playback measured.

## Authorized audio expansion
Web now offers on-demand Internet Archive open-license item search with a second file/license check, plus an optional Jamendo adapter using your own client ID for noncommercial use. No media tags are removed, no stream extraction or bypass. No guarantee that popular commercial recordings exist in these catalogs.

## v0.3.0 native music library
Retro/Symphony-inspired optional local audio library via Android system document picker, persisted read grants and native tag reading. Liked/recent/device/playlist views, named playlists, track removal and audio-only filtering. Native Openverse music search adds declared open-license audio and attribution. Web supports multiple local files in memory and audio-only filtering. Online commercial coverage is still limited; no extraction. No third-party app code copied.

## v0.3.1 private music server
Actual upstream Navidrome v0.65.0 Docker backend and original frontend are configured under private-server/. Independent OpenSubsonic web client at private.html supports authenticated library search, album browsing, favorites, playlist browsing and native HTML audio. Android settings can open the original server UI. Server installation, admin setup and your own library remain required. No server is hosted by GitHub Pages. See private-server/README.md.

Optional unofficial YouTube Music metadata bridge in music-discovery/: actual ytmusicapi songs search, existing web/Android private-search settings, no extraction. Requires an authorized Python host, not deployed on Pages.

## v0.4.0 Browser edition
New independent music discovery UI and Android launcher with explicit Brave handoff to original music websites. Optional existing metadata service, no backend required for search links. Previous UI at legacy.html and Android Settings > Classic music player. No browser modification or guaranteed background playback. Official Brave documentation: https://brave.com/whats-new/android-youtube-improvements/.
