# YouTube research — 2026-12-04
- https://github.com/srcecde/python-youtube-api — inspected README, config and youtube/search_keyword.py. Keyword search, region, pagination, video/channel/playlist metadata, mandatory key; GPL-3.0 code not copied. No audio playback API.
- https://github.com/youtube/api-samples — official Data API examples; search requires developer key.
- https://github.com/cookpete/react-player — official IFrame pattern; no reason to migrate existing JS player.
- https://github.com/PierfrancescoSoffritti/android-youtube-player — official IFrame in Android WebView; current native approach retained.
- https://github.com/yt-dlp/yt-dlp and https://github.com/ytdl-org/youtube-dl — download/extraction tools, not a blanket music license; not integrated.
- https://developers.google.com/youtube/data/reference/rest/v3/videos/list and /videos — batched metadata, duration and embed/region checks. https://developers.google.com/youtube/data/getting-started — quota.
- https://developers.google.com/youtube/iframe_api_reference — player error codes, events. https://developers.google.com/youtube/terms/required-minimum-functionality — client identification/referrer. https://developers.google.com/youtube/terms/developer-policies-guide — no background/audio separation for YouTube embeds.
- https://issuetracker.google.com/issues/582381735 — public oEmbed endpoint and metadata omissions in unplayable states. oEmbed requires a known video URL, not a keyword search; CORS may block browser access. No arbitrary HTML injection.
- https://musicbrainz.org/doc/MusicBrainz_API — on-demand recording relations for known song/artist. Relations and search matches are not verified streams.
No tested legitimate universal free audio route found. No attempt to bypass access, advertising or region restrictions. This is a targeted repository survey, not exhaustive across GitHub.