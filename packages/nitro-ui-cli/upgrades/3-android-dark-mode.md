# Native revision 3 for Android dark mode

## Android

1. In `android/app/src/main/AndroidManifest.xml`, add `android:configChanges="uiMode"` to the `<activity>` whose class extends `NitroActivity`. If the Activity already lists configuration changes, add `uiMode` to that list.

   ```xml
   <activity android:name=".MainActivity" android:configChanges="uiMode" android:exported="true">
   ```

   A switch between light and dark mode then reaches the running Activity, whether `Appearance.setColorScheme` or the system makes it. Without the attribute Android destroys and recreates the Activity for every switch, which blanks the screen for a moment. The app ends up in the same state either way.

2. If your Activity or a local module reads the theme or night-qualified resources once and keeps the result, read them again when the mode changes. Override `onConfigurationChanged` in the Activity. A module that implements `ActivityAttachment` gets `onConfigurationChanged` after the Activity has applied the new theme.

## Verify the upgrade

Run `bun run nitro-ui prepare`, then build and launch the Android app. Switch the system between light and dark mode while the app is open, and call `Appearance.setColorScheme` if the app uses it. Check that the screen, the system bar icons and any native views of your own follow. Then run `bun run nitro-ui upgrade --complete --platform android` and commit the new `android/nitro-ui.json` with the manifest edit.
