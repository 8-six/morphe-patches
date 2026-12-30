# Instructions for agents

This file uses ASD-STE100 Simplified Technical English. These instructions apply to all of the repository.

## Project

The repository contains patches for Android apps. Gradle builds them into one `.mpp` file, and Morphe applies that file
to an APK. The apps are Gboard, Phone by Google, Google Docs and Google Sheets. The folder `shared` contains the code
that more than one app uses. Docs and Sheets have the same patches, in the folder `office`.

| Path                                                 | Contents                                                          |
| :--------------------------------------------------- | :---------------------------------------------------------------- |
| `patches/src/main/kotlin/app/eightsix/patches/<app>` | The patches, one folder for each category, with `Fingerprints.kt` |
| `patches/src/main/resources/<app>`                   | The files that the patches add to the app                         |
| `extensions/<app>`                                   | The Java code that runs in the patched app                        |
| `.agents/skills`                                     | The skills for agents                                             |

Load the `anti-slop` skill before you write text, code or configuration. Load the `kotlin` skill before you change
Kotlin or a Gradle script.

## Write text

Use these rules for documents, comments, log messages, commit messages and the text that a patch shows.

- Write in English.
- Use ASD-STE100. Use one word for one meaning.
- Use the active voice and the present tense.
- Write one instruction in each sentence.
- Use a maximum of 20 words in an instruction and 25 words in a description.
- Do not use contractions or idioms.
- Write only facts that you know. Tell the reader if a fact is not tested.
- Do not use "Morphe" in the name of the project, because `NOTICE` does not permit it. You can write "for use with
  Morphe".

## Write code

- Keep each patch independent. If a patch needs a different patch, use `dependsOn`.
- Make each patch work in a clone and in a mounted app, or make it unavailable for that installation type.
- Do not rely on a change to the manifest only. Android keeps the original manifest of a mounted app.
- Open a new page in an activity that the original manifest contains.
- Do not use an obfuscated name in a fingerprint. Obfuscated names change with each version of the app.
- Write a comment only to give a reason that the code does not show.
- Ask the owner before you add a dependency. The project uses only the Gradle plugin, the patcher and the smali fork of
  Morphe.

## Update the dictionaries

`patches/src/main/resources/gboard/dictionaries.json` contains the file that Gboard downloads for each language.

1. Find the value of the `delight_metadata_uri` flag in the new version of Gboard.
2. Download the file at that address. Its `locale` values are the languages.
3. For each language, download `<delight_metadata_uri>-perlang/<language>.json`.

## Do the tests

1. Install JDK 21 and the Android SDK.
2. Set `ANDROID_HOME` to the folder of the SDK.
3. Run `npx --yes dprint@0.67.2 check`. To correct the format, run the same command with `fmt`.
4. Run `./gradlew buildAndroid`.
5. Apply the file from `patches/build/libs` to the APK. The build does not compare the fingerprints with the app.
6. Open the patched app on a phone.

When you measure network traffic, do the same steps with the original app. If the original app sends nothing, the
measurement is not valid.

## Use the phone

- Get approval from the owner before you connect to a phone.
- Send commands only to the serial number that the owner approves. More than one phone can be connected.
- Do not stop or restart the ADB server of the owner.
- Tell the owner before you restart the phone.
- Record the initial values before a test. Set these values again after the test.
- Remove only the files that you made.
- Do not read personal messages, photos or accounts.

## Make a commit

- Write one line only: `git commit -m "fix(gboard): Open the settings from the app icon"`.
- Do not write a description.
- Start with a prefix, because the release workflow uses it to calculate the version.
- Use `feat`, `fix` or `perf` only for a change to a patch. Use `build`, `ci`, `docs` or `chore` for all other changes.
- After the prefix, start with a verb in the imperative and a capital letter.
- Tell the effect of the change, not the list of files.
- Use a maximum of 72 characters. Do not put a period at the end.
- Put only one subject in each commit.
- Do not add `Co-Authored-By`, links to sessions or names of AI tools.
- Use the name and the email address of the repository owner.
- Sign each commit with the key of the owner. If the key is not available, stop and tell the owner.

Do the work on `develop`. Do not push to `main`, force a push or publish a release without approval from the owner.

## Publish a release

1. Merge `develop` into `main`. A `feat`, `fix` or `perf` commit publishes a release to the users.
2. Make sure that the `Check` workflow is completed.
3. Merge `main` into `develop`, because the workflow adds commits to `main`.

The workflow writes `CHANGELOG.md`, `patches-bundle.json` and the version in `gradle.properties`. Do not change them.

## Keep data safe

Do not put these items in the repository:

- Serial numbers, IMEI, telephone numbers and account data
- Logs from the phone
- Keys and keystores
- APK files
