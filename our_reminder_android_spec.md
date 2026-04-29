# 📱 OUR REMINDER — Native Android App (Enhanced Spec)

## 🚨 CRITICAL INSTRUCTION
- UI MUST exactly match the provided Figma design
- Pixel-perfect implementation required (colors, spacing, typography)
- No UI deviations allowed

Figma:
https://www.figma.com/design/b95SlrXWt9QxtJ13PRjcif/Untitled?node-id=0-1&t=yBDLESSAoHUI5Wy6-1

---

## 📌 Project Overview
Native Android task management app with:
- Authentication
- Task reminders
- Notifications
- Calendar integration

---

## 🏗️ Tech Stack
- Kotlin
- MVVM + Clean Architecture
- Jetpack Components
- Room DB
- Retrofit
- Hilt (DI)
- Coroutines + Flow

---

## 🔔 NEW FEATURE 1: SMART REMINDER NOTIFICATIONS

### Requirement
- When task time is reached → notification MUST trigger instantly

### Implementation (MANDATORY)
Use:
- AlarmManager OR WorkManager (preferred: WorkManager with exact timing fallback)

### Behavior
- Schedule notification at task creation
- Trigger even if app is closed
- Persist after device reboot

### Notification Content
- Title: Task Title
- Body: "Reminder: It's time for your task"
- Action: Open app → Dashboard

### Additional Requirements
- Use Notification Channels (Android 8+)
- High priority notifications
- Support vibration & sound

---

## 📅 NEW FEATURE 2: CALENDAR FUNCTIONALITY

### Requirement
- User can view tasks in a calendar format

### Features

#### Calendar View
- Monthly view
- Highlight dates with tasks
- Click date → show tasks of that day

#### Task Integration
- Tasks mapped to dates
- Visual indicators (dots under dates)

#### Navigation
- Switch between:
  - List View (default)
  - Calendar View

---

## 🧩 UI Requirements (Calendar)

- Must match Figma (if provided)
- If not:
  - Clean minimal calendar
  - Highlight selected date
  - Use app color palette

---

## 🔄 Task + Notification Flow

1. User creates task
2. Task saved in DB
3. Notification scheduled
4. At time → notification fires
5. User taps → opens task

---

## 📂 Database Update

### Task Table (UPDATED)

| Field | Type |
|------|------|
| id | String |
| title | String |
| scheduledTime | Long |
| isComplete | Boolean |
| notificationScheduled | Boolean |

---

## ⚙️ Background Handling

- Reschedule notifications on:
  - App restart
  - Device reboot (BOOT_COMPLETED receiver)

---

## 🧠 AI Agent Instructions

- Use clean, modular code
- Separate notification logic into:
  - NotificationManagerHelper
  - Scheduler class
- Calendar must be reusable component
- Handle edge cases:
  - Past time task
  - Timezone issues

---

## ⚠️ Edge Cases

- Task time already passed → trigger instantly
- App killed → notification must still work
- Multiple tasks at same time → multiple notifications

---

## 🚀 Deliverables

- Full Android project
- Working notifications
- Functional calendar view
- Pixel-perfect UI

---

## ⚠️ FINAL RULE

Figma = source of truth  
No shortcuts allowed
