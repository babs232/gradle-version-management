# Gradle Version Management Plugin ⚙️

**A small Gradle plugin to manage semantic versioning and embed Git metadata into your JAR manifest.**

---

## 🚀 Overview

This repository provides the `io.stratum.versioning` Gradle plugin, implemented in Groovy. The plugin offers:

- A `versionIncr` task to bump semantic versions (MAJOR.MINOR.PATCH) stored in `gradle.properties`.
- Automatic addition of Git metadata (commit hash and branch) and `Implementation-Version` into the `jar` (and `bootJar`) manifest.
- Control of jar names to include the project name and version.
- Integration so `assemble` and `build` depend on the produced `jar` / `bootJar` artifacts.

---

## 🔧 Features

- versionIncr: Increment the semantic version in `gradle.properties` using `-Pbump=major|minor|patch`.
- If no `-Pbump` is provided, the task prints a message and leaves `version` unchanged.
- The plugin expects the `version` property to be a semantic version with at least three numeric components (e.g. `1.2.3`). It throws a GradleException otherwise.
- JAR naming pattern: `${project.name}-base-${project.version}.jar`.
- Boot (Spring Boot) JAR naming pattern: `${project.name}-EXEC-${project.version}.jar`.
- Manifest attributes added: `Implementation-Title`, `Implementation-Version`, `Git-Commit`, `Git-Branch` (values are read from the current Git repository).

---

## 📦 Plugin ID & Version

- **Plugin id:** `io.stratum.versioning` (declared in `gradlePlugin` in `build.gradle`)
- **Current plugin version:** `1.0.0` (project `version`)

---

## 🛠 Installation

If you published the plugin to your local Maven repository (the build already includes `mavenLocal()` publishing), add `mavenLocal()` to your buildscript or pluginManagement repositories and apply the plugin by id:

Using the plugins block (recommended for Gradle 5.0+):

```groovy
plugins {
    id 'io.stratum.versioning' version '1.0.0'
}

repositories {
    mavenLocal()
    mavenCentral()
}
```

If the plugin is not published to a repository, you can include this project as a composite build or publish it locally using:

```bash
./gradlew publishToMavenLocal
```

---

## ▶️ Usage

- Show current version (in `gradle.properties`):
```bash
cat gradle.properties
# example: version=1.2.3
```

- **Increment the patch:**
```bash
./gradlew versionIncr -Pbump=patch
# → updates version to 1.2.4
```

- **Increment the minor:**
```bash
./gradlew versionIncr -Pbump=minor
# → updates version to 1.3.0
```

- **Increment the major:**
```bash
./gradlew versionIncr -Pbump=major
# → updates version to 2.0.0
```

- If you run `./gradlew versionIncr` without `-Pbump`, it reports and keeps the current version.

- Build / Assemble will produce jars with manifest information:
```bash
./gradlew assemble
# produces jars with names like: myproject-base-1.2.4.jar or myproject-EXEC-1.2.4.jar
# manifest will contain Git-Commit and Git-Branch attributes
```

---

## ⚠️ Notes & Behavior

> - The `versionIncr` task reads and updates the `version` property in the project's `gradle.properties` file.
> - The plugin expects the `version` value to contain at least three numeric dot-separated components; otherwise it will fail.

---

## 🧪 Example

1. Ensure `gradle.properties` contains a semantic version:

```properties
version=0.0.1
```

2. Run a patch bump:

```bash
./gradlew versionIncr -Pbump=patch
# gradle.properties -> version=0.0.2
```

3. Build to get versioned jars and manifests:

```bash
./gradlew assemble
# look at build/libs/ for the generated artifact names
```

---

## 📣 Contributing

Contributions are welcome! Open an issue or submit a pull request. Please follow the repository conventions.

---

## 📜 License

This project is licensed under the terms in the repository `LICENSE` file.

---

If you'd like, I can also add an example project that shows how to apply the plugin and demonstrates the bump workflow. ✅
