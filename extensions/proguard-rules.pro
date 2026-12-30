-dontobfuscate
-dontoptimize
-keepattributes *

# Only the bytecode that patches add calls the extensions, so R8 sees no use of them.
-keep class app.eightsix.extension.** {
    *;
}
