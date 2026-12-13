# BizManager — Small Business Management & Inventory ERP (Android)

Java 17 + XML + Material Design 3 + MVVM + Hilt + Room (Offline-First) + WorkManager + Firebase (Auth, Firestore, Storage, Cloud Functions, App Check).

## Setup & Build Instructions

1. **Open in Android Studio** (Ladybug or newer with JDK 17 & Android SDK 35).
2. **Add Firebase Configuration**:
   - Create a Firebase project and register Android apps for `com.bizmanager.app` (release) and `com.bizmanager.app.debug` (debug) with your SHA-1 / SHA-256 signing fingerprints.
   - Enable **Google Sign-In**, **Email/Password**, **Cloud Firestore**, **Firebase Storage**, and **App Check (Play Integrity)**.
   - Download `google-services.json` and place it at `BizManager/app/google-services.json`.
3. **Run Unit Tests & Build**:
   ```bash
   ./gradlew testDebugUnitTest
   ./gradlew assembleDebug
   ```
4. **Deploy Firebase Backend** (from `BizManager/firebase/`):
   ```bash
   cd firebase/functions && npm install && cd ..
   firebase deploy --only firestore,storage,functions
   ```
5. **Release Build**:
   Configure your release keystore in `app/build.gradle` (or `gradle.properties`) and run:
   ```bash
   ./gradlew bundleRelease
   ```
