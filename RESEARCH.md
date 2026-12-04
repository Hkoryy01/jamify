# Technical research — 2026-12-04
Research based on current publicly accessible documentation; NetMirror internal architecture is not verified. Public descriptions claim a unified browse/play interface, but are not proof of licensing or implementation. We use only the general UX pattern, not its endpoints, software or content.
- https://netmirrror.com/about/ — self-described functionality, unverified operator/internal design.
- https://developers.google.com/youtube/terms/developer-policies — visible official player, no background/audio separation; https://developers.google.com/youtube/terms/required-minimum-functionality — player requirements.
- https://developers.soundcloud.com/docs/oembed — official embeds; https://developers.soundcloud.com/docs/api/ — playback access levels and authenticated API.
- https://developer.spotify.com/documentation/embeds/tutorials/using-the-iframe-api — official embed, no entitlement assumption.
- https://docs.audius.co/ — documented track search/stream, availability and API conditions.
- https://musicbrainz.org/doc/MusicBrainz_API — recording metadata, one request per second per client, not streaming.
- https://commons.wikimedia.org/wiki/Commons:API and https://attribution.wikimedia.org/attribution-signals/license.html — per-file licenses via imageinfo; https://www.mediawiki.org/wiki/API:Cross-site_requests — public CORS.
- https://archivesupport.zendesk.com/hc/en-us/articles/360018359991-Search-A-Basic-Guide — archive metadata search; https://internetarchive.readthedocs.io/en/stable/metadata.html — licenseurl, uploader supplied.
- https://developer.apple.com/library/archive/documentation/AudioVideo/Conceptual/iTuneSearchAPI/index.html — metadata suggestions; previews restricted to promotional use, not general free listening.
- https://github.com/video-dev/hls.js and https://github.com/shaka-project/shaka-player — public licensed adaptive playback patterns, HLS uses playlists and segments, DASH uses MPD manifests; no DRM bypass. Not added to this dependency-free web build.
- https://developer.android.com/media/media3/session/background-playback — native audio service and session controls.
- https://docs.github.com/en/pages/getting-started-with-github-pages/github-pages-limits — noncommercial prototype hosting, not commercial SaaS hosting.
- https://developers.cloudflare.com/workers/static-assets/billing-and-limitations/ — alternative static hosting, free tier limits apply.
- https://brave.com/search/api/ — optional web discovery, credentials and current billing terms required.
Decision: preserve established native app and static web, add official embeds and keyless catalog discovery, no paid integrations. Search metadata availability and playback entitlement are distinct. No claim of universal commercial music coverage.
- https://api.openverse.org/v1/ — openly licensed audio search; anonymous limits apply, license/attribution and hosting terms must be respected. https://docs.openverse.org/terms_of_service.html — verify source license; no claim of commercial catalog coverage.

- https://ytdlnis.org/docs/guides/getting-started and https://github.com/deniscerri/ytdlnis — public downloader uses yt-dlp; adopts one search/link input and share flow only, not extractor. Open-source software license does not grant music rights.
- https://musicbrainz.org/relationship/7e41ef12-a124-4324-afdb-fdbae687a89c — free streaming relationship, selected on explicit user action; community metadata not entitlement proof.
- https://performance-partners.apple.com/search-api — Apple catalog metadata and store links, no promotional artwork or preview audio used.
- https://api.audius.co/v1 — official resolve endpoint, tracks subject to access restrictions.
