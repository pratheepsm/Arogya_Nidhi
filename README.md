# Arogya-Nidhi

Arogya-Nidhi is a Kotlin and Jetpack Compose Android app for rural families in Karnataka to check healthcare scheme eligibility, prepare document checklists, and search sample empaneled hospitals offline.

## Tech Stack

- Kotlin
- Jetpack Compose with Material 3
- MVVM with `StateFlow`
- Navigation Compose
- Room Database
- Local JSON assets
- Offline-first sample data

## Features

- Animated splash screen and 3-page onboarding
- Dashboard with Home, Schemes, Hospitals, and Profile tabs
- Stepper-style eligibility quiz with validation
- Decision tree for PM-JAY, Arogya Karnataka, Yeshasvini, Senior Citizen support, and Disability Assistance
- Expandable result cards with benefits, coverage, reasons, and application steps
- Persistent document checklist using Room
- Searchable hospital directory with district search and scheme filters
- Voice assistance buttons powered by Android Text-to-Speech
- Light and dark Material 3 theme
- Login and registration with users stored in the same local Room database
- User-scoped checklist and eligibility history

## Run In Android Studio

1. Open this folder in Android Studio.
2. Let Gradle sync finish.
3. Select the `app` run configuration.
4. Run on an emulator or Android device with API 24 or newer.

No API keys or external service setup are required. Scheme and hospital data are stored in `app/src/main/assets`.

## Important Note

This app is an educational eligibility guide. Final scheme enrollment and benefit approval must be confirmed through official government portals, hospital helpdesks, or district health offices.

## Account Sync Note

The current login system uses the app's local Room database, so saved user data is available on the same installed device. To retrieve the same account on another phone, connect the `ArogyaRepository` auth methods to a remote backend such as Firebase Auth + Firestore, Supabase, or your own API.
