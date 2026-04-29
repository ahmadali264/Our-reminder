# ⚡ QUICK COMMANDS REFERENCE

## 🚀 Installation Commands

### Install to Device
```powershell
cd "C:\Users\HassanUsman\AndroidStudioProjects\OurReminder"
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot"
.\gradlew installDebug
```

### Uninstall from Device
```powershell
adb uninstall com.example.ourreminder
```

### Reinstall (Clean + Install)
```powershell
adb uninstall com.example.ourreminder
.\gradlew installDebug
```

### Manual APK Install
```powershell
adb install "C:\Users\HassanUsman\AndroidStudioProjects\OurReminder\app\build\outputs\apk\debug\app-debug.apk"
```

---

## 🔨 Build Commands

### Build Debug APK
```powershell
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot"
.\gradlew assembleDebug
```

### Clean Build
```powershell
.\gradlew clean assembleDebug
```

### Check Build Status
```powershell
.\gradlew --version
```

---

## 🧪 Testing Commands

### View App Logs
```powershell
adb logcat | grep "com.example.ourreminder"
```

### Clear App Data
```powershell
adb shell pm clear com.example.ourreminder
```

### Grant Permissions
```powershell
adb shell pm grant com.example.ourreminder android.permission.POST_NOTIFICATIONS
adb shell pm grant com.example.ourreminder android.permission.SCHEDULE_EXACT_ALARM
adb shell pm grant com.example.ourreminder android.permission.RECEIVE_BOOT_COMPLETED
```

### View Device Info
```powershell
adb shell getprop ro.build.version.sdk
```

---

## 🔍 Debugging Commands

### Open App
```powershell
adb shell am start -n com.example.ourreminder/.MainActivity
```

### Force Stop App
```powershell
adb shell am force-stop com.example.ourreminder
```

### Check App Processes
```powershell
adb shell ps | grep ourreminder
```

### View Database
```powershell
adb shell "run-as com.example.ourreminder cat /data/data/com.example.ourreminder/databases/our_reminder.db"
```

---

## 🎯 Common Workflows

### Full Fresh Install & Test
```powershell
cd "C:\Users\HassanUsman\AndroidStudioProjects\OurReminder"
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot"
adb uninstall com.example.ourreminder
.\gradlew clean installDebug
# App now ready on device
```

### Quick Rebuild After Code Change
```powershell
.\gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Monitor Logs During Test
```powershell
adb logcat | grep ourreminder
# In another terminal:
# Create task or trigger notification
# Watch log output
```

---

## 📂 File Locations

### APK Output
```
C:\Users\HassanUsman\AndroidStudioProjects\OurReminder\app\build\outputs\apk\debug\app-debug.apk
```

### Source Code
```
C:\Users\HassanUsman\AndroidStudioProjects\OurReminder\app\src\main\java\com\example\ourreminder\
```

### Database (on device)
```
/data/data/com.example.ourreminder/databases/our_reminder.db
```

### App Logs
```
Android Studio → Logcat → Filter: "com.example.ourreminder"
```

---

## ⚙️ Configuration

### Set Java Home (permanent)
```powershell
# Add to PowerShell profile
[Environment]::SetEnvironmentVariable('JAVA_HOME', 'C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot', 'User')
```

### List Connected Devices
```powershell
adb devices
```

### Set Default Device (if multiple)
```powershell
$env:ANDROID_SERIAL="device_id_here"
.\gradlew installDebug
```

---

## 🔔 Notification Testing

### Trigger Notification Manually
```powershell
# Via adb (requires app to have listener)
adb shell am broadcast -a com.example.ourreminder.TRIGGER_ALARM
```

### Schedule Test Task
1. Open app
2. Tap FAB (+)
3. Enter: "Test Notification"
4. Tap +1h (or multiple times for past)
5. Tap Save
6. Wait or check Logcat

---

## 🐛 Troubleshooting Commands

### Check Permission Status
```powershell
adb shell dumpsys package com.example.ourreminder | grep PERMISSION
```

### Verify Receivers Registered
```powershell
adb shell dumpsys package resolvers | grep ourreminder
```

### Check Notification Channels
```powershell
adb shell cmd notification list_channels com.example.ourreminder
```

### View Active Alarms
```powershell
adb shell dumpsys alarm | grep ourreminder
```

---

## 📊 Gradle Tasks

### List Available Tasks
```powershell
.\gradlew tasks
```

### Run Tests
```powershell
.\gradlew test
```

### Build & Test
```powershell
.\gradlew build
```

### Generate Build Report
```powershell
.\gradlew build --scan
```

---

## 🎬 One-Liners

### Install & Launch
```powershell
.\gradlew installDebug && adb shell am start -n com.example.ourreminder/.MainActivity
```

### Clean & Install
```powershell
adb uninstall com.example.ourreminder; .\gradlew clean installDebug
```

### Build & Check Size
```powershell
.\gradlew assembleDebug; (Get-Item "app/build/outputs/apk/debug/app-debug.apk").Length / 1MB
```

### Install & Watch Logs
```powershell
.\gradlew installDebug; adb logcat | grep ourreminder
```

---

## 🎯 Quick Verification

### Verify Installation
```powershell
adb shell pm list packages | grep ourreminder
# Should output: package:com.example.ourreminder
```

### Check App Version
```powershell
adb shell dumpsys package com.example.ourreminder | grep versionName
```

### List App Files
```powershell
adb shell ls -la /data/data/com.example.ourreminder/
```

---

## 📱 Emulator Commands

### List Emulators
```powershell
emulator -list-avds
```

### Start Emulator
```powershell
emulator -avd Pixel_API_30 &
```

### Boot Into Safe Mode
```powershell
adb reboot safe
```

### Simulate Device Reboot
```powershell
adb reboot
```

---

## 💾 Backup & Restore

### Backup App Data
```powershell
adb backup -apk -shared -all -f backup.ab
```

### Restore App Data
```powershell
adb restore backup.ab
```

---

## 🚀 Production Deployment

### Sign Release APK
```powershell
jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore keystore.jks app-release-unsigned.apk my_key_alias
```

### Build Release
```powershell
.\gradlew bundleRelease
```

### Output Location
```
app/build/outputs/bundle/release/app-release.aab
```

---

**💡 Tip**: Save this file for quick reference!

*Last Updated: April 29, 2026*

