# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Kotlin Multiplatform + Compose Multiplatform app targeting Android, iOS, and Desktop (JVM). All UI and business logic live in `:shared`; the platform app modules are thin entry points. Base package is `wtf.lampe.timetrackr_app`.

## Build & Run

- Android: `./gradlew :androidApp:assembleDebug`
- Desktop (hot reload): `./gradlew :desktopApp:hotRun --auto`
- Desktop (standard): `./gradlew :desktopApp:run`
- iOS: open `iosApp/` in Xcode and run from there
- Desktop native packages (Dmg/Msi/Deb): `./gradlew :desktopApp:packageDistributionForCurrentOS`

## Tests

- Desktop/JVM: `./gradlew :shared:jvmTest`
- Android host (unit, no device): `./gradlew :shared:testAndroidHostTest`
- iOS simulator: `./gradlew :shared:iosSimulatorArm64Test`
- Single test: append `--tests "wtf.lampe.timetrackr_app.SharedCommonTest.example"` to any test task.

Test source sets: `commonTest` (shared, runs on all targets), `jvmTest`, `androidHostTest`, `iosTest`.

## Architecture

- `:shared` — the real codebase. `commonMain` holds the Compose UI entry point `App()` and shared logic. Platform-specific code uses the `expect`/`actual` pattern: declare `expect` in `commonMain` (e.g. `getPlatform()` in `Platform.kt`), provide `actual` in `androidMain` / `iosMain` / `jvmMain` (`Platform.<target>.kt`).
- `:androidApp` — `MainActivity` calls `setContent { App() }`.
- `:desktopApp` — `main.kt` wraps `App()` in a Compose `Window`; `mainClass = wtf.lampe.timetrackr_app.MainKt`.
- `iosApp` — SwiftUI shell; `MainViewController()` in `shared/iosMain` bridges Compose into a `ComposeUIViewController`.

Adding cross-platform behavior: put the API + `expect` in `commonMain`, implement `actual` in each platform source set. The shared module compiles to an iOS framework named `Shared` (static).

## Dependencies

All versions are centralized in `gradle/libs.versions.toml`. Reference them via type-safe accessors (`libs.compose.material3`, `libs.plugins.kotlinMultiplatform`). Project deps use `projects.shared` (typesafe project accessors are enabled). Add new libraries to the catalog, not inline.

## Spec-Driven Development

**Use GitHub Spec Kit (https://github.com/github/spec-kit) for every fundamentally new feature — real new end-user functionality.** This is mandatory for new features: a new capability, screen, or user-facing behaviour that did not exist before MUST go through the full spec-driven workflow BEFORE any code is written. Do not start coding a new feature until the spec and plan exist in the repo.

**Do NOT use the spec workflow for non-feature changes.** Bug fixes, refactors, UI tweaks/polish, copy changes, wording, layout/styling adjustments, dependency bumps, and other small changes to existing functionality should be done directly — no spec required. When unsure whether something is "fundamentally new," decide by this test: does it add user-facing functionality that wasn't there before? If yes, spec it. If it only changes how existing functionality looks or behaves, just make the change.

1. `/speckit-specify` — write the feature spec (the WHAT and WHY).
2. `/speckit-plan` — produce the technical plan and design artifacts (research, data-model, contracts, quickstart).
3. `/speckit-tasks` — break the plan into dependency-ordered tasks.
4. `/speckit-implement` — implement against those artifacts.

Optional helpers: `/speckit-clarify` (before plan), `/speckit-analyze` and `/speckit-checklist` (before implement). Do not start coding a change without a spec and plan in the repo. Keep all generated specs, plans, and tasks under `specs/<NNN-feature>/` as the source of truth for what is being built. The project constitution lives at `.specify/memory/constitution.md` and governs every plan.

## Conventions

- Targets JVM 11; Kotlin `2.3.21`, AGP `9.0.0-alpha06`, Compose Multiplatform `1.11.0`, Gradle `9.5.0`.
- Compose resources (images, etc.) live under `shared` and are accessed through the generated `Res` object (`timetrackr_app.shared.generated.resources.Res`).

<!-- SPECKIT START -->
For additional context about technologies to be used, project structure,
shell commands, and other important information, read the current plan:
`specs/002-quick-start-stop/plan.md` (latest; builds on `specs/001-timetracker/plan.md`)
<!-- SPECKIT END -->
