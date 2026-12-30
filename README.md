# 8-six patches

Patches for Android apps, for use with [Morphe](https://morphe.software). The apps so far:

- **Gboard** 18.8.4 for arm64, tried on Android 14 as a separate app and mounted: made to run without the internet
  permission and without other Google apps, with dictionaries that the browser downloads. Patch the single APK, either
  under a new package name or to mount over the original.

## Build

It needs JDK 21, and the Android SDK in `ANDROID_HOME`:

```bash
./gradlew buildAndroid
```

The patches file is `patches/build/libs/patches-<version>.mpp`. Open it in
[Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) to patch an app.

## License

[GPL-3.0](LICENSE), with the terms in [NOTICE](NOTICE) for the parts that come from Morphe.

The Gboard patches build on [Noam's Morphe Patches](https://github.com/ImNoammm/Noams-Morphe-Patches), GPL-3.0.
