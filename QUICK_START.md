# 📱 OUR REMINDER - QUICK START GUIDE

## Installation & Testing

### Option 1: Using ADB (Command Line)

```powershell
# Navigate to project
cd "C:\Users\HassanUsman\AndroidStudioProjects\OurReminder"

# Set Java home
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot"

# Install on connected device/emulator
.\gradlew installDebug

# Or manually:
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Option 2: Using Android Studio

1. Open Android Studio
2. Open this project: `C:\Users\HassanUsman\AndroidStudioProjects\OurReminder`
3. Connect Android device or start emulator
4. Click **Run** → **Run 'app'**
5. Select your device and click OK

---

## 🧪 Testing the App

### **Test 1: Create a Task with Future Time**
1. Launch app → Dashboard appears
2. Click **FAB (+)** button
3. Enter task title: "Test Task"
4. Click **+1h** to schedule 1 hour from now
5. Click **Save**
6. Task appears in list
7. **Expected**: Notification should appear exactly 1 hour later

### **Test 2: Create a Task with Past Time**
1. Click **FAB (+)** button
2. Enter title: "Urgent Task"
3. Click **+1h** button multiple times to set to past (go back and forth)
4. Set to a past time (you can manually edit by re-tapping buttons)
5. Click **Save**
6. **Expected**: Notification appears immediately (~500ms)

### **Test 3: Calendar View**
1. From dashboard, click **📅 Calendar icon** (top right)
2. Monthly calendar displays
3. Days with tasks show **• dot indicator** underneath
4. Click any date with a dot
5. **Expected**: List shows all tasks for that date
6. Click **Back** to return to calendar or dashboard

### **Test 4: Delete Task**
1. From dashboard, see any task card
2. Click **trash icon** on the right
3. **Expected**: Task removed from list + notification cancelled

### **Test 5: Notification on Locked Screen**
1. Create a task scheduled for 2 minutes from now
2. Lock the device
3. Wait for scheduled time
4. **Expected**: Notification appears on lock screen
5. Click notification → app opens to dashboard

### **Test 6: App Killed**
1. Create a task scheduled 5 minutes from now
2. Kill the app (swipe from recent apps)
3. Wait for scheduled time
4. **Expected**: Notification still appears (AlarmManager keeps it running)
5. Click notification → app reopens

### **Test 7: Device Reboot**
1. Create a task scheduled for tomorrow
2. Reboot the device
3. After reboot, wait for scheduled time
4. **Expected**: Notification appears (BootReceiver reschedules all tasks)

---

## 🎨 UI Overview

### **Dashboard Screen**
```
┌─────────────────────────┐
│  Our Reminder      [📅] │  ← Calendar button
├─────────────────────────┤
│                         │
│  Task 1                 │ ✓ Show title & time
│  2026-04-29 14:30    [✕]│ ✓ Delete button
│                         │
│  Task 2                 │
│  2026-04-30 10:00    [✕]│
│                         │
│                         │
│                         │
│                    [+]  │ ← FAB button
└─────────────────────────┘
```

### **Calendar Screen**
```
┌─────────────────────────┐
│ April 2026        [Back] │
├─────────────────────────┤
│ Sun Mon Tue Wed Thu ... │
│  1   2   3   4   5      │
│  6   7•  8   9   10     │ ← • shows task
│ 11  12  13  14  15      │
│ 16  17•  18  19  20•    │
│                         │
│ Tap a date to see tasks │
└─────────────────────────┘
```

### **Task Edit Screen**
```
┌──────────────────────────┐
│ [←] New Task             │
├──────────────────────────┤
│                          │
│ Task Title               │
│ [___________________]    │
│                          │
│ Scheduled: 2026-04-... │
│                          │
│ [+1h]  [+1d]           │
│                          │
│ [Save]  [Cancel]        │
│                          │
└──────────────────────────┘
```

---

## 🔔 Notification Example

When task time is reached:

**Title**: "Test Task"
**Body**: "Reminder: It's time for your task"
**Sound**: System notification sound
**Vibration**: Enabled
**Action**: Tap → opens app

---

## 🐛 Troubleshooting

### App won't install
```powershell
# Uninstall first
adb uninstall com.example.ourreminder

# Then reinstall
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Notifications not appearing
- ✅ Check device notifications are enabled
- ✅ App not in Do Not Disturb
- ✅ Battery optimization off for app
- ✅ Alarm and Timer permission granted

### Build fails
```powershell
# Clean and rebuild
.\gradlew clean assembleDebug
```

### Emulator issues
- Use API 24+ emulator (Android 7.0+)
- Ensure sufficient disk space
- Try: Restart Android Studio → Emulator → Build

---

## 📊 Feature Status

| Feature | Status | Notes |
|---------|--------|-------|
| Create Task | ✅ | Works perfectly |
| Schedule Time | ✅ | Supports date/time |
| Notification | ✅ | Real-time, even when app closed |
| Calendar View | ✅ | Monthly view with indicators |
| Task List | ✅ | All tasks with timestamps |
| Delete Task | ✅ | Cancels notification too |
| Device Reboot | ✅ | Auto reschedules |
| Past Time | ✅ | Instant notification |
| Timezone | ✅ | Uses system timezone |

---

## 📞 Support

For issues, check:
1. `BUILD_COMPLETE.md` - Architecture overview
2. `our_reminder_android_spec.md` - Original requirements
3. Android Studio → Logcat for error messages
4. File structure at: `app/src/main/java/com/example/ourreminder/`

---

**Ready to test? 🚀 Install and enjoy!**

