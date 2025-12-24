# Nearby Places Map App

React Native UI + Android native (Kotlin) MVVM sample for the interview assignment.

## What I implemented

- Android MVVM (clear separation):
  - `repository` (LocationRepository): location access (FusedLocationProvider), permission checks, mocked nearby places and distance computation. Returns results asynchronously via callbacks and reports errors `permission_denied` / `location_disabled`.
  - `viewmodel` (LocationViewModel): business logic and state boundary — exposes `loadPlaces(callback)` and delegates to repository.
  - `nativemodule` (LocationModule): React Native bridge exposing `getNearbyPlaces()` that resolves/rejects a JS `Promise` with place data.
  - `model` (`Place`): simple data class.

- React Native (`App.tsx`): UI only. Requests Android runtime permission, calls `LocationModule.getNearbyPlaces()`, renders `react-native-maps` with markers and shows name+distance in marker description.

## Error handling

- `permission_denied`: returned by native code when location permission missing (RN requests permission before calling the native module).
- `location_disabled`: returned when device location providers are disabled.
- Other native errors returned as `ERR_LOCATION` promise rejection.

## How to run

1. Ensure Android SDK and JDK are installed and `JAVA_HOME` is set.
2. Install JS deps and native map dependency (if not already):

```bash
npm install
# follow react-native-maps install steps for Android (see their README)
```

3. Build the Android app:

```powershell
cd android
.\gradlew.bat clean
.\gradlew.bat :app:assembleDebug
```

4. Start Metro and run on a device/emulator:

```bash
npx react-native start
npx react-native run-android
```

## Files to inspect

- `android/app/src/main/java/com/nearbyplacesapp/model/Place.kt`
- `android/app/src/main/java/com/nearbyplacesapp/repository/LocationRepository.kt`
- `android/app/src/main/java/com/nearbyplacesapp/viewmodel/LocationViewModel.kt`
- `android/app/src/main/java/com/nearbyplacesapp/nativemodule/LocationModule.kt`
- `App.tsx` (React Native UI using `react-native-maps`)

## Google Maps API Key (Android)

This app uses `react-native-maps` for the map UI. To display Google Maps tiles on Android you must provide a valid Google Maps API key and add it to the Android manifest inside the `<application>` tag. Replace the placeholder value with your API key:

```xml
<meta-data
  android:name="com.google.android.geo.API_KEY"
  android:value="YOUR_GOOGLE_MAPS_API_KEY" />
```

Place the snippet in `android/app/src/main/AndroidManifest.xml` inside the `<application>` element (before the `<activity>` declaration). Example:

```xml
<application ...>
  <!-- Google Maps API key: replace YOUR_GOOGLE_MAPS_API_KEY with a valid key -->
  <meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="YOUR_GOOGLE_MAPS_API_KEY" />
  <activity android:name=".MainActivity" ...>
    ...
  </activity>
</application>
```

How to obtain a key:
- Go to the Google Cloud Console → APIs & Services → Credentials.
- Create (or reuse) an API key and enable the **Maps SDK for Android** for your project.
- (Recommended) Restrict the key to Android apps by package name and SHA-1 fingerprint.

After adding the key, rebuild the Android app:

```powershell
cd android
.\gradlew.bat clean
.\gradlew.bat :app:assembleDebug
```

If you don't provide a key the app will still run but map tiles may not display; the native mock/fallback behavior for nearby places still works and will show mock data when location is unavailable.

## Notes / Next steps I can help with

- Wire a real Places API in `LocationRepository` (instead of mocks).
- Implement native-side permission request flow using `Activity` callbacks (so RN won't have to request permission manually).
- Add unit tests for repository and small instrumentation tests.

If you want I can now: (A) wire a remote API, (B) implement native permission flow, or (C) add tests — tell me which.
This is a new [**React Native**](https://reactnative.dev) project, bootstrapped using [`@react-native-community/cli`](https://github.com/react-native-community/cli).

# Getting Started

> **Note**: Make sure you have completed the [Set Up Your Environment](https://reactnative.dev/docs/set-up-your-environment) guide before proceeding.

## Step 1: Start Metro

First, you will need to run **Metro**, the JavaScript build tool for React Native.

To start the Metro dev server, run the following command from the root of your React Native project:

```sh
# Using npm
npm start

# OR using Yarn
yarn start
```

## Step 2: Build and run your app

With Metro running, open a new terminal window/pane from the root of your React Native project, and use one of the following commands to build and run your Android or iOS app:

### Android

```sh
# Using npm
npm run android

# OR using Yarn
yarn android
```

### iOS

For iOS, remember to install CocoaPods dependencies (this only needs to be run on first clone or after updating native deps).

The first time you create a new project, run the Ruby bundler to install CocoaPods itself:

```sh
bundle install
```

Then, and every time you update your native dependencies, run:

```sh
bundle exec pod install
```

For more information, please visit [CocoaPods Getting Started guide](https://guides.cocoapods.org/using/getting-started.html).

```sh
# Using npm
npm run ios

# OR using Yarn
yarn ios
```

If everything is set up correctly, you should see your new app running in the Android Emulator, iOS Simulator, or your connected device.

This is one way to run your app — you can also build it directly from Android Studio or Xcode.

## Step 3: Modify your app

Now that you have successfully run the app, let's make changes!

Open `App.tsx` in your text editor of choice and make some changes. When you save, your app will automatically update and reflect these changes — this is powered by [Fast Refresh](https://reactnative.dev/docs/fast-refresh).

When you want to forcefully reload, for example to reset the state of your app, you can perform a full reload:

- **Android**: Press the <kbd>R</kbd> key twice or select **"Reload"** from the **Dev Menu**, accessed via <kbd>Ctrl</kbd> + <kbd>M</kbd> (Windows/Linux) or <kbd>Cmd ⌘</kbd> + <kbd>M</kbd> (macOS).
- **iOS**: Press <kbd>R</kbd> in iOS Simulator.

## Congratulations! :tada:

You've successfully run and modified your React Native App. :partying_face:

### Now what?

- If you want to add this new React Native code to an existing application, check out the [Integration guide](https://reactnative.dev/docs/integration-with-existing-apps).
- If you're curious to learn more about React Native, check out the [docs](https://reactnative.dev/docs/getting-started).

# Troubleshooting

If you're having issues getting the above steps to work, see the [Troubleshooting](https://reactnative.dev/docs/troubleshooting) page.

# Learn More

To learn more about React Native, take a look at the following resources:

- [React Native Website](https://reactnative.dev) - learn more about React Native.
- [Getting Started](https://reactnative.dev/docs/environment-setup) - an **overview** of React Native and how setup your environment.
- [Learn the Basics](https://reactnative.dev/docs/getting-started) - a **guided tour** of the React Native **basics**.
- [Blog](https://reactnative.dev/blog) - read the latest official React Native **Blog** posts.
- [`@facebook/react-native`](https://github.com/facebook/react-native) - the Open Source; GitHub **repository** for React Native.
