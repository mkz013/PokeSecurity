# Mobile Security project - Group 12 - documentation

## Group 12 members
1. Anthonie Ochisor
2. Zhuan Moslem
3. Hryhorii Petrenko

## Project summary
- This application was developed by group 12 (we, our, us)
- We implemented 3 UI screens in the application
- Our application features a game where a user can Battle a Pokemon of his like against any other pokemon

## Requirements
### ℹ️ Legend
- :heavy_check_mark: = Implemented
- :x: = Not implemented
- :hourglass: = Work in progress
 
|Status|Description|Details|
|---|---|---|
|| **Application** || 
|:heavy_check_mark:| 2 UI screens
|:heavy_check_mark:| Secure API request
|:heavy_check_mark:| API request with IDOR
|:heavy_check_mark:| Connection to room database
|:heavy_check_mark:| Secure storage
|| **Security** || 
|:heavy_check_mark:| Unsafe storage
|:heavy_check_mark:| Malware
|:heavy_check_mark:| Frida functionality
|:heavy_check_mark:| Detect root and block functionality


## Overview app
Describe the implementation of the following topics.

### Screenshots
- **Main UI Screen**
- ![](ReadmeImages/main.png)
- **Pokemon Battle UI Screen**
- ![](ReadmeImages/battle.png)
- **Profile UI Screen**
- *Add screenshot here*

### Secure API request
- This API request is used in *Main* and *Pokemon Battle* screens.
- ![](ReadmeImages/secure-api.png)

### API request with IDOR
- This API request is used in *Main* and *Pokemon Battle* screens.
- In the *main* it displays the details of selected Pokemon
- In the *Pokemon Battle* it selects and could display the details about pokemon
- ![](ReadmeImages/idor-api.png)


### Room database
Our app uses a Room database to store user account data and application product data.

Room is implemented in:

- `AppDb.kt` - Room database definition
- `UserDAO.kt` - DAO for user credentials
- `ProductDAO.kt` - DAO for product and battle-related data

#### How it works

User credentials are saved when a new user registers.

These stored values are later:

- **used during the login process** in the Login Screen
- **displayed in the Profile Screen** (username and email)


### Secure storage
The application securely stores the user’s profile picture using Android’s encrypted file storage.

Implementation files:

- `SecureImageStorage.kt` - uses `EncryptedFile` and `MasterKey`
- `ProfileScreen.kt` - takes a picture using camera and stores it encrypted

#### How it works

When the user captures a profile photo:

1. `ProfileScreen` calls `captureAndSaveProfilePhoto()`
2. The bitmap is encrypted and saved by `SecureImageStorage.saveEncryptedImage()`
3. The image is later **displayed in the Profile Screen** by decrypting it with `loadEncryptedImage()`

### Unsecure storage
Our app intentionally stores the user password using an **unsafe encryption method** to demonstrate insecure local storage vulnerabilities.

Implementation files:

- `InsecureCrypto.kt` - simple XOR-based “encryption” with a hardcoded key
- `SessionManager.kt` - stores the encrypted password in `SharedPreferences`
- Used by `AuthRepository.kt` during registration and login

#### How it works

During registration:

1. The user password is passed to

   `InsecureCrypto.encryptPassword(password)`

2. The result is saved in:
    - the Room database (as part of the User object)
    - SharedPreferences via `SessionManager.saveUserSession()`
3. The weakly encrypted password is then **used during login** to validate the user

### Malware

#### 1\. Architectural Strategy

- **Concept:** Embed a Metasploit reverse TCP payload into a legitimate app (PokeSec) while maintaining original functionality.

- **Isolation:** Payload runs in a dedicated :pwned process forked from Zygote to prevent main app crashes.

- **Trigger:** Malicious service starts in MainActivity.onCreate() after repository initialization but before UI rendering.

#### 2\. Implementation Methodology

**Phase 1: Preparation**

- Generate the Meterpreter payload using msfvenom (Android reverse TCP).
- Decompile both the legitimate target APK and the generated payload APK using apktool.

**Phase 2: Smali Integration**

- Copy the `com/metasploit/stage/` directory from the payload to the target's smali folder.
- Make sure to update the *minSDKVersion* in `apktool.yml`
- Delete the *MainActivity.smali*  from `/com/metasploit/stage`

**Phase 3: Hook Injection**

- Locate MainActivity.smali in the target application.
- Inject the startService intent call immediately after the authRepository assignment.
- Ensure the hook is placed before setContent to avoid ANR (Application Not Responding) errors.

**Phase 4: Manifest Configuration**

- Edit `AndroidManifest.xml` to declare the MainService with android:process=":pwned".
- Add the MainBroadcastReceiver to handle *BOOT_COMPLETED*  events.
- Inject required permissions: *INTERNET*, *WAKE_LOCK* from `AndroidManifest.xml` from our malicious payload

**Phase 5: Build & Sign**

- Rebuild the modified package using apktool b.
- Generate a new keystore using keytool.
- Sign the final trojanized application with the new generated keystore.


#### 3\. Verification & Testing

- **Process Check:** Run adb shell ps | grep ktsec to confirm the main app and :pwned process are running separately.
- **Network Check:** verify the Metasploit handler (msfconsole) receives the session within 2-5 seconds of launch.
- **Persistence Check:** Reboot the device (adb reboot) and verify the service restarts automatically via Logcat.

### Frida
Detail implementation of Frida
- This projects features 2 Frida scripts
    1. Frida script which injects code at runtime to make player always win the Pokemon battle.
    2. Frida scripts that exploits IDOR vulnerability and changes both pokemon IDs' to *50*.
- [\[Frida Scripts\]](https://gitlab.ti.howest.be/ti/2025-2026/s3/mobilesecurity/students/group-12/demoscripts)

### Root
The app detects whether the device is rooted and **blocks access to the main functionality** if root is detected.

Implementation files:

- `RootCheck.kt` - root detection logic
- `AuthViewModel.kt` - exposes `isRooted` state and controls block/unblock
- `MainActivity.kt` - checks for root and navigates to the RootBlocked screen
- `RootBlockedScreen.kt` - shown when root is detected

#### How it works

1. On app startup, `MainActivity` calls `authViewModel.checkRoot(context)`
2. `RootCheck.isDeviceRooted()` searches for:
    - known su binaries
    - suspicious directories
    - Magisk traces
3. If rooted:
    - the app **redirects the user to RootBlockedScreen**
    - main screens and features become inaccessible


## Link to Panopto video
https://howest.cloud.panopto.eu/Panopto/Pages/Viewer.aspx?id=bfd28eb4-68e9-4fa1-83d3-b3b401257ada

## Repositories
- Code
  - [\[Code\]](https://gitlab.ti.howest.be/ti/2025-2026/s3/mobilesecurity/students/group-12/hello-world)
- FЯIDA scripts
  - [\[Frida Scripts\]](https://gitlab.ti.howest.be/ti/2025-2026/s3/mobilesecurity/students/group-12/demoscripts)