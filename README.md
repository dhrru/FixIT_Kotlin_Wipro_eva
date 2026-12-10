## 🎓 Wipro Project Evaluation \& Guidance

## Project Evaluation: This complete Android application was developed for Wipro Project Evaluation.

## 

## Developed By:

## 

## Name: Aryan Kumar Singh , Dhruv Chandra

## College: C.V. Raman Global University

## Email: aryansingh02610@gmail.com, dhruvchan09@gmail.com

## Superset ID(Dhruv Chandra):  7981115
## Superset ID(Aryan Kumar Singh): 8005930

Guided By: Manas Ranjan Mishra Assistant Professor, Department of Computer Science \& Engineering C.V. Raman Global University, Bhubaneswar (Trained during Wipro)

FixIt – Apartment Maintenance \& Issue Management
---

Android app (Kotlin · Jetpack Compose · Room · MVVM).

FixIt is an Android app for large apartment complexes that brings every maintenance complaint into one centralized platform. Residents report problems, the right department picks them up, and administrators monitor everything from a single dashboard.

Goal: make apartment maintenance easier, faster and more organized by connecting residents, maintenance departments and apartment management in one app.

Features
Role-based dashboards – separate experiences for Residents, Department Staff and Admin.
Report an issue – title, category, tower / flat number, description and priority (Low / Medium / High).
Automatic department categorization – leave the category on Auto-detect and a keyword classifier routes the complaint (e.g. "water leakage in bathroom" → Water & Plumbing). Residents can also pick a department manually.
Complaint tracking – every complaint moves through Pending → Accepted → In Progress → Resolved.
Unique complaint IDs – e.g. FIX-0001.
Progress timeline – each status change is logged with a timestamp and optional staff note.
Staff workflow – staff see only their department's complaints (high priority first) and advance them step by step.
Admin monitoring – totals, pending / in-progress / resolved counts, resolution rate, department-wise statistics, plus search and filters across all complaints.
Complaint history – residents and admins can review previous complaints and how they progressed.
Offline-first – all data is stored locally with Room; no backend required.
Light & dark theme – follows the system setting.


Departments
	Department
💧	Water & Plumbing
⚡	Electrical
🛗	Lift Maintenance
🧹	Housekeeping
🛡️	Security
🔧	General Maintenance

ScreenShot
<img width="352" height="756" alt="image" src="https://github.com/user-attachments/assets/f2cef1e5-c8ff-4b24-8e2d-68efbf6247b9" />


🧱 Tech Stack
Layer	Technology
Language	Kotlin
UI	Jetpack Compose + Material 3
Navigation	Navigation Compose
Database	Room (with KSP)
Architecture	MVVM (ViewModel + Repository + Kotlin Flow / StateFlow)
Build	Gradle (Kotlin DSL), Android Gradle Plugin 8.5
IDE	Android Studio

🏗️ Architecture

┌────────────────────┐     observes      ┌──────────────────┐
│  Compose Screens   │ ────────────────▶ │  FixItViewModel  │
│  (ui/screens/*)    │ ◀──── state ───── │  session + flows │
└────────────────────┘                   └────────┬─────────┘
                                                  │
                                         ┌────────▼─────────┐
                                         │ ComplaintRepository │
                                         └────────┬─────────┘
                                                  │
                                         ┌────────▼─────────┐
                                         │ Room: ComplaintDao │
                                         │ complaints · status_logs │
                                         └──────────────────┘




Project Structure 

app/src/main/java/com/fixit/app/
├── MainActivity.kt              # Navigation graph
├── data/
│   ├── Models.kt                # Enums (Role, Status, Priority, Department) + entities
│   ├── ComplaintDao.kt
│   ├── AppDatabase.kt
│   └── ComplaintRepository.kt
├── viewmodel/
│   └── FixItViewModel.kt        # Session, complaint streams, submit / advance status
└── ui/
    ├── Common.kt                # Shared components (cards, chips, top bar)
    ├── theme/Theme.kt
    └── screens/
        ├── WelcomeScreen.kt
        ├── ResidentScreens.kt   # Dashboard, Report an Issue, My Complaints
        ├── StaffScreens.kt      # Staff Dashboard, Complaint Details
        └── AdminScreens.kt      # Admin Dashboard, All Complaints, Department Overview



Prerequisites
Android Studio Koala (2024.1) or newer
JDK 17 (bundled with Android Studio)
Android device or emulator running API 24+
