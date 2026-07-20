# Implementation Plan - Fix Unresolved reference 'mMap'

The project fails to build because `MainActivity.kt` contains a code block that attempts to use an undefined variable `mMap` and an inaccessible `uiState` variable within the `navigateToZone` function.

## Proposed Changes

### [MODIFY] [MainActivity.kt](file:///C:/Users/user/AndroidStudioProjects/SafezoneLocator2/app/src/main/java/com/example/safezonelocator/MainActivity.kt)

1.  **Fix `navigateToZone`**: Remove the code that attempts to add a marker to `mMap`. This code is currently invalid because there is no in-app Google Map instance, and it also tries to access `uiState` which is not in scope.
2.  **Update `SafeZoneApp` signature**: Add an `onNavigate` parameter to the `SafeZoneApp` Composable to allow it to trigger navigation.
3.  **Update `setContent`**: Pass the `navigateToZone` function to `SafeZoneApp`.
4.  **Add Navigate Button**: In `SafeZoneApp`, add a "Navigate" button that appears when a safe zone is successfully found.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:compileDebugKotlin` to ensure the unresolved reference error is resolved.

### Manual Verification
- Deploy the app and verify that "Find Nearest Safe Zone" works.
- Verify that once a zone is found, a "Navigate" button appears.
- Click "Navigate" and verify it attempts to open Google Maps for navigation.
