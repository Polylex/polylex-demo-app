pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "calmtide"

include(":app")

// Polylex SDK is consumed via composite build until Maven Central publishing is set up.
// Clone https://github.com/Polylex/polylex-sdk side-by-side this repo:
//   ~/your-workspace/
//     ├── polylex-sdk/
//     └── polylex-demo-app/
//
// Or override the SDK location via -Ppolylex.sdk.path=/abs/path/to/polylex-sdk on the gradle command line.
val polylexSdkPath = providers.gradleProperty("polylex.sdk.path").orNull
    ?: "../polylex-sdk"
val polylexSdkDir = file(polylexSdkPath)
require(polylexSdkDir.isDirectory) {
    "Polylex SDK not found at $polylexSdkDir.\n" +
        "Clone https://github.com/Polylex/polylex-sdk next to this repo, or pass " +
        "-Ppolylex.sdk.path=/abs/path on the gradle command line."
}
includeBuild(polylexSdkDir) {
    dependencySubstitution {
        substitute(module("dev.polylex:polylex-android")).using(project(":sdk"))
    }
}
