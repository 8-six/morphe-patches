extension {
    name = "extensions/office.mpe"
}

android {
    namespace = "app.eightsix.extension.office"

    defaultConfig {
        minSdk = 29
    }

    // Each app compiles its own copy, because an extension cannot depend on a different one.
    sourceSets["main"].java.directories.add("../shared/src/settings/java")
}
