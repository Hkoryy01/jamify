# Jamify (EchoFlow Music)

An independent, no-account Android and web music discovery MVP. Streams authorized audio directly from providers and plays YouTube in its visible official embedded player. Android APK and web deployment require successful CI and configuration. No media is hosted in this repository.

## Development
Open `android/` in Android Studio using Java 17, SDK 35 and Gradle 8.9. Run `gradle -p android assembleDebug`. Serve `web/` with `python3 -m http.server 8080 --directory web`. YouTube title search requires a restricted API key; direct video links do not. Provider availability and background playback depend on the source and device.

## Publishing
Use GitHub Actions to build the debug APK. Enable Settings > Pages > GitHub Actions for website hosting. Debug builds are for testing only.
