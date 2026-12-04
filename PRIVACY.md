# Privacy
EchoFlow does not require an account or operate its own analytics service. Favorites and recent selections are stored on your device; use Settings to clear them. Search queries, network identifiers and playback requests are sent to the selected third-party providers, which have their own privacy policies. YouTube embeds may use cookies and show advertising. API keys are session-only; do not enter unrestricted keys. No media is downloaded or cached by the service worker. The offline cache contains application assets only.
Typing in the search box may send partial search terms to Apple's iTunes Search API for song/artist suggestions. Optional Google search sends queries to Google. No Apple audio previews or artwork are used for suggestions. The public Google engine ID is stored locally if configured.

Optional private search service receives submitted queries and a private access token; it forwards queries to configured YouTube or Brave Search APIs. Provider keys stay on the service. No media is proxied. Web configuration is session-only. Android can receive YouTube URLs explicitly shared by the user.

Universal search sends submitted terms to MusicBrainz and Wikimedia Commons. Explicit Archive links fetch metadata from archive.org. Spotify and SoundCloud widgets contact their providers only when opened. Local audio is not uploaded or persisted; recent queries and playlist metadata stay in browser local storage. Direct URLs are not persisted by the new web playback flow. Provider cookies and login restrictions remain intact.

Search also sends submitted keywords to Openverse. Openverse audio comes directly from its declared source, subject to that source's privacy and availability.

Submitted search terms may also query the Apple iTunes catalog for text metadata and store links. MusicBrainz linked-player lookup occurs only on explicit request; no third-party embed is loaded until the user opens a player.

Android now also queries the iTunes catalog for submitted search text. Catalog matches are metadata only, with external official source links; no Apple audio or artwork is fetched for playback.

Pasted YouTube video IDs may be sent to public oEmbed, and configured YouTube Data API for metadata checks. Optional private search service may forward only a validated video ID to oEmbed. No returned HTML is injected. On-demand catalog linked-player lookup may query MusicBrainz with song and artist.

Explicit open music searches send search terms to Internet Archive; optional Jamendo search sends query and user-supplied client ID to Jamendo. The ID is stored only for the browser session. No metadata is stripped and audio is not cached.

Android local audio is optional, selected via system document picker. Read grants, URI and tag metadata persist on device; files are not uploaded. Native Openverse search sends submitted text; credits and license remain visible. Browser local files are temporary object URLs, never uploaded by this feature.

Private library page sends credentials only to the user-selected HTTPS Navidrome server, with metadata calls via POST and stream/artwork keys in URLs per API. Keys are in page memory, not persisted. No third-party scripts on private page; no referrer. Server/proxy logs may retain URL keys; restrict logs and revoke keys as needed.

If enabled, private music metadata queries go to the user-selected server and YouTube Music. No YouTube account cookies collected. No stream URLs returned. Token is session-only.

Browser edition stores saved links locally, optional service credentials in session only. Browser/provider manage playback independently.
