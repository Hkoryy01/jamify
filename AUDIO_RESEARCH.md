# Audio source research
Metadata is descriptive data, not playback entitlement. Removing it does not authorize streaming. See https://developers.google.com/youtube/terms/developer-policies-guide and https://developers.google.com/youtube/terms/developer-policies.
Relevant public examples (targeted research, not exhaustive code audit):
- https://github.com/metabrainz/listenbrainz-server — multiple supported providers; official playback and metadata relation model.
- https://github.com/blazenxt/free-music-search-api — open music aggregation pattern; provider claims require independent verification.
- https://github.com/thy-0629/omnitunes — official embed/direct stream architecture.
- https://github.com/Jit-das01/raagflow — Indian discovery interface.
- https://github.com/FFmpeg/FFmpeg — decoding and tags for authorized files; not a music license.
- https://github.com/Wilooper/OpenMusicMetadataResolver-OMMR/ — cross-platform identity concept; undocumented endpoints not adopted.
Primary documentation: https://developer.jamendo.com/v3.0/tracks, https://devportal.jamendo.com/api_terms_of_use, https://internetarchive.readthedocs.io/en/stable/metadata.html, https://musicbrainz.org/doc/MusicBrainz_API.
Implemented independent web adapters: Archive metadata search and original-file resolution; optional Jamendo streaming under noncommercial terms using own client ID, conservative accepted licenses. No extraction, no metadata stripping, no third-party credentials, no paid subscriptions. No external source code copied.