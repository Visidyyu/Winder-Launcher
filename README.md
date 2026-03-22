# Winder launcher

Android app (Jetpack Compose): system readouts, optimization flows, FPS/network settings, and calibration.

## Developer

- **Visidyyu** — [github.com/Visidyyu](https://github.com/Visidyyu)

## Build

Requirements: Android Studio, JDK 17, Android SDK 34.

```bash
./gradlew assembleDebug
./gradlew assembleRelease
```

On low-memory Windows machines, if Gradle daemon crashes, use:

```bash
./gradlew --stop
./gradlew assembleRelease --no-daemon
```

Release builds disable **lint on release** (`checkReleaseBuilds = false`) to avoid JVM native OOM during `mergeDex` + `lintVital`. Run lint manually when needed:

```bash
./gradlew :app:lintDebug
```

## License

This project is licensed under the MIT License — see [LICENSE](LICENSE).
