# SMART CHARGE LIMIT

Android prototype for Infinix GT 20 Pro (XOS), without root.

## Current prototype
- Battery percentage monitor while the app is open.
- User-configurable target percentage.
- Clear status explaining that monitoring is not the same as cutting electrical charging.
- Diagnostic-first approach: no undocumented charging-control command is sent.

## Important limitation
The presence of the built-in **Bypass Charging** setting does not expose a public Android API for third-party apps to toggle it. This prototype does not claim to activate bypass charging or electrically disconnect the battery. That capability must be verified on the exact XOS build before automation can be implemented.

## Build
Open this repository in Android Studio, or use the GitHub Actions workflow to build a debug APK.
