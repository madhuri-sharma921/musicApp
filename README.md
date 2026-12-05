# WAVYX Music App

A dark, music-discovery app prototype built with Kotlin and Jetpack Compose.

## Screens and interactions

- **Home:** featured playlist, mood mixes, recently played tracks, and a mini player.
- **Explore:** search the demo catalog, filter by genre or mood, and open a track.
- **Library:** recently played tracks and saved favorites.
- **Now Playing:** track selection, play/pause, next/previous, shuffle, a seek control, queue, and share.

The app uses a small in-memory sample catalog. Playback and seeking update the demo interface; there is no streaming service or audio engine connected yet. Favorites are kept in memory for the current app session.

## Architecture

- `domain`: track/catalog models, repository contract, and use cases.
- `data`: sample music catalog implementation.
- `presentation`: screen state and `MusicViewModel`.
- `ui`: Compose screens and artwork.

## Build and test

Use Android SDK 37.1 and JDK 17 or newer.

```shell
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
