extension {
    name = "extensions/gboard.mpe"
}

android {
    namespace = "app.eightsix.extension.gboard"

    defaultConfig {
        minSdk = 28
    }

    // Each app compiles its own copy, because an extension cannot depend on a different one.
    sourceSets["main"].java.directories.add("../shared/src/settings/java")
}
