# 8-six patches

Patches for Android apps, for use with [Morphe](https://morphe.software).

| App    | Version       | Contents                                                                    |
| :----- | :------------ | :-------------------------------------------------------------------------- |
| Gboard | 18.8.4, arm64 | Gboard works without network access and does not use the other Google apps. |

You can install the patched Gboard as a second app, or mount it over the original. Both types are tested on one phone
with Android 14.

GIFs, stickers and translation need network access, so a patch hides them. Voice typing with the Google app does not
work.

## Install a dictionary

1. Open the settings of Gboard and select "Dictionary downloads".
2. Select a language. The browser opens the file.
3. If the browser shows text, select "Download" in the menu of the browser.
4. Go back to Gboard and select "Import files".

## Change the connected groups

Open the settings of Gboard and select "Connected groups". The page changes each part of the keyboard, the space between
the parts and their corners. It can also divide the toolbar with separators.

Themes without key borders keep their keys as they are.

## Build

1. Install JDK 21 and the Android SDK.
2. Set `ANDROID_HOME` to the folder of the SDK.
3. Run `./gradlew buildAndroid`.
4. Open `patches/build/libs/patches-<version>.mpp` in [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).

## License

The license is [GPL-3.0](LICENSE). [NOTICE](NOTICE) contains the terms for the parts that come from Morphe.

The Gboard patches use code and data from [Noam's Morphe Patches](https://github.com/ImNoammm/Noams-Morphe-Patches),
GPL-3.0.
