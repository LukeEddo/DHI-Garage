# DHI Garage 0.8
Run bash build.sh with JDK 17, ANDROID_HOME pointing to an SDK with platform 35 and build-tools 35.0.0, and KEYSTORE pointing to your own Android signing keystore. The test APK signing key is excluded. A different key requires a fresh install and uninstalling erases records.
Records are private to this installation. No account, backup or sync. Dates use local time. Enable notifications via Date reminders. The daily check runs around 9 am subject to Android scheduling. There is no catch-up for missed alerts. Odometer reminders are on-screen only. Updating a log does not change existing reminder dates unless explicitly supplied at creation.

Tap Switch car or the vehicle photo to select or add a vehicle. Edit car changes only the selected vehicle. On upgrade, the previous record becomes vehicle one and a blank Pathfinder is added. The new format is written on first save or switch. Running costs show the current vehicle and a combined total for the selected period. Date notifications cover all vehicles.


## Build (GitHub Actions)
Push to main builds DHI-Garage-v0.8.apk as a workflow artifact. Binary PNG assets and the clipboard launcher icon are stored base64-encoded (*.png.b64, connector is UTF-8 only) and decoded in CI / by build.sh. Signing: set Actions secrets KEYSTORE_B64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD for a persistent key; without them CI generates a new ephemeral key each run (fresh install required, records erased). Luke approved a new key for v0.8 and will delete the old install. Never commit a keystore or passwords.
