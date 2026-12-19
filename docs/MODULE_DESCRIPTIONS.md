# MediCare – Module Descriptions

1. **Splash, Onboarding & Auth (`activities`, `authentication`):** Animated splash logo, 3-slide ViewPager2 onboarding, role-based login, patient registration with dropdowns & validation, forgot password, email verification, persistent `SessionManager`, and automatic role routing.
2. **Patient Panel (`patient`):**
   - `PatientHomeFragment`: Greeting, avatar, emergency dialer (108), notifications, upcoming visit hero card with QR pass, quick shortcuts, 10-department horizontal carousel, health banner, and top doctors.
   - `DoctorListFragment`: Real-time search + filter chips (All, Available, Fee ≤ ₹800, every department).
   - `DoctorDetailActivity`: Complete profile, ratings, fee, room, hours, and available slots.
   - `BookAppointmentActivity`: Department/doctor dropdowns, `DatePickerDialog`, conflict-checked slot chips, reason validation, and confirmation dialog linking directly to QR pass.
   - `PatientAppointmentsFragment`: Upcoming/Completed/Cancelled/All filters, QR Pass viewer, cancel & rebook.
   - `PatientRecordsFragment`: Tabbed Prescriptions (PDF), Lab Reports (PDF), and Medical History.
   - `BillingActivity`: Itemized invoices, payment history, Cash & Simulated Online Payment, PDF invoice download.
   - `PatientProfileFragment` / `EditProfileActivity` / `SettingsActivity`: Profile editing, Dark Mode switch, verification status, logout.
3. **Doctor Panel (`doctor`):**
   - `DoctorDashboardFragment`: Assigned patients, today's visits, pending & completed KPIs, weekly bar chart, upcoming visits.
   - `DoctorAppointmentsFragment`: Pending/Confirmed/Completed filters with Accept, Reject, Write Rx, Mark Done actions.
   - `DoctorPatientsFragment` & `DoctorPatientDetailActivity`: Search patients, view allergies/history, add diagnosis & treatment notes, recommend lab tests.
   - `CreatePrescriptionActivity`: Dynamic multi-medicine prescription builder saving to both `prescriptions` & `medical_records` and exporting a formatted A4 PDF.
   - `DoctorScheduleFragment`: Toggle availability, edit working days/hours, add/remove time slots.
4. **Admin Panel (`admin`):**
   - `AdminDashboardFragment`: 9 live KPI stats, low-stock/expired pharmacy alert banner, Revenue line chart, Bed occupancy donut chart.
   - `AdminManageFragment`: Navigation hub for all 11 operational modules.
   - `AdminAnalyticsFragment`: 6 interactive Canvas charts across revenue, registrations, appointments, departments, beds, and pharmacy stock.
   - Dedicated CRUD Activities: `AdminUsersActivity` (Patients/Doctors/Staff), `AdminDepartmentsActivity`, `AdminBedsWardsActivity`, `AdminPharmacyActivity`, `AdminLabActivity`, `AdminBillingActivity`, `AdminInventoryActivity`, `AdminAmbulanceActivity`, `AdminAuditLogsActivity`.
5. **Core Utilities & Custom Views (`utils`, `services`):** `QrCodeGenerator`, `PdfGenerator`, `HospitalChartView`, `ShimmerLayout`, `NotificationHelper`, `SecurityUtils`, `AvatarHelper`, `ThemeManager`, `DateUtils`, `ValidationUtils`.
