# AURA — Women's Safety App (Prototype)

An Android prototype built with Kotlin and XML.

> **Safety note:** AURA is not an emergency service. Its SOS feature opens an SMS draft for the user to review and send. It does not send messages automatically or dispatch help. Do not rely on this prototype in an emergency.

## Current screens

- Login and registration for a local demo account.
- Home map with a crime heatmap based on the bundled CSV data.
- Experimental danger-level prediction screen using the bundled TensorFlow Lite model.
- Legal information and a scripted, keyword-based chat helper. It is not legal advice.
- SOS SMS draft addressed to a user-entered emergency contact, with a maps link when location permission and a location fix are available.

Other dashboard actions are demo placeholders. The app does not provide voice-activated SOS, AR scanning, emotion recognition, wearable integration, behavioral profiling, or automatic alerts to police or emergency contacts.

## Run the app

1. Clone this repository and open the project folder in Android Studio.
2. Create a Google Maps API key restricted to the Android package `com.example.aura`, the appropriate signing-certificate SHA-1 fingerprint, and Maps SDK for Android.
3. Add the key to the project-root `local.properties` file:

   ```properties
   MAPS_API_KEY=your_restricted_key
   ```

   `local.properties` is local configuration and must not be committed.

4. Sync Gradle and run the app on an Android device or emulator. The SOS flow requires an SMS app; it asks for location permission before adding a location link.

## SOS behavior

The first SOS use asks for an emergency contact number and stores it on the device. AURA then opens the SMS app with a draft and a location link when available. The user must review and send the message. AURA does not place calls or contact responders.
