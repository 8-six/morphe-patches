Patches for Android apps, built into one `.mpp` file that Morphe applies. The only dependencies are Morphe's Gradle
plugin, its patcher and its smali fork. Ask before adding another.

Skills live in `.agents/skills`. Load `kotlin` before touching Kotlin, Gradle scripts included, and `anti-slop` before
writing anything, this file included.

## Check

Needs JDK 21 and the Android SDK in `ANDROID_HOME`. Run from this folder:

```sh
dprint check && ./gradlew buildAndroid
```

`dprint fmt` formats Markdown, JSON, TOML and YAML. Nothing formats or lints Kotlin.

A build does not show that a patch works: a fingerprint is only matched against the app. Apply the `.mpp` from
`patches/build/libs` to the real APK, and open the app.

## Patches

- A patch goes in `patches/src/main/kotlin/app/eightsix/patches/<app>/<category>`, with its fingerprints in
  `Fingerprints.kt` beside it.
- Code that runs inside the patched app goes in an extension, `extensions/<app>`. The Gradle plugin includes every
  folder there that has a `build.gradle.kts`.
- Users also mount the patched app over the original, and Android then keeps the original manifest. A patch that only
  changes the manifest does nothing there, so block things in code too, and open pages in an activity the app already
  has.
- `gboard/dictionaries.json` holds, per language, the file that Gboard downloads from
  `<delight_metadata_uri>-perlang/<language>.json`. The languages are the `locale` values of the file at that flag.
- `NOTICE` forbids "Morphe" in the name of the project. "For use with Morphe" is allowed.
- APKs stay out of the repository.

## Releases

A push to `main` with a `feat`, `fix` or `perf` commit publishes a release to users. Use those types only for what
changes in a patch, and `chore`, `build`, `ci` or `docs` for the rest.

The release writes `CHANGELOG.md`, `patches-bundle.json` and the version in `gradle.properties`, and pushes them to
`main`. Never edit them by hand, and pull before the next commit.

## Commits

Commit to `main` once the check passes. Conventional commit with only a subject, unsigned, without trailers.
