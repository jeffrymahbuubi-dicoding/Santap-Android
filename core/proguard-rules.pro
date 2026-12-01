# Library build rules of the core module (used because isMinifyEnabled = true in its debug and release variants).
# R8 runs on the library classes when core is built, so everything the app module and the favorite feature module
# use must be kept here: without a keep rule R8 removes the code that nothing inside core calls. The names are
# renamed later, when the app module shrinks and obfuscates the whole application (see app/proguard-rules.pro).
-keep class id.santap.core.** { *; }

# The rules other modules need while they shrink core travel separately in consumer-rules.pro; the same file is
# included here so that the library build and the application build treat the response classes, Retrofit,
# Glide and SQLCipher in the same way.
-include consumer-rules.pro
