extension {
    name = "extensions/dialer.mpe"
}

android {
    namespace = "app.eightsix.extension.dialer"

    defaultConfig {
        minSdk = 30
    }

    // Each app compiles its own copy, because an extension cannot depend on a different one.
    sourceSets["main"].java.directories.add("../shared/src/settings/java")
}
