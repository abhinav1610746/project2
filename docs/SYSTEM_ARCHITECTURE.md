# MediCare – System Architecture

## High-Level Architecture (MVVM + Dual Backend)

```mermaid
flowchart TD
    subgraph UI["Presentation Layer (Java + XML, Material 3)"]
        A1["Patient Panel (5 Bottom Nav Tabs)"]
        A2["Doctor Panel (5 Bottom Nav Tabs)"]
        A3["Admin Panel (Dashboard, Manage, Analytics)"]
        A4["Auth & Onboarding (Splash, Login, Register)"]
    end

    subgraph VM["ViewModel Layer"]
        V1["AuthViewModel + LiveData"]
        V2["MediCareRepository LiveData Observer"]
    end

    subgraph REPO["Data / Repository Layer"]
        R1["MediCareRepository (Unified Facade)"]
        R2["LocalDemoStore (Persistent Gson JSON + Atomic Locks)"]
        R3["FirebaseRepository (Auth, Firestore Tx, Storage)"]
    end

    subgraph CLOUD["Firebase Cloud Backend (When google-services.json Present)"]
        F1["Firebase Authentication"]
        F2["Cloud Firestore (20+ Collections + RBAC Rules)"]
        F3["Firebase Storage (Private PDFs & Avatars)"]
        F4["FCM Push Service (Template)"]
    end

    subgraph UTIL["Native Device Services"]
        U1["PdfGenerator (Android PdfDocument + FileProvider)"]
        U2["QrCodeGenerator (Pure-Java ISO/IEC 18004)"]
        U3["HospitalChartView (Custom Canvas Charts)"]
        U4["NotificationHelper (Channels + AlarmManager)"]
    end

    UI --> VM
    VM --> R1
    R1 --> R2
    R1 --> R3
    R3 --> F1
    R3 --> F2
    R3 --> F3
    R3 --> F4
    UI --> UTIL
```

## Role-Based Security Model

1. **Authentication Guard:** `SessionManager` persists authenticated identity and role. `SplashActivity` routes immediately to `PatientMainActivity`, `DoctorMainActivity`, or `AdminMainActivity` based strictly on the verified role.
2. **Least Privilege Self-Signup:** Public registration creates only `patient` accounts. `firestore.rules` explicitly rejects any client attempt to self-assign `doctor` or `admin`.
3. **Immutable Audit Trail:** Sensitive operations (doctor creation, bed allocation, discharge, stock changes, appointment booking, bill payments) append immutable entries to `audit_logs`.
4. **Atomic Conflict Prevention:**
   - **Appointments:** Deterministic lock key `doctorId_date_timeSlot` checked inside a Firestore Transaction (and `synchronized` lock in `LocalDemoStore`).
   - **Bed Allocations:** Transactional check verifies `status == "available"` before setting `status = "occupied"` and inserting an `admissions` document.
   - **Medicine Stock:** Atomic check rejects negative inventory and emits automatic low-stock alert notifications.
