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
