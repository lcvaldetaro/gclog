# gclog

[![Maven Central](https://img.shields.io/maven-central/v/club.gepetto/gclog)](https://central.sonatype.com/artifact/club.gepetto/gclog)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

gclog is a small logging library for Kotlin Multiplatform (KMP).

You write log messages one time, in shared code, with one object: `GcLog`.
On each platform, gclog sends the messages to the log of that platform:
Logcat on Android, `NSLog` on iOS, standard output on Desktop, and the browser console on the Web.

## What gclog does

- It gives you one logging API for all your targets. You do not need an `expect`/`actual` logger in your app.
- It uses "trees", like Timber. A tree receives each log message. You plant one or more trees when your app starts.
- It has five levels: verbose, debug, info, warning and error.
- It accepts `String.format` patterns (`%s`, `%d`) and SLF4J-style `{}` placeholders.
- It can log a `Throwable` with its stack trace.
- On Android and Desktop, it uses the name of the calling class as the tag.

## A pure KMP library

gclog uses only the Kotlin standard library and the APIs of each platform.

- It has no third-party dependencies.
- It does not use Compose, coroutines or kotlinx libraries.
- Its Android manifest is empty. Your app gets no new permissions from gclog.
- All the public API is in `commonMain`, in the package `club.gepetto`.

## Targets

| Platform | KMP target | Log output | Tag |
| :--- | :--- | :--- | :--- |
| Android (minimum SDK 24) | `androidTarget` | Logcat (`android.util.Log`) | Name of the calling class |
| Desktop JVM (tested on Windows and macOS) | `jvm("desktop")` | Standard output (`println`) | Name of the calling class |
| iOS device | `iosArm64` | `NSLog` (Xcode console, Console.app) | `GcLogIos` |
| iOS simulator (Apple silicon Mac) | `iosSimulatorArm64` | `NSLog` | `GcLogIos` |
| Web | `wasmJs` (browser) | Browser console | `GcLogWeb` |

Notes:

- There is no `iosX64` target (iOS simulator on an Intel Mac) and no `js` target. Use `wasmJs` for the Web.
- The JVM parts are compiled for Java 21. A Desktop app that uses gclog needs Java 21 or newer.
- gclog is built with Kotlin 2.4.21. Use the same Kotlin version, or a newer one, in your app.

## Installation

gclog is on Maven Central. Use the latest version from the badge above.
Make sure that `mavenCentral()` is in the repositories of your project.

### Kotlin Multiplatform project

Add gclog to `commonMain`. Gradle selects the correct variant for each target.

```kotlin
// shared/build.gradle.kts
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("club.gepetto:gclog:<version>")
        }
    }
}
```

With a version catalog:

```toml
# gradle/libs.versions.toml
[versions]
gclog = "<version>"

[libraries]
gclog = { module = "club.gepetto:gclog", version.ref = "gclog" }
```

```kotlin
commonMain.dependencies {
    implementation(libs.gclog)
}
```

### Android-only or JVM-only project

You can also use gclog in a project that is not KMP. Add it to the usual `dependencies` block:

```kotlin
// app/build.gradle.kts
dependencies {
    implementation("club.gepetto:gclog:<version>")
}
```

## Basic usage

1. Plant a tree when your app starts. If you plant no tree, `GcLog` writes nothing.

   ```kotlin
   import club.gepetto.GcLog

   GcLog.plant(GcLog.DebugTree())
   ```

   `DebugTree` sends the messages to the platform log. Plant it only one time. If you plant it two times, each message is written two times.

2. Write log messages:

   ```kotlin
   GcLog.v("Verbose message")
   GcLog.d("Loaded %d items", items.size)
   GcLog.i("User %s signed in", userName)
   GcLog.w("Slow response: %s ms", elapsed)
   GcLog.e(exception, "Download failed")
   GcLog.e(exception)                       // Throwable only
   ```

3. You can also use the SLF4J-style functions: `trace`, `debug`, `info`, `warn` and `error`.
   They accept `{}` placeholders. If the last argument is a `Throwable`, gclog logs it as the exception.

   ```kotlin
   GcLog.debug("User {} opened screen {}", userName, screenName)
   GcLog.error("Sync of {} failed", accountId, exception)
   ```

### Formatting on iOS and the Web

On Android and Desktop, gclog uses `java.lang.String.format`. All format options are available.

On iOS and the Web, gclog uses a simple formatter. It replaces each `%` specifier with `arg.toString()`.
Width and precision are ignored. For example, `%.2f` with `3.14159` gives `3.14159`, not `3.14`.
If you need exact number formats on all platforms, format the value before you log it.

## Platform setup

Plant the tree one time, at the start of the app, before the first log message.
The examples below show where to do this on each platform.

### Android

Plant the tree in your `Application` class. Then register the class in `AndroidManifest.xml` with `android:name=".MyApp"`.

```kotlin
import android.app.Application
import club.gepetto.GcLog

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            GcLog.plant(GcLog.DebugTree())
        }
        GcLog.i("App started")
    }
}
```

`BuildConfig.DEBUG` needs `buildFeatures { buildConfig = true }` in your module. With this check, release builds do not write to Logcat.

To see the messages, open Logcat in Android Studio, or run:

```bash
adb logcat MainActivity:D *:S
```

The tag is the simple name of the class that called `GcLog` (for example `MainActivity`).

### iOS

Plant the tree from Kotlin code in your shared module. Then call that code from Swift.
This is easier than calling `GcLog` from Swift directly.

```kotlin
// shared/src/commonMain/kotlin/com/example/Logging.kt
package com.example

import club.gepetto.GcLog

fun setupLogging() {
    GcLog.plant(GcLog.DebugTree())
}
```

```swift
// iosApp/iOSApp.swift
import SwiftUI
import Shared   // The name of your KMP framework

@main
struct iOSApp: App {
    init() {
        LoggingKt.setupLogging()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
```

Log calls in your shared Kotlin code go to `NSLog`. You see them in the Xcode console and in the Console app. A message looks like this:

```text
[DEBUG/GcLogIos] Loaded 12 items
```

### Desktop (JVM)

Plant the tree at the start of `main`:

```kotlin
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import club.gepetto.GcLog

fun main() {
    GcLog.plant(GcLog.DebugTree())
    GcLog.i("Desktop app started")

    application {
        Window(onCloseRequest = ::exitApplication, title = "My App") {
            App()
        }
    }
}
```

The messages go to standard output. A message looks like this:

```text
[I/MainKt] Desktop app started
```

gclog also works in a plain JVM app or a Java app. In Java, all `GcLog` functions are static:

```java
import club.gepetto.GcLog;

public class Main {
    public static void main(String[] args) {
        GcLog.plant(new GcLog.DebugTree());
        GcLog.d("Started with %d arguments", args.length);
    }
}
```

### Web (Wasm)

Plant the tree at the start of `main` in `wasmJsMain`:

```kotlin
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import club.gepetto.GcLog
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    GcLog.plant(GcLog.DebugTree())
    GcLog.i("Web app started")

    ComposeViewport(document.body!!) {
        App()
    }
}
```

Open the developer tools of the browser (F12) and look at the Console tab. A message looks like this:

```text
[INFO/GcLogWeb] Web app started
```

## Custom trees

To send the messages to a different place, extend `GcLog.Tree` and override `log`.
For example, you can write to a file, keep messages in memory, or send errors to a crash reporter.

The `priority` values are:

| Priority | Level |
| :--- | :--- |
| 2 | Verbose |
| 3 | Debug |
| 4 | Info |
| 5 | Warning |
| 6 | Error |

### Example: keep only warnings and errors

```kotlin
class WarningTree : GcLog.DebugTree() {
    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (priority >= 5) {
            super.log(priority, tag, message, t)
        }
    }
}

GcLog.plant(WarningTree())
```

### Example: keep the last messages in memory

This tree is in common code, so it works on all platforms. You can show the messages in a "debug" screen of your app.

```kotlin
class MemoryTree(private val maxLines: Int = 500) : GcLog.Tree() {
    private val lines = ArrayDeque<String>()

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        val text = if (t != null) "$tag: $message (${t.message})" else "$tag: $message"
        lines.addLast(text)
        if (lines.size > maxLines) lines.removeFirst()
    }

    fun snapshot(): List<String> = lines.toList()
}

val memoryTree = MemoryTree()
GcLog.plant(GcLog.DebugTree(), memoryTree)
```

`MemoryTree` is not thread-safe. If you log from more than one thread, add a lock.

### Example: send errors to a crash reporter

```kotlin
class CrashReportTree(private val report: (String, Throwable?) -> Unit) : GcLog.Tree() {
    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (priority == 6) {
            report("$tag: $message", t)
        }
    }
}

GcLog.plant(CrashReportTree { message, t -> /* call your crash reporter here */ })
```

## Build from source

You need JDK 21. To build the iOS targets, you need a Mac with Xcode.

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
