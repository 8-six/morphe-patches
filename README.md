# 8-six patches

Patches for Android apps, for use with [Morphe](https://morphe.software).

| App             | Version       | Contents                                                                               |
| :-------------- | :------------ | :------------------------------------------------------------------------------------- |
| Gboard          | 18.8.4, arm64 | Gboard works without network access and does not use the other Google apps.            |
| Phone by Google | 250.0, arm64  | Phone works without network access and does not send the numbers of callers to Google. |

You can install a patched app as a second app, or mount it over the original. Both types are tested on one phone with
Android 14.

## Phone by Google

Set the patched app as the default phone app. The tests used simulated calls, so calls with a SIM card are not tested.

Without network access, Phone does not show the name of a business that is not in the contacts.

The recording of calls works only in a mounted app, because Android lets only an app of the system hear a call. The test
made a file, but a simulated call has no sound to record.

### Stop spam calls

Open the settings of Phone and select "Spam protection". At first, the page blocks numbers that start with 0303 and
numbers that the network reports as false. A blocked call does not ring. It shows a silent notification, which has a
button to allow the number.

Contacts and numbers that you called always pass. This rule is not tested yet.

The patch "Google spam list" adds the list of Google to the page, where it is off at first:

- Phone downloads about 0.4 MB for each update. The list for Brazil has about 150,000 numbers.
- The request contains the country. Google also gets the IP address, but not the number of a caller.

The patch "Google spam check" adds a setting that asks Google about each caller that no rule knows. It is off at first:

- The request contains the number of the caller and the country. Google also gets the IP address.
- The call waits a maximum of 3 seconds for the answer.
- In a test, Google knew no spam number that was not in the list. The test used 110 numbers.

### Connect the keypad and the filters

Open the settings of Phone and select "Connected groups". The page changes the keypad, the filters above the calls, the
space between the parts and their corners. The connected keypad needs Android 13.

## Gboard

GIFs, stickers and translation need network access, so a patch hides them. Voice typing with the Google app does not
work.

### Install a dictionary

1. Open the settings of Gboard and select "Dictionary downloads".
2. Select a language. The browser opens the file.
3. If the browser shows text, select "Download" in the menu of the browser.
4. Go back to Gboard and select "Import files".

### Change the connected groups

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
