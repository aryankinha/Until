# Play signing

The Play build is signed with a dedicated upload key. The debug key is no longer used for release builds.

## Local key (not in this repository)

| Field | Value |
|---|---|
| Keystore | `~/keystores/until-upload.jks` |
| Alias | `until` |
| Key | RSA 4096, valid 10,000 days |
| SHA-256 | `03:A2:83:BF:B6:FE:27:F1:7A:5B:ED:09:71:39:95:FA:BF:6C:D7:61:7B:A0:06:6A:2E:38:DF:2C:0D:1E:EF:A5` |
| Public certificate | `play/upload-certificate.pem` |

Passwords are in `~/keystores/until-upload.credentials.txt` (mode 600, outside the repo). **Back up the keystore and that file.** Losing the upload key can block updates until Google resets it; the app signing key itself is held by Play.

## Gradle

`keystore.properties` (gitignored) supplies the key:

```
storeFile=/Users/aryankinha/keystores/until-upload.jks
storePassword=…
keyAlias=until
keyPassword=…
```

`keystore.properties.example` is the committed template. Without the properties file, `assembleRelease` falls back to the debug key and prints a warning; that build is not Play-ready.

## Build

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/zulu-17.jdk/Contents/Home
./gradlew bundleRelease
cp app/build/outputs/bundle/release/app-release.aab Until-1.2.1.aab
```

The AAB in the repository is `Until-1.2.1.aab` (versionCode 4, versionName 1.2.1). A local install APK is `Until-1.2.1.apk`.

## Play App Signing

1. Play Console → your app → Test and release → Setup → App integrity.
2. Choose **Play App Signing** with a Google-generated app signing key (recommended).
3. Upload `Until-1.2.1.aab`; Play enrols the upload certificate on the first upload.
4. Download and store the app signing certificate from App integrity for your records.

## Important: phone signature

The phone currently has the debug-signed 1.2 (versionCode 3). A Play install is signed by Google's app signing key, so it will not update over that build — or over the upload-key-signed `Until-1.2.1.apk`. Uninstall Until on the phone before installing from Play. Local countdowns may be lost; Android backup may restore them, but do not rely on it.
