# Number 1 — Saving event locations

This update completes the location persistence/geocoding work assigned to #1.

## What changed

- `EventEditViewModel.kt` now clears saved latitude/longitude whenever the user changes the location text, preventing coordinates for an old address from being saved with a new address.
- Saving an event geocodes a non-empty location when coordinates are missing, then stores the location name, latitude, and longitude together in the `Event` sent to Room.
- Editing an event without changing its location reuses its saved coordinates instead of geocoding the same address again.
- Clearing the location saves null for the location name and both coordinates.
- Failed lookups and invalid coordinate values stop the save and show a useful error instead of storing incorrect coordinates.
- The save uses a snapshot of the form values so the address and coordinates stay matched while the asynchronous geocoder lookup runs.
- `AndroidManifest.xml` now declares internet access for the geocoding service.

## Existing repository work retained

- `Event.kt` already contains `placeName`, `latitude`, and `longitude`.
- `EventDatabase.kt` already contains the Room migration from database version 1 to 2 that adds those columns.
- `EventRepository.kt` and `EventDao.kt` already persist and retrieve the full `Event` entity, including the location fields.
- The location text field already exists in the screen. No geofencing behavior or location-screen redesign was added; those remain with the other assigned roles.

## Verification

A Gradle compile was attempted, but this environment could not download Gradle 9.5.0 because network access to `services.gradle.org` was unavailable. Please open the project in Android Studio and run **Build > Make Project** to complete the build verification.
