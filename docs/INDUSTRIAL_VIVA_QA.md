# MediCare – B.Tech CSE Industrial Training Viva Q&A

**Q1. Why did you choose Java + XML over Kotlin + Jetpack Compose?**
Java and XML remain widely used in legacy enterprise Android healthcare apps, offer predictable tooling, clear separation between UI layout (`res/layout/*.xml`) and business logic (`*.java`), and strict adherence to project requirements.

**Q2. What architecture pattern does MediCare follow?**
MVVM (Model–View–ViewModel) with a unified Repository (`MediCareRepository`) exposing `LiveData<Integer>` change signals so UI screens update reactively whenever data changes.

**Q3. How do you prevent double-booking of the same doctor time slot?**
Using deterministic slot lock IDs (`doctorId_date_timeSlot`) inside a Cloud Firestore Transaction (when Firebase is connected) and a `synchronized` check in `LocalDemoStore` (when offline). The UI also disables already-booked slot chips.

**Q4. How do you prevent two patients from being allocated the same hospital bed?**
`allocateBedTransaction()` reads the bed's `status` atomically inside a Firestore transaction and throws an exception unless `status == "available"`. Both `beds` and `admissions` update together.

**Q5. How is Role-Based Access Control (RBAC) enforced securely?**
1. Self-registration only creates `role: "patient"`.
2. `firestore.rules` reads the caller's role from `/users/{uid}` and enforces per-collection read/write rules.
3. Sensitive collections like `prescriptions`, `medical_records`, `bills`, and `audit_logs` are never publicly readable.

**Q6. Why are there no hardcoded passwords in the source code?**
Hardcoding credentials is a critical security vulnerability (CWE-798) because APKs can be decompiled with `jadx`. MediCare uses Firebase Auth in production and salted SHA-256 hashing (`SecurityUtils`) with passwordless Demo Sandbox role buttons for offline previews.

**Q7. How does QR-based appointment identification work offline?**
`QrCodeGenerator.java` implements a pure-Java ISO/IEC 18004 QR Code encoder (Versions 1–4, Byte mode, Error Correction L, Reed-Solomon ECC over GF(256), BCH format info, and masking), encoding `MEDICARE|<APPT_ID>|<DATE>|<SLOT>` into a scannable bitmap with zero external libraries.

**Q8. How are PDF prescriptions, invoices, and lab reports generated?**
Using Android's native `android.graphics.pdf.PdfDocument` API drawing structured A4 vector layouts, saved securely inside `cacheDir/pdfs/` and shared via `FileProvider` with temporary URI read permissions.

**Q9. How does the app handle Light and Dark mode?**
Using `Theme.Material3.DayNight.NoActionBar` with parallel `values/colors.xml` and `values-night/colors.xml` palettes, persisted via `ThemeManager` and `AppCompatDelegate.setDefaultNightMode()`.

**Q10. What happens if `google-services.json` is not present?**
`app/build.gradle` conditionally applies the `google-services` plugin. At runtime, `MediCareApp.isFirebaseActive()` detects whether Firebase initialized and gracefully switches to `LocalDemoStore` with a visible Demo Mode banner.

**Q11. Why are composite indexes needed in Cloud Firestore?**
Queries combining equality filters and range/order clauses across different fields (such as `appointments` by `patientId` + `createdAt DESC`) require composite indexes defined in `firebase/firestore.indexes.json`.

**Q12. How are low-stock and expired medicines tracked?**
`Medicine.isLowStock()` compares `stockQuantity <= reorderLevel`, and `DateUtils.isExpired()` compares `expiryDate` against today's ISO date. Both trigger dashboard alert banners, red status pills, and admin notifications.

**Q13. Why is `audit_logs` immutable in `firestore.rules`?**
Setting `allow update, delete: if false;` guarantees non-repudiation and tamper-resistance for compliance and forensic auditing of sensitive hospital actions.

**Q14. How do custom charts work without third-party JitPack libraries?**
`HospitalChartView` extends `android.view.View`, computes proportional coordinates on `Canvas`, animates entrance with `ValueAnimator`, handles `MotionEvent.ACTION_DOWN` touch selection, and adapts colors automatically for dark mode.

**Q15. How is `FileProvider` safer than `file://` URIs?**
Since Android 7.0 (API 24), exposing `file://` URIs throws `FileUriExposedException`. `FileProvider` issues scoped `content://` URIs with `FLAG_GRANT_READ_URI_PERMISSION`, protecting private hospital files.
