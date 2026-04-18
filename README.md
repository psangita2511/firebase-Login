# 🔥 Firebase Login App

## Overview
Complete Firebase Authentication app with Email/Password and Google Sign-In.

## Setup Steps
1. Go to https://console.firebase.google.com and create a new project
2. Register Android app with package: `com.example.firebaselogin`
3. Download `google-services.json` and place in the `app/` folder (replacing the placeholder)
4. In Firebase Console → Authentication → Sign-in methods, enable:
   - Email/Password ✅
   - Google ✅
5. Add SHA-1 fingerprint for Google Sign-In:
   ```
   ./gradlew signingReport
   ```
   Copy the debug SHA-1 → Firebase Console → Project Settings → Your App → Add fingerprint

## Project Structure
- `SplashActivity` — 2s splash, auto-routes to Home (logged in) or Login
- `LoginActivity` — Email/password + Google Sign-In + Forgot password
- `RegisterActivity` — New account creation
- `HomeActivity` — User profile display + Sign out
- `FirebaseAuthHelper` — All Firebase auth logic (coroutines-based)

## Tech Stack
- Kotlin + Coroutines
- Firebase Auth (BOM 33.7.0)
- Google Sign-In (play-services-auth 21.3.0)
- View Binding
- Material Components
- minSdk 24 / compileSdk 36
