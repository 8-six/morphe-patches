# 8-six patches

Patches for Android apps, for use with [Morphe](https://morphe.software).

| App             | Version               | Contents                                                                                          |
| :-------------- | :-------------------- | :------------------------------------------------------------------------------------------------ |
| Gboard          | 18.8.4, arm64         | Gboard works without network access and does not use the other Google apps.                       |
| Phone by Google | 250.0, arm64          | Phone works without network access and does not send the numbers of callers to Google.            |
| Google Docs     | 1.26.511.00.90, arm64 | Docs edits the Word files on the phone, without an account and without network access.            |
| Google Sheets   | 1.26.511.00.90, arm64 | Sheets edits the Excel and CSV files on the phone, without an account and without network access. |

Morphe Manager checks the version and the signature of Google on Android 11 and later. It warns you if the file is
different. The tests used these files:

| App             | Version code | Download                                                                                                                                                                                                                                                                                                    |
| :-------------- | :----------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Gboard          | 176125094    | [APKPure](https://d.apkpure.com/b/APK/com.google.android.inputmethod.latin?versionCode=176125094), [APKMirror](https://www.apkmirror.com/apk/google-inc/gboard/gboard-the-google-keyboard-18-8-4-1022711984-release/gboard-the-google-keyboard-18-8-4-1022711984-release-arm64-v8a-3-android-apk-download/) |
| Phone by Google | 20310943     | [APKPure](https://d.apkpure.com/b/APK/com.google.android.dialer?versionCode=20310943), [APKMirror](https://www.apkmirror.com/apk/google-inc/google-phone/phone-by-google-250-0-1037633866-downloadable-release/phone-by-google-250-0-1037633866-downloadable-android-apk-download/)                         |
| Google Docs     | 220720497    | [APKPure](https://d.apkpure.com/b/APK/com.google.android.apps.docs.editors.docs?versionCode=220720497)                                                                                                                                                                                                      |
| Google Sheets   | 220720924    | [APKPure](https://d.apkpure.com/b/APK/com.google.android.apps.docs.editors.sheets?versionCode=220720924)                                                                                                                                                                                                    |

You can install a patched app as a second app, or mount it over the original. Both types are tested on one phone with
Android 14.

Android does not compile the code of a mounted app, so the app starts slowly. After each mount, run this command as root
with the package of the app:

```sh
cmd package compile -m speed-profile -f com.google.android.dialer
```

In a test, Phone started in 2.3 seconds without the command and in 0.6 seconds with it.

## Phone by Google

Set the patched app as the default phone app. The tests used simulated calls, so calls with a SIM card are not tested.

Without network access, Phone does not show the name of a business that is not in the contacts.

The recording of calls works only in a mounted app, because Android lets only an app of the system hear a call. The test
made a file, but a simulated call has no sound to record.

### Stop spam calls

Open the settings of Phone and select "Patch settings". At first, the page blocks numbers that start with 0303 and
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

Open the settings of Phone and select "Patch settings". The page changes the keypad, the filters above the calls, the
space between the parts and their corners. The connected keypad needs Android 13.

## Gboard

GIFs, stickers and translation need network access, so a patch hides them. Voice typing with the Google app does not
work.

### Install a dictionary

1. Open the settings of Gboard and select "Patch settings".
2. Select "Dictionaries" and then the language.
3. Go back when the page shows "On the phone". The keyboard restarts with the dictionary.

Gboard connects to Google only when you select a download. Google gets the language and the IP address. If you already
have the file of a dictionary, select "Import files".

### Get the image themes

Gboard normally downloads the landscapes and the gradients of its theme page one at a time. To get all 65 themes:

1. Open the settings of Gboard and select "Patch settings".
2. Select "Image themes" and wait until the page shows "On the phone". The download has 5 MB.
3. Go back and open the theme page of Gboard, which works without network access from then on.

### Replace the microphone

If you turn off voice typing, the other buttons use the space of the microphone. To put a different button there:

1. Open the menu of the toolbar and select the pencil.
2. Hold a button and drag it to the circle at the end of the toolbar.

### Use the computer keys

Open the menu of the toolbar and select "Computer keys". Ctrl and Alt apply to the next key only. Hold one of them to
keep it on, and tap it to turn it off.

### Move the settings to a different phone

Open the settings of Gboard and select "Patch settings". "Save a backup" makes one file with the settings, the clipboard
and the words that you added. In a test, a mounted Gboard restored the file of a second app.

- Without the password, nobody can restore a backup that has one.
- The file does not contain the words that Gboard learned, the dictionaries or the downloaded themes. Download the
  dictionaries and the themes again.

### Change the connected groups

Open the settings of Gboard and select "Patch settings". The page changes each part of the keyboard. "Groups of buttons"
divides the toolbar, and "Spaces and corners" shows the result before you save it.

The connected keys replace the key shape of the theme. To use the shape that you select on the theme page, turn off
"Connect the keys".

Themes without key borders keep their keys as they are.

## Google Docs and Google Sheets

The first page has buttons to make and to open a file. It lists the files that you opened. To remove a file from the
list, hold it.

- The files stay on the phone. The app saves your changes in the file when you close it or go to a different app.
- Docs opens `.docx` and `.doc` files. Sheets opens `.xlsx`, `.xls`, `.csv` and `.tsv` files.
- The apps do not open Google documents. Docs does not open `.odt`, `.rtf` and `.txt` files, and Sheets does not open
  `.ods` files, because Google converts them on its servers.
- To make a PDF, select "Share & export" and "Print" in the menu. Sheets also has "Save as".
- A font that is not in the app shows as Arial, because Docs downloads the other fonts. The file keeps the font.

The app follows the theme of the phone.

### Change the format bar

Select "Connected groups" on the first page. The page changes the format bar, the space between the buttons and their
corners.

## Build

1. Install JDK 21 and the Android SDK.
2. Set `ANDROID_HOME` to the folder of the SDK.
3. Run `./gradlew buildAndroid`.
4. Open `patches/build/libs/patches-<version>.mpp` in [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).

## License

The license is [GPL-3.0](LICENSE). [NOTICE](NOTICE) contains the terms for the parts that come from Morphe.

The Gboard patches use code and data from [Noam's Morphe Patches](https://github.com/ImNoammm/Noams-Morphe-Patches),
GPL-3.0.
