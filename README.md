# Sakura Alarm 🌸

A kawaii anime-inspired Android alarm app. The interface is built with HTML, CSS and JavaScript inside an Android WebView; exact alarm scheduling and playback are handled by native Kotlin components.

## Build with GitHub Actions
1. Push this repository to GitHub.
2. Open **Actions**.
3. Select **Build Sakura Alarm APK** and run it, or push to `main`.
4. Download the `Sakura-Alarm-debug` artifact from the completed workflow.

## Notes
- Android 12+ may require the user to allow **Alarms & reminders** (exact alarms) in system settings.
- Android 13+ requires notification permission for alarm notifications.
- The app uses the device's default alarm sound.
- Test alarm behavior on the target phone, including battery optimization and lock-screen behavior. Device manufacturers may impose additional background restrictions.
- The included mascot is a CSS illustration placeholder. Replace it with your own licensed artwork in `app/src/main/assets/www/images/` if desired.
