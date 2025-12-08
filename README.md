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
Our app's Room database mainly stores user credentials, which are used in *Main* screen for Logon process and displayed in *Profile* screen.s

### Secure storage
Type of data stored used in screen x and displayed in screen y.

### Unsecure storage
Type of data stored used in screen x and displayed in screen y.

### Malware
Implementation of malware.

### Frida
Detail implementation of Frida
- This projects features 2 Frida scripts
    1. Frida script which injects code at runtime to make player always win the Pokemon battle.
    2. Frida scripts that exploits IDOR vulnerability and changes both pokemon IDs' to *50*.
- [\[Frida Scripts\]](https://gitlab.ti.howest.be/ti/2025-2026/s3/mobilesecurity/students/group-12/demoscripts)

### Root
Implementation of the detecting root and block functionality.

## Link to Panopto video
https://

## Repositories
- Code
  - [\[Code\]](https://gitlab.ti.howest.be/ti/2025-2026/s3/mobilesecurity/students/group-12/hello-world)
- FЯIDA scripts
  - [\[Frida Scripts\]](https://gitlab.ti.howest.be/ti/2025-2026/s3/mobilesecurity/students/group-12/demoscripts)