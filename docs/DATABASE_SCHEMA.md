# MediCare – Cloud Firestore Database Schema

## Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o| PATIENTS : "uid"
    USERS ||--o| DOCTORS : "uid"
    DEPARTMENTS ||--o{ DOCTORS : "departmentId"
    DEPARTMENTS ||--o{ STAFF : "departmentName"
    PATIENTS ||--o{ APPOINTMENTS : "patientId"
    DOCTORS ||--o{ APPOINTMENTS : "doctorId"
    APPOINTMENTS ||--o| PRESCRIPTIONS : "appointmentId"
    PATIENTS ||--o{ MEDICAL_RECORDS : "patientId"
    PATIENTS ||--o{ LAB_REPORTS : "patientId"
    LAB_TESTS ||--o{ LAB_REPORTS : "testId"
    WARDS ||--o{ BEDS : "wardId"
    BEDS ||--o{ ADMISSIONS : "bedId"
    PATIENTS ||--o{ ADMISSIONS : "patientId"
    PATIENTS ||--o{ BILLS : "patientId"
    BILLS ||--o{ PAYMENTS : "billId"
    PATIENTS ||--o{ FEEDBACK : "patientId"
```

## All 20+ Firestore Collections

| Collection | Primary Key | Key Fields | Access Rule |
|---|---|---|---|
| `users` | `uid` | `email, fullName, role, phone, photoUrl, emailVerified, active` | Owner / Admin |
| `patients` | `patientId` | `uid, fullName, age, gender, bloodGroup, address, emergencyContact, allergies, admitted, currentBedId` | Owner / Doctor / Admin |
| `doctors` | `doctorId` | `uid, fullName, departmentId, specialization, qualification, experienceYears, consultationFee, availableSlots, available, active` | Signed-in read / Admin write |
| `departments` | `departmentId` | `name, description, headDoctor, colorHex, doctorCount, floor, active` | Signed-in read / Admin write |
| `staff` | `staffId` | `fullName, roleTitle, departmentName, phone, shiftSchedule, active` | Admin only |
| `appointments` | `appointmentId` | `patientId, doctorId, departmentId, date, timeSlot, reason, status, fee, qrPayload` | Patient (own) / Doctor (assigned) / Admin |
| `prescriptions` | `prescriptionId` | `appointmentId, patientId, doctorId, diagnosis, medicines[], instructions, followUpDate` | Patient (own) / Doctor (own) / Admin |
| `medical_records` | `recordId` | `patientId, doctorId, recordType, title, diagnosis, treatmentNotes, recommendedTests, date` | Patient (own) / Doctor / Admin |
| `wards` | `wardId` | `name, type, floor, totalBeds, dailyRate` | Signed-in read / Admin write |
| `beds` | `bedId` | `bedNumber, wardId, wardName, status, patientId, patientName, dailyRate` | Doctor / Admin read, Admin write |
| `admissions` | `admissionId` | `patientId, doctorId, bedId, bedNumber, wardName, reason, admittedDate, dischargedDate, status` | Patient (own) / Doctor / Admin |
| `medicines` | `medicineId` | `name, category, manufacturer, price, stockQuantity, reorderLevel, expiryDate, unit` | Doctor / Admin read, Admin write |
| `laboratory_tests` | `testId` | `name, category, price, normalRange, turnaroundTime, active` | Signed-in read / Admin write |
| `laboratory_reports` | `reportId` | `testId, testName, patientId, doctorId, resultSummary, referenceRange, status, reportUrl, charge` | Patient (own) / Doctor / Admin |
| `bills` | `billId` | `invoiceNumber, patientId, consultationCharges, medicineCharges, laboratoryCharges, roomCharges, treatmentCharges, totalAmount, paymentStatus` | Patient (own) / Admin |
| `payments` | `paymentId` | `billId, invoiceNumber, patientId, amount, method, status, transactionRef, paidDate` | Patient (own) / Admin |
| `inventory` | `itemId` | `name, category, quantity, condition, departmentName, lastMaintenanceDate, nextMaintenanceDate` | Admin only |
| `ambulances` | `ambulanceId` | `vehicleNumber, type, driverName, driverPhone, status, currentLocation` | Signed-in read / Admin write |
| `notifications` | `notificationId` | `targetUserId, title, message, type, read, createdAt` | Target user / role / Admin |
| `audit_logs` | `logId` | `actorUid, actorName, actorRole, action, targetEntity, details, timestamp` | Immutable append / Admin read |
| `feedback` | `feedbackId` | `patientId, doctorId, rating, comment, date` | Signed-in read / Patient create |
