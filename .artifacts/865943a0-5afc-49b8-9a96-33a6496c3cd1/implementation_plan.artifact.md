# Implementation Plan - Fix Unresolved reference 'mMap'

The project fails to build because `MainActivity.kt` contains a code block that attempts to use an undefined `mMap` variable (typical of legacy View-based Google Maps API) inside a Jetpack Compose function. This block is syntactically and architecturally incorrect for the current Compose implementation.

## User Review Required

> [!IMPORTANT]
> I will be removing the broken `mMap` code block. In its place, I will add a "Navigate" button that opens the Google Maps app to show the safe zone location, which is a cleaner and more functional way to provide map support in this context.

## Proposed Changes

### Safezone Locator App

#### [MODIFY] [MainActivity.kt](file:///C:/Users/user/AndroidStudioProjects/SafezoneLocator2/app/src/main/java/com/example/safezonelocator/MainActivity.kt)
- Remove the unresolved `mMap` code block.
- Update `SafeZoneApp` to take an `onNavigate` callback.
- Add a "Navigate to Safe Zone" button when a safe zone is successfully found.
- Pass the `navigateToZone` function from `MainActivity` to `SafeZoneApp`.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:compileDebugKotlin` to ensure the unresolved reference error is gone and the project builds successfully.

### Manual Verification
- Deploy the app to a device/emulator.
- Click "Find Nearest Safe Zone".
- Once a zone is found, click the "Navigate to Safe Zone" button to verify it launches Google Maps with the correct coordinates.
