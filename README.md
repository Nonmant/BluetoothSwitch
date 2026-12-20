# Bluetooth Switch 1.0

**[Download the signed APK](https://github.com/Nonmant/BluetoothSwitch/releases/download/v1.0/BluetoothSwitch-1.0.apk)** · [Release notes and checksum](https://github.com/Nonmant/BluetoothSwitch/releases/tag/v1.0) · [Build APK](https://github.com/Nonmant/BluetoothSwitch/actions/workflows/build-apk.yml)

Turn Bluetooth on or off from Quick Settings without opening Samsung’s device list. The small tile works with any paired devices. You can also have the phone connect to your favorite headphones when you turn Bluetooth on.

The tile lights up when Bluetooth is on, even if no device is connected. Turning Bluetooth off disconnects all Bluetooth devices. Samsung’s original button remains available for pairing.

## One-time setup

You need a Samsung phone running Android 13 or later with **Notification received** and **Bluetooth** actions available in Modes and Routines. Setup takes two routines and an optional third one for your preferred device.

1. Install the [signed APK](https://github.com/Nonmant/BluetoothSwitch/releases/download/v1.0/BluetoothSwitch-1.0.apk), open **Bluetooth switch** and allow notifications. Tap **Add to Quick Settings** and confirm.
2. Tap **Samsung Routines → Routines → +**. Under **If**, choose **Notification received**. If prompted, granting notification access to Modes and Routines lets Samsung read all notifications, including personal messages. Bluetooth Switch itself cannot read them.
3. Under **Apps**, select only **Bluetooth switch**. Choose **Notification with specific keyword**, enter one keyword from the table, tap **+**, then **Done**.
4. Under **Then**, search for Bluetooth and choose the matching action. Save the routine and repeat for each row you need.

   | Routine name | Keyword | Action |
   | --- | --- | --- |
   | Bluetooth on | `RadioOn` | Bluetooth → On |
   | Bluetooth off | `RadioOff` | Bluetooth → Off |
   | Preferred device (optional) | `AudioLink` | Connect to a Bluetooth device → select the paired device |

5. If you set up **Preferred device**, enable **Connect a preferred device** in Bluetooth Switch. This option starts off. Without it, Android handles automatic reconnection.

## Change headphones

Pair your new headphones in Bluetooth settings. Open **Modes and Routines → Routines → Preferred device → Edit → Connect to a Bluetooth device**. Select the new headphones and save. Samsung stores the selection on the phone. You can change it without reinstalling the app.

## Check the connection

Tap the small tile with the phone unlocked. The app sends a short, silent notification to trigger the corresponding routine. If the tile shows **Allow notifications**, check that Bluetooth Switch notifications and its **Routine signals** channel are enabled. If it shows **Check routines**, verify the app selection, keyword and action in both required routines.

The optional routine runs only after this tile turns Bluetooth on. Check that the selected headphones are ready to connect. On a Galaxy S23 with One UI 8, both directions worked without opening the scanner. The optional routine connected paired headphones in the background, including when Quick Settings was closed immediately after tapping.

The app only requests notification permission. It has no internet permission and does not read your paired device list. To remove it, delete the routines, remove the tile and uninstall Bluetooth Switch. Revoke Samsung’s notification access if you enabled it solely for these routines.

## GitHub Actions

[Build APK](https://github.com/Nonmant/BluetoothSwitch/actions/workflows/build-apk.yml) builds the app and checks its package, launcher, alignment and archive integrity on pushes and pull requests to `main`, published releases and manual runs. The `BluetoothSwitch-unsigned` artifact requires signing. Use the [signed release](https://github.com/Nonmant/BluetoothSwitch/releases/download/v1.0/BluetoothSwitch-1.0.apk) for installation.

The optional signing job is disabled by default. It requires a manual run on `main`, the repository variable `RELEASE_SIGNING_ENABLED=true` and signing credentials in the restricted `release` environment. It verifies the signing certificate before uploading the artifact.

## Build and sign locally

Install Bash, zip, JDK 17, Android SDK Platform 34 and Build Tools 34.0.0. Set `JAVA_HOME` to the JDK directory and `ANDROID_HOME` to the SDK directory. Run `./build.sh` to create `out/BluetoothSwitch-unsigned.apk`.

For your first local build, generate your own signing key outside the repository. Keep the key and password for updates. Android requires the same signing key when updating an existing installation.

```bash
"$JAVA_HOME/bin/keytool" -genkeypair -keystore "$HOME/BluetoothSwitch.p12" \
  -alias tile -keyalg RSA -keysize 3072 -validity 10000
```

Sign and verify each build. The signing tool prompts for the password.

```bash
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/build-tools/34.0.0:$PATH"
apksigner sign --ks "$HOME/BluetoothSwitch.p12" \
  --out out/BluetoothSwitch-1.0.apk out/BluetoothSwitch-unsigned.apk
apksigner verify out/BluetoothSwitch-1.0.apk
```
