# MediCare – Smart Hospital Management System (Android)

A native Android hospital management application built in **Java & XML** (Material Design 3, MVVM architecture) for a B.Tech CSE Industrial Training project.

## Key Features

- **Role-Based Authentication:** Patient, Doctor, and Admin panels with automatic role routing, session persistence, email verification flow, forgot password, and salted SHA-256 hashing in offline demo mode (real Firebase Authentication when connected).
- **Patient Panel:** Personalized dashboard, upcoming appointment QR pass, search & filter doctors across 10 hospital departments, conflict-free slot booking, medical records (history, prescriptions, lab reports), billing with Cash & clearly labeled **Simulated Online Payment**, PDF invoice/prescription/lab report download, feedback, and Dark Mode.
- **Doctor Panel:** KPI dashboard + interactive weekly consultation bar chart, accept/reject/complete appointments, patient search & authorized history view, diagnosis & lab test recommendation notes, dynamic **Digital Prescription builder with PDF export**, and schedule/availability slot management.
- **Admin Panel:** 3×3 hospital KPI dashboard, **6 interactive Canvas charts** (revenue, registrations, appointments, departments, bed occupancy, medicine stock), and full CRUD management for Patients, Doctors, Staff, Departments (10 units), Beds & Wards (atomic allocate/discharge), Pharmacy (low-stock & expiry alerts), Laboratory, Billing & Revenue, Equipment Inventory, Ambulances, and immutable Security Audit Logs.
- **Innovative Features:** Pure-Java ISO/IEC 18004 **scannable QR appointment passes**, native `PdfDocument` export with `FileProvider` sharing, custom interactive Canvas charts (`HospitalChartView`), local notification channels + scheduled reminders, skeleton shimmer (`ShimmerLayout`), and full Light/Dark Mode.

## Technology Stack

- **Language & UI:** Java 17 + XML (strictly native Android — no Kotlin, no Compose, no WebView)
- **Design System:** Material Design 3 (`#2563EB` Medical Blue, `#14B8A6` Teal, `#F8FAFC` Off White, `#0F172A` Dark Navy, `#16A34A` Green, `#DC2626` Red)
- **Architecture:** MVVM (`ViewModel` + `LiveData` + unified `MediCareRepository`)
- **Backend Ready:** Firebase Auth, Cloud Firestore (20+ collections & transactions), Firebase Storage, FCM template (`firebase/FCM_SETUP.md`)
- **Libraries:** AndroidX AppCompat/ConstraintLayout/RecyclerView/CardView/ViewPager2, Lifecycle, Glide 4.16.0, Gson 2.10.1, CircleImageView

## Dual-Mode Execution (Live Firebase vs Offline Demo Sandbox)

| Mode | Trigger | Auth & Data |
|---|---|---|
| **Offline Demo Sandbox** (default APK) | No `app/google-services.json` | Persistent local Gson store (`SharedPreferences`) seeded with fictional hospital data mirroring all 20 Firestore collections. Banner clearly indicates Demo Mode. |
| **Live Firebase Mode** | Place your real `app/google-services.json` and rebuild | Real Firebase Authentication, Cloud Firestore sync/transactions, Firebase Storage PDF uploads, protected by `firebase/firestore.rules` & `firebase/storage.rules`. |

### Live vs Clearly Labeled Simulated Features

- **Fully Implemented & Persistent:** Navigation, role dashboards, CRUD across all modules, conflict-free appointment booking, atomic bed allocation/discharge, medicine stock adjustments & alerts, QR code generation, PDF Prescription/Invoice/Lab Report export, interactive charts, search/filtering, Dark Mode, audit logs.
- **Simulated (Academic Demo):** Online payment gateway (**Simulated Online Payment** — no real money charged), password reset/email verification messages in Demo Mode, remote FCM push delivery until `firebase-messaging` is uncommented and linked to your Firebase project.

## Demo Sandbox Access (No Hardcoded Passwords)

No passwords are hardcoded anywhere in the source code. On the Login screen, tap **Explore Demo Sandbox**:
- **Patient:** Aarav Verma (`PAT_1001`) — upcoming appointment, QR pass, prescription, lab reports, pending & paid invoices
- **Doctor:** Dr. Ananya Sharma (`DOC_01`, Cardiology) — today's schedule, appointment approvals, Rx writer
- **Admin:** Sanjay Deshmukh (`USR_ADM_01`) — full hospital command center & all 11 admin modules

Or register a brand-new Patient account using the **Create account** flow (salted SHA-256 hashed in Demo Mode, real Firebase Auth in Firebase Mode).

## Firebase Setup Instructions

1. Create a Firebase project at [https://console.firebase.google.com](https://console.firebase.google.com).
2. Add an Android app with package name **`com.medicare.hospital`**.
3. Download `google-services.json` and copy it to **`app/google-services.json`** (see `firebase/google-services.json.template` for structure).
4. Enable **Authentication → Email/Password**, **Cloud Firestore**, and **Firebase Storage**.
5. Deploy security rules & composite indexes:
   - `firebase/firestore.rules`
   - `firebase/storage.rules`
   - `firebase/firestore.indexes.json`
6. Create the first Admin account in Firebase Auth, then add `users/{uid}` with `role: "admin"`. Only authorized admins should create doctor accounts or assign admin roles.
7. Optionally enable remote push notifications by following `firebase/FCM_SETUP.md`.
8. Rebuild in Android Studio — `app/build.gradle` automatically activates the `com.google.gms.google-services` plugin when `app/google-services.json` exists.

## Build & Run

```powershell
# In Android Studio: Open project2 folder -> Sync Gradle -> Run on Emulator/Device (API 24+)

# Or from command line (with Android Studio JBR):
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
gradle assembleDebug --offline
```

Output Debug APK location:
`app/build/outputs/apk/debug/app-debug.apk`

## Documentation

- [System Architecture & Security](docs/SYSTEM_ARCHITECTURE.md)
- [Database Schema & ER Diagram](docs/DATABASE_SCHEMA.md)
- [Module Descriptions](docs/MODULE_DESCRIPTIONS.md)
- [Industrial Training Viva Q&A](docs/INDUSTRIAL_VIVA_QA.md)
