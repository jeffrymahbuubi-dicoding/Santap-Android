import org.gradle.api.attributes.Bundling

buildscript {
    dependencies {
        classpath(libs.kotlin.gradle.plugin)
        classpath(libs.androidx.navigation.safe.args.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.dynamic.feature) apply false
    alias(libs.plugins.ksp) apply false
}

val ktlint = configurations.create("ktlint")

dependencies {
    ktlint(libs.ktlint.cli) {
        attributes {
            attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
        }
    }
}

val ktlintSources = listOf("**/src/**/*.kt", "**.kts", "!**/build/**")
val ktlintJvmArgs = listOf("--add-opens=java.base/java.lang=ALL-UNNAMED", "--sun-misc-unsafe-memory-access=allow")

tasks.register<JavaExec>("ktlintCheck") {
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    description = "Checks the Kotlin code style of every module with ktlint"
    classpath = ktlint
    mainClass.set("com.pinterest.ktlint.Main")
    jvmArgs(ktlintJvmArgs)
    args(ktlintSources)
}

tasks.register<JavaExec>("ktlintFormat") {
    group = "formatting"
    description = "Fixes the Kotlin code style of every module with ktlint"
    classpath = ktlint
    mainClass.set("com.pinterest.ktlint.Main")
    jvmArgs(ktlintJvmArgs)
    args(listOf("-F") + ktlintSources)
}
