Patches for Android apps, built into one `.mpp` file that Morphe applies. There are none yet. The only dependencies are
Morphe's Gradle plugin, its patcher and its smali fork. Ask before adding another.

Skills live in `.agents/skills`. Load `kotlin` before touching Kotlin, Gradle scripts included, and `anti-slop` before
writing anything, this file included.

## Check

Needs JDK 21. Run from this folder:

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
  folder there that has a `build.gradle.kts`. The first one also needs `ANDROID_HOME` and the R8 rules of
  [`morphe-patches-template`](https://github.com/MorpheApp/morphe-patches-template).
- `NOTICE` forbids "Morphe" in the name of the project. "For use with Morphe" is allowed.
- APKs stay out of the repository.

## Releases

A push to `main` with a `feat`, `fix` or `perf` commit publishes a release to users. Use those types only for what
changes in a patch, and `chore`, `build`, `ci` or `docs` for the rest.

The release writes `CHANGELOG.md`, `patches-bundle.json` and the version in `gradle.properties`, and pushes them to
`main`. Never edit them by hand, and pull before the next commit.

## Commits

Commit to `main` once the check passes. Conventional commit with only a subject, unsigned, without trailers.
