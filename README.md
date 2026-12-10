# gclog

[![Maven Central](https://img.shields.io/maven-central/v/club.gepetto/gclog)](https://central.sonatype.com/artifact/club.gepetto/gclog)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

gclog is a small Kotlin Multiplatform logging library.
You use one object, `GcLog`, in shared code. Each platform writes the messages to its own log.

## Platforms

| Platform | Target | Log output |
| :--- | :--- | :--- |
| Android | `androidTarget` (minimum SDK 24) | Logcat (`android.util.Log`) |
| Desktop (JVM; tested on Windows and macOS) | `jvm("desktop")` | Standard output |
| iOS | `iosArm64`, `iosSimulatorArm64` | `NSLog` |
| Web | `wasmJs` | Browser console |

## Installation

The library is on Maven Central. Use the latest version from the badge above.

Gradle (Kotlin DSL), in a Kotlin Multiplatform module:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("club.gepetto:gclog:<version>")
        }
    }
}
```

## Usage

1. When your app starts, plant a tree. A tree receives the log messages. If no tree is planted, `GcLog` writes nothing.

```kotlin
GcLog.plant(GcLog.DebugTree())
```

2. Write log messages. The levels are `v` (verbose), `d` (debug), `i` (info), `w` (warning) and `e` (error). The messages use `String.format` patterns.

```kotlin
GcLog.d("Loaded %d items", items.size)
GcLog.w("Slow response: %s ms", elapsed)
GcLog.e(exception, "Download failed")
```

The library also has SLF4J-style functions: `trace`, `debug`, `info`, `warn` and `error`. They accept `{}` placeholders, and a `Throwable` as the last argument.

```kotlin
GcLog.debug("User {} signed in", userName)
```

3. To send messages to a different place, for example a file, extend `GcLog.Tree`:

```kotlin
class FileTree : GcLog.Tree() {
    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // priority: 2 = verbose, 3 = debug, 4 = info, 5 = warning, 6 = error
        // Write the message to a file here.
    }
}

GcLog.plant(GcLog.DebugTree(), FileTree())
```

On Android and Desktop, the tag is the name of the class that wrote the message. On iOS the tag is `GcLogIos`, and on the Web it is `GcLogWeb`.

## Build from source

You need JDK 21. The library is built with Kotlin 2.4.21.

```bash
./gradlew :gclog:assemble
./gradlew publishToMavenLocal
```

`publishToMavenLocal` puts the library in `~/.m2/repository`. To use it, add `mavenLocal()` to the repositories of your app.

## Issues

Report problems and requests on [GitHub Issues](https://github.com/lcvaldetaro/gclog/issues).

## License

Copyright 2026 Luiz Claudio Valdetaro.

This library is licensed under the [Apache License, Version 2.0](LICENSE).
