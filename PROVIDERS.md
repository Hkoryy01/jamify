# Providers
| Provider | Web | Android | Restrictions |
|---|---|---|---|
| YouTube | official search (key), link embed | same | visible foreground only, provider ads/availability |
| Audius | existing search and audio | existing | provider API/track access, no guaranteed catalog |
| Radio Browser | existing HTTPS stations | existing | station availability and format |
| MusicBrainz | search metadata only | not integrated | rate limit, not audio |
| Wikimedia Commons | keyless audio file search, explicit CC BY/BY-SA/CC0/PD-mark metadata | not integrated | attribution/source, format and license accuracy |
| Internet Archive | explicit item link, original audio only with recognized license | not integrated | uploader's license claim is not independent rights verification |
| SoundCloud | official link widget | official link iframe | provider-controlled full/preview/blocked; API search not configured |
| Spotify | official link embed | official link iframe | provider-controlled preview/full/login; search not configured |
| Direct URL | HTTPS audio suffix, user permission confirmation | same | browser codec/CORS; native HLS only on supported browsers |
| Local file | session-only browser file playback | not integrated | user-owned file |
| Brave | optional prior private Worker | optional | not deployed/activated; possible fees |
| Other services | not integrated | not integrated | no unauthorized extraction |

Metadata results are not playable; discovery links are explicit. Embed loaded does not mean playback successful. Commons/Archive license attribution links must remain visible.
Openverse: keyless web audio search, music category, recognized CC BY/BY-SA/CC0/PD-mark only; source attribution and license shown. Anonymous rate limits and host availability apply. Android adapter pending.

Apple iTunes Search: text catalog identity and store links only, not playable. MusicBrainz recording URL relationships: on-demand official YouTube/Spotify/SoundCloud link candidates, not verified playability. Audius link resolver uses official API; unsupported links retain external fallback.

Internet Archive: now also keyless on-demand item search. Items are not playable until original audio file and declared license checks succeed. Jamendo: optional noncommercial web adapter with user client ID, documented stream field only, conservative accepted CC licenses, no download feature. Rights claims are not independently verified.

Android Openverse: open music search with conservative license and HTTPS checks; actual availability subject to original host. Local Android music: user-selected content URI, no mandatory account or API key.

yt music API: optional unofficial metadata search via private Python service, song IDs only, official embeds. Use where permitted. No mandatory Google Data API key, no guarantee of playability.
