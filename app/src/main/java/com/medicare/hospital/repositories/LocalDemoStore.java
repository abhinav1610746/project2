package com.medicare.hospital.repositories;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.medicare.hospital.models.*;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.SecurityUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Persistent local JSON store mirroring all 20 Cloud Firestore collections for offline Demo Mode.
 * Enforces conflict-free appointment booking, atomic bed allocation, and safe stock updates.
 */
public class LocalDemoStore {
    private static final String KEY_DB = "db_snapshot_v1";
    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private Database db;

    public static class AuthCredential {
        public String email;
        public String uid;
        public String salt;
        public String passwordHash;

        public AuthCredential() {}
        public AuthCredential(String email, String uid, String salt, String passwordHash) {
            this.email = email;
            this.uid = uid;
            this.salt = salt;
            this.passwordHash = passwordHash;
        }
    }

    public static class Database {
        public Map<String, AuthCredential> credentials = new HashMap<>();
        public List<User> users = new ArrayList<>();
        public List<Patient> patients = new ArrayList<>();
        public List<Doctor> doctors = new ArrayList<>();
        public List<Department> departments = new ArrayList<>();
        public List<Staff> staff = new ArrayList<>();
        public List<Appointment> appointments = new ArrayList<>();
        public List<Prescription> prescriptions = new ArrayList<>();
        public List<MedicalRecord> medicalRecords = new ArrayList<>();
        public List<Ward> wards = new ArrayList<>();
        public List<Bed> beds = new ArrayList<>();
        public List<Admission> admissions = new ArrayList<>();
        public List<Medicine> medicines = new ArrayList<>();
        public List<LabTest> labTests = new ArrayList<>();
        public List<LabReport> labReports = new ArrayList<>();
        public List<Bill> bills = new ArrayList<>();
        public List<Payment> payments = new ArrayList<>();
        public List<InventoryItem> inventory = new ArrayList<>();
        public List<Ambulance> ambulances = new ArrayList<>();
        public List<AppNotification> notifications = new ArrayList<>();
        public List<AuditLog> auditLogs = new ArrayList<>();
        public List<Feedback> feedbacks = new ArrayList<>();
    }

    public LocalDemoStore(Context context) {
        this.prefs = context.getSharedPreferences(Constants.PREFS_DEMO_DB, Context.MODE_PRIVATE);
        load();
    }

    private synchronized void load() {
        String json = prefs.getString(KEY_DB, null);
        if (json != null && !json.isEmpty()) {
            try {
                db = gson.fromJson(json, Database.class);
            } catch (Exception ignored) {
                db = null;
            }
        }
        if (db == null || db.departments == null || db.departments.isEmpty()) {
            db = new Database();
            seedSampleData();
            save();
        }
    }

    public synchronized void save() {
        prefs.edit().putString(KEY_DB, gson.toJson(db)).apply();
    }

    public synchronized void resetDemoData() {
        db = new Database();
        seedSampleData();
        save();
    }

    public synchronized Database getDb() {
        return db;
    }

    // ---- Auth helpers (salted SHA-256, never plaintext passwords) ----
    public synchronized User registerPatient(String fullName, String email, String phone, String password,
                                             int age, String gender, String bloodGroup) {
        String cleanEmail = email.trim().toLowerCase();
        if (db.credentials.containsKey(cleanEmail)) return null;

        String uid = SecurityUtils.generateId("USR");
        String patId = SecurityUtils.generateId("PAT");
        String salt = SecurityUtils.generateSalt();
        String hash = SecurityUtils.hashPassword(password, salt);

        db.credentials.put(cleanEmail, new AuthCredential(cleanEmail, uid, salt, hash));
        User user = new User(uid, cleanEmail, fullName, Constants.ROLE_PATIENT, phone);
        user.setEmailVerified(true); // Demo mode auto-verified with note on verification screen
        db.users.add(user);

        Patient p = new Patient();
        p.setPatientId(patId);
        p.setUid(uid);
        p.setFullName(fullName);
        p.setEmail(cleanEmail);
        p.setPhone(phone);
        p.setAge(age);
        p.setGender(gender);
        p.setBloodGroup(bloodGroup);
        p.setAddress("New Delhi, India");
        p.setEmergencyContact("+91-98000-00000");
        p.setAllergies("None reported");
        p.setChronicConditions("None");
        p.setRegisteredAt(System.currentTimeMillis());
        p.setUpdatedAt(System.currentTimeMillis());
        db.patients.add(p);

        addAuditInternal(uid, fullName, Constants.ROLE_PATIENT, "PATIENT_REGISTERED", patId, "New patient account created");
        save();
        return user;
    }

    public synchronized User login(String email, String password) {
        String cleanEmail = email.trim().toLowerCase();
        AuthCredential cred = db.credentials.get(cleanEmail);
        if (cred == null) return null;
        if (!SecurityUtils.verifyPassword(password, cred.salt, cred.passwordHash)) return null;
        for (User u : db.users) {
            if (u.getUid().equals(cred.uid) && u.isActive()) return u;
        }
        return null;
    }

    public synchronized User getDemoRoleUser(String role) {
        for (User u : db.users) {
            if (role.equalsIgnoreCase(u.getRole()) && u.isActive()) return u;
        }
        return null;
    }

    public synchronized String findLinkedEntityId(User user) {
        if (user == null) return "";
        if (Constants.ROLE_PATIENT.equals(user.getRole())) {
            for (Patient p : db.patients) {
                if (user.getUid().equals(p.getUid()) || user.getEmail().equalsIgnoreCase(p.getEmail())) {
                    return p.getPatientId();
                }
            }
        } else if (Constants.ROLE_DOCTOR.equals(user.getRole())) {
            for (Doctor d : db.doctors) {
                if (user.getUid().equals(d.getUid()) || user.getEmail().equalsIgnoreCase(d.getEmail())) {
                    return d.getDoctorId();
                }
            }
        }
        return user.getUid();
    }

    // ---- Atomic Conflict-Checked Operations ----
    public synchronized boolean isSlotBooked(String doctorId, String date, String timeSlot, String ignoreAppointmentId) {
        for (Appointment a : db.appointments) {
            if (a.getAppointmentId().equals(ignoreAppointmentId)) continue;
            if (doctorId.equals(a.getDoctorId()) && date.equals(a.getDate()) && timeSlot.equals(a.getTimeSlot())) {
                if (!Constants.APPT_CANCELLED.equals(a.getStatus()) && !Constants.APPT_REJECTED.equals(a.getStatus())) {
                    return true;
                }
            }
        }
        return false;
    }

    public synchronized String bookAppointmentAtomic(Appointment appt, User actor) {
        if (isSlotBooked(appt.getDoctorId(), appt.getDate(), appt.getTimeSlot(), null)) {
            return "CONFLICT";
        }
        String id = SecurityUtils.generateId("APT");
        appt.setAppointmentId(id);
        appt.setStatus(Constants.APPT_PENDING);
        appt.setCreatedAt(System.currentTimeMillis());
        appt.setUpdatedAt(System.currentTimeMillis());
        appt.setQrPayload("MEDICARE|" + id + "|" + appt.getDate() + "|" + appt.getTimeSlot());
        db.appointments.add(0, appt);

        // Notify patient & doctor
        db.notifications.add(0, new AppNotification(
                SecurityUtils.generateId("NTF"), appt.getPatientId(),
                "Appointment Requested",
                "Booked with " + appt.getDoctorName() + " on " + appt.getDate() + " at " + appt.getTimeSlot(),
                "appointment"));
        db.notifications.add(0, new AppNotification(
                SecurityUtils.generateId("NTF"), appt.getDoctorId(),
                "New Appointment Request",
                appt.getPatientName() + " requested " + appt.getDate() + " • " + appt.getTimeSlot(),
                "appointment"));

        addAuditInternal(actor.getUid(), actor.getFullName(), actor.getRole(),
                "APPOINTMENT_BOOKED", id, appt.getDoctorName() + " on " + appt.getDate() + " " + appt.getTimeSlot());
        save();
        return id;
    }

    public synchronized boolean allocateBedAtomic(String bedId, String patientId, String doctorId, String reason, User actor) {
        Bed target = null;
        for (Bed b : db.beds) {
            if (b.getBedId().equals(bedId)) { target = b; break; }
        }
        Patient patient = null;
        for (Patient p : db.patients) {
            if (p.getPatientId().equals(patientId)) { patient = p; break; }
        }
        if (target == null || patient == null) return false;
        if (!Constants.BED_AVAILABLE.equals(target.getStatus())) return false; // Prevent double allocation

        Doctor doctor = null;
        for (Doctor d : db.doctors) {
            if (d.getDoctorId().equals(doctorId)) { doctor = d; break; }
        }

        target.setStatus(Constants.BED_OCCUPIED);
        target.setPatientId(patient.getPatientId());
        target.setPatientName(patient.getFullName());
        target.setUpdatedAt(System.currentTimeMillis());

        patient.setAdmitted(true);
        patient.setCurrentBedId(target.getBedId());
        patient.setCurrentWardName(target.getWardName());
        patient.setUpdatedAt(System.currentTimeMillis());

        Admission adm = new Admission();
        adm.setAdmissionId(SecurityUtils.generateId("ADM"));
        adm.setPatientId(patient.getPatientId());
        adm.setPatientName(patient.getFullName());
        adm.setDoctorId(doctor != null ? doctor.getDoctorId() : "");
        adm.setDoctorName(doctor != null ? doctor.getFullName() : "Duty Doctor");
        adm.setBedId(target.getBedId());
        adm.setBedNumber(target.getBedNumber());
        adm.setWardName(target.getWardName());
        adm.setReason(reason);
        adm.setAdmittedDate(DateUtils.todayIso());
        adm.setStatus("active");
        adm.setAdmittedAt(System.currentTimeMillis());
        db.admissions.add(0, adm);

        addAuditInternal(actor.getUid(), actor.getFullName(), actor.getRole(),
                "BED_ALLOCATED", target.getBedNumber(),
                patient.getFullName() + " admitted to " + target.getWardName());
        save();
        return true;
    }

    public synchronized boolean dischargeBedAtomic(String bedId, User actor) {
        Bed target = null;
        for (Bed b : db.beds) {
            if (b.getBedId().equals(bedId)) { target = b; break; }
        }
        if (target == null || !Constants.BED_OCCUPIED.equals(target.getStatus())) return false;

        String patId = target.getPatientId();
        String patName = target.getPatientName();

        for (Patient p : db.patients) {
            if (p.getPatientId().equals(patId)) {
                p.setAdmitted(false);
                p.setCurrentBedId("");
                p.setCurrentWardName("");
                p.setUpdatedAt(System.currentTimeMillis());
                break;
            }
        }
        for (Admission adm : db.admissions) {
            if (target.getBedId().equals(adm.getBedId()) && "active".equals(adm.getStatus())) {
                adm.setStatus("discharged");
                adm.setDischargedDate(DateUtils.todayIso());
                adm.setDischargedAt(System.currentTimeMillis());
            }
        }

        target.setStatus(Constants.BED_AVAILABLE);
        target.setPatientId("");
        target.setPatientName("");
        target.setUpdatedAt(System.currentTimeMillis());

        addAuditInternal(actor.getUid(), actor.getFullName(), actor.getRole(),
                "PATIENT_DISCHARGED", target.getBedNumber(), "Discharged " + patName);
        save();
        return true;
    }

    public synchronized boolean adjustMedicineStockAtomic(String medicineId, int delta, User actor) {
        for (Medicine m : db.medicines) {
            if (m.getMedicineId().equals(medicineId)) {
                int next = m.getStockQuantity() + delta;
                if (next < 0) return false;
                m.setStockQuantity(next);
                m.setUpdatedAt(System.currentTimeMillis());
                if (m.isLowStock()) {
                    db.notifications.add(0, new AppNotification(
                            SecurityUtils.generateId("NTF"), "admin",
                            "Low Stock Alert: " + m.getName(),
                            "Only " + next + " " + m.getUnit() + " remaining (reorder at " + m.getReorderLevel() + ")",
                            "stock"));
                }
                addAuditInternal(actor.getUid(), actor.getFullName(), actor.getRole(),
                        "STOCK_UPDATED", m.getName(), "Delta " + delta + " → Qty " + next);
                save();
                return true;
            }
        }
        return false;
    }

    public synchronized void addAuditInternal(String uid, String name, String role,
                                              String action, String target, String details) {
        db.auditLogs.add(0, new AuditLog(
                SecurityUtils.generateId("LOG"), uid, name, role, action, target, details));
        if (db.auditLogs.size() > 120) {
            db.auditLogs.remove(db.auditLogs.size() - 1);
        }
    }

    // ---- Seed Realistic Fictional Hospital Data ----
    private void seedSampleData() {
        // 10 Required Departments
        db.departments.addAll(Arrays.asList(
                new Department("DEPT_GEN", "General Medicine", "Comprehensive primary & internal adult healthcare.", "Dr. Rajesh Mehta", "#2563EB", 4, 1),
                new Department("DEPT_CAR", "Cardiology", "Heart care, ECG, echocardiography & interventional cardiology.", "Dr. Ananya Sharma", "#E11D48", 3, 2),
                new Department("DEPT_NEU", "Neurology", "Brain, spine, stroke & nervous system specialists.", "Dr. Vikram Rao", "#7C3AED", 2, 3),
                new Department("DEPT_ORT", "Orthopedics", "Bone, joint replacement, fracture & sports medicine.", "Dr. Kabir Malhotra", "#0284C7", 3, 2),
                new Department("DEPT_PED", "Pediatrics", "Infant, child & adolescent preventive and acute care.", "Dr. Priya Nair", "#14B8A6", 3, 1),
                new Department("DEPT_DER", "Dermatology", "Skin, hair, allergy & clinical cosmetic dermatology.", "Dr. Meera Joshi", "#D97706", 2, 4),
                new Department("DEPT_OPH", "Ophthalmology", "Eye exams, cataract, retina & vision correction.", "Dr. Arjun Sethi", "#4F46E5", 2, 4),
                new Department("DEPT_EMG", "Emergency", "24x7 trauma care, resuscitation & emergency response.", "Dr. Suresh Iyer", "#DC2626", 4, 0),
                new Department("DEPT_PAT", "Pathology", "Blood tests, biopsies, histopathology & lab diagnostics.", "Dr. Kavita Menon", "#059669", 2, 1),
                new Department("DEPT_RAD", "Radiology", "X-Ray, MRI, CT Scan & ultrasound imaging center.", "Dr. Rohan Kapoor", "#0891B2", 2, 0)
        ));

        // Demo Users (Note: No hardcoded plaintext passwords; quick demo-role selection uses User objects directly)
        User patUser = new User("USR_PAT_01", "aarav.verma@demo.medicare", "Aarav Verma", Constants.ROLE_PATIENT, "+91-98765-43210");
        patUser.setEmailVerified(true);
        User docUser = new User("USR_DOC_01", "ananya.sharma@demo.medicare", "Dr. Ananya Sharma", Constants.ROLE_DOCTOR, "+91-98111-22334");
        docUser.setEmailVerified(true);
        User admUser = new User("USR_ADM_01", "admin@demo.medicare", "Sanjay Deshmukh", Constants.ROLE_ADMIN, "+91-98100-00108");
        admUser.setEmailVerified(true);
        db.users.addAll(Arrays.asList(patUser, docUser, admUser));

        // Patients
        Patient p1 = makePatient("PAT_1001", "USR_PAT_01", "Aarav Verma", "aarav.verma@demo.medicare", "+91-98765-43210", 29, "Male", "O+", "B-24 Green Park, New Delhi", "+91-98765-11111", "Penicillin", "Mild Asthma", false, "", "");
        Patient p2 = makePatient("PAT_1002", "USR_PAT_02", "Sneha Kulkarni", "sneha.k@demo.medicare", "+91-98222-33445", 36, "Female", "A+", "14 Vasant Kunj, New Delhi", "+91-98222-00001", "None", "Hypertension", true, "BED_ICU_01", "ICU");
        Patient p3 = makePatient("PAT_1003", "USR_PAT_03", "Rohan Gupta", "rohan.g@demo.medicare", "+91-98333-44556", 45, "Male", "B+", "88 Indirapuram, Ghaziabad", "+91-98333-00002", "Sulfa drugs", "Type 2 Diabetes", true, "BED_PRV_01", "Private Ward");
        Patient p4 = makePatient("PAT_1004", "USR_PAT_04", "Nisha Patel", "nisha.p@demo.medicare", "+91-98444-55667", 24, "Female", "AB+", "21 Saket, New Delhi", "+91-98444-00003", "None", "None", false, "", "");
        Patient p5 = makePatient("PAT_1005", "USR_PAT_05", "Harsh Vardhan", "harsh.v@demo.medicare", "+91-98555-66778", 61, "Male", "O-", "77 Dwarka Sector 12", "+91-98555-00004", "Aspirin", "CAD (Post-Stent)", true, "BED_GEN_02", "General Ward");
        db.patients.addAll(Arrays.asList(p1, p2, p3, p4, p5));

        // Doctors
        List<String> morningEveningSlots = Arrays.asList("09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "02:00 PM", "03:00 PM", "04:00 PM", "05:00 PM");
        Doctor d1 = makeDoctor("DOC_01", "USR_DOC_01", "Dr. Ananya Sharma", "ananya.sharma@demo.medicare", "DEPT_CAR", "Cardiology", "Interventional Cardiologist", "MD, DM (Cardiology)", 12, 1200, 4.9, 184, "Mon - Sat", "09:00 AM - 05:00 PM", "Room 204", true, "Senior cardiologist specializing in preventive cardiology, heart failure, and echocardiography.", morningEveningSlots);
        Doctor d2 = makeDoctor("DOC_02", "USR_DOC_02", "Dr. Rajesh Mehta", "rajesh.mehta@demo.medicare", "DEPT_GEN", "General Medicine", "Internal Medicine Physician", "MBBS, MD (Medicine)", 16, 700, 4.8, 240, "Mon - Sat", "08:30 AM - 04:00 PM", "Room 102", true, "Experienced physician focused on lifestyle disorders, fever diagnostics, and adult preventive care.", morningEveningSlots);
        Doctor d3 = makeDoctor("DOC_03", "USR_DOC_03", "Dr. Vikram Rao", "vikram.rao@demo.medicare", "DEPT_NEU", "Neurology", "Consultant Neurologist", "MD, DM (Neurology)", 14, 1500, 4.9, 132, "Tue - Sat", "10:00 AM - 05:30 PM", "Room 308", true, "Expert in migraine management, stroke rehabilitation, epilepsy, and movement disorders.", Arrays.asList("10:00 AM", "10:30 AM", "11:30 AM", "02:00 PM", "03:30 PM", "04:30 PM"));
        Doctor d4 = makeDoctor("DOC_04", "USR_DOC_04", "Dr. Priya Nair", "priya.nair@demo.medicare", "DEPT_PED", "Pediatrics", "Pediatric Specialist", "MBBS, MD (Pediatrics)", 9, 650, 4.8, 165, "Mon - Fri", "09:00 AM - 04:00 PM", "Room 114", true, "Compassionate child specialist handling immunizations, growth tracking, and pediatric infections.", Arrays.asList("09:00 AM", "10:00 AM", "11:00 AM", "01:30 PM", "02:30 PM", "03:30 PM"));
        Doctor d5 = makeDoctor("DOC_05", "USR_DOC_05", "Dr. Kabir Malhotra", "kabir.m@demo.medicare", "DEPT_ORT", "Orthopedics", "Orthopedic Surgeon", "MS (Ortho), Fellowship Arthroscopy", 11, 1000, 4.7, 98, "Mon - Sat", "09:30 AM - 05:00 PM", "Room 218", false, "Specialist in joint replacement, ligament injuries, spine care, and sports rehabilitation.", morningEveningSlots);
        Doctor d6 = makeDoctor("DOC_06", "USR_DOC_06", "Dr. Meera Joshi", "meera.j@demo.medicare", "DEPT_DER", "Dermatology", "Clinical Dermatologist", "MBBS, MD (Dermatology)", 8, 800, 4.8, 114, "Mon - Sat", "10:30 AM - 06:00 PM", "Room 405", true, "Evidence-based care for eczema, acne, psoriasis, hair loss, and skin allergy testing.", Arrays.asList("10:30 AM", "11:30 AM", "02:30 PM", "03:30 PM", "05:00 PM"));
        Doctor d7 = makeDoctor("DOC_07", "USR_DOC_07", "Dr. Arjun Sethi", "arjun.s@demo.medicare", "DEPT_OPH", "Ophthalmology", "Eye Surgeon", "MBBS, MS (Ophthalmology)", 10, 850, 4.7, 89, "Mon - Fri", "09:30 AM - 03:30 PM", "Room 412", true, "Advanced cataract surgery, diabetic retinopathy screening, and pediatric vision care.", Arrays.asList("09:30 AM", "10:30 AM", "11:30 AM", "01:30 PM", "02:30 PM"));
        db.doctors.addAll(Arrays.asList(d1, d2, d3, d4, d5, d6, d7));

        // Staff
        db.staff.addAll(Arrays.asList(
                makeStaff("STF_01", "Nurse Ritu Sharma", "Head Nurse", "ICU", "+91-98110-10001", "ritu@demo.medicare", "Morning 07:00 - 15:00"),
                makeStaff("STF_02", "Nurse Deepika Roy", "Staff Nurse", "General Medicine", "+91-98110-10002", "deepika@demo.medicare", "Evening 15:00 - 23:00"),
                makeStaff("STF_03", "Aman Tiwari", "Receptionist", "Emergency", "+91-98110-10003", "aman@demo.medicare", "Morning 08:00 - 16:00"),
                makeStaff("STF_04", "Pooja Verma", "Lab Technician", "Pathology", "+91-98110-10004", "pooja@demo.medicare", "Morning 08:00 - 16:00"),
                makeStaff("STF_05", "Nitin Chauhan", "Pharmacist", "General Medicine", "+91-98110-10005", "nitin@demo.medicare", "Full Day 09:00 - 18:00")
        ));

        // Wards & Beds
        db.wards.addAll(Arrays.asList(
                new Ward("WARD_GEN", "General Ward", "General", 1, 6, 1500),
                new Ward("WARD_PRV", "Private Ward", "Private", 3, 4, 4500),
                new Ward("WARD_ICU", "ICU", "Critical Care", 2, 4, 12000),
                new Ward("WARD_EMG", "Emergency Ward", "Emergency", 0, 4, 3000)
        ));
        db.beds.addAll(Arrays.asList(
                makeBed("BED_GEN_01", "G-101", "WARD_GEN", "General Ward", Constants.BED_AVAILABLE, "", "", 1500),
                makeBed("BED_GEN_02", "G-102", "WARD_GEN", "General Ward", Constants.BED_OCCUPIED, "PAT_1005", "Harsh Vardhan", 1500),
                makeBed("BED_GEN_03", "G-103", "WARD_GEN", "General Ward", Constants.BED_AVAILABLE, "", "", 1500),
                makeBed("BED_GEN_04", "G-104", "WARD_GEN", "General Ward", Constants.BED_MAINTENANCE, "", "", 1500),
                makeBed("BED_PRV_01", "P-301", "WARD_PRV", "Private Ward", Constants.BED_OCCUPIED, "PAT_1003", "Rohan Gupta", 4500),
                makeBed("BED_PRV_02", "P-302", "WARD_PRV", "Private Ward", Constants.BED_AVAILABLE, "", "", 4500),
                makeBed("BED_PRV_03", "P-303", "WARD_PRV", "Private Ward", Constants.BED_AVAILABLE, "", "", 4500),
                makeBed("BED_ICU_01", "ICU-01", "WARD_ICU", "ICU", Constants.BED_OCCUPIED, "PAT_1002", "Sneha Kulkarni", 12000),
                makeBed("BED_ICU_02", "ICU-02", "WARD_ICU", "ICU", Constants.BED_AVAILABLE, "", "", 12000),
                makeBed("BED_ICU_03", "ICU-03", "WARD_ICU", "ICU", Constants.BED_AVAILABLE, "", "", 12000),
                makeBed("BED_EMG_01", "ER-01", "WARD_EMG", "Emergency Ward", Constants.BED_AVAILABLE, "", "", 3000),
                makeBed("BED_EMG_02", "ER-02", "WARD_EMG", "Emergency Ward", Constants.BED_AVAILABLE, "", "", 3000)
        ));

        // Appointments
        Appointment a1 = makeAppt("APT_9001", "PAT_1001", "Aarav Verma", "DOC_01", "Dr. Ananya Sharma", "DEPT_CAR", "Cardiology", DateUtils.todayIso(), "10:30 AM", "Annual cardiac checkup & mild palpitations", Constants.APPT_CONFIRMED, 1200);
        Appointment a2 = makeAppt("APT_9002", "PAT_1001", "Aarav Verma", "DOC_02", "Dr. Rajesh Mehta", "DEPT_GEN", "General Medicine", DateUtils.daysFromNowIso(-6), "09:30 AM", "Seasonal fever and cough", Constants.APPT_COMPLETED, 700);
        Appointment a3 = makeAppt("APT_9003", "PAT_1004", "Nisha Patel", "DOC_01", "Dr. Ananya Sharma", "DEPT_CAR", "Cardiology", DateUtils.todayIso(), "11:00 AM", "Blood pressure evaluation", Constants.APPT_PENDING, 1200);
        Appointment a4 = makeAppt("APT_9004", "PAT_1002", "Sneha Kulkarni", "DOC_01", "Dr. Ananya Sharma", "DEPT_CAR", "Cardiology", DateUtils.todayIso(), "02:00 PM", "In-patient ECG follow-up", Constants.APPT_CONFIRMED, 1200);
        Appointment a5 = makeAppt("APT_9005", "PAT_1003", "Rohan Gupta", "DOC_02", "Dr. Rajesh Mehta", "DEPT_GEN", "General Medicine", DateUtils.daysFromNowIso(2), "03:00 PM", "Diabetes medication review", Constants.APPT_PENDING, 700);
        db.appointments.addAll(Arrays.asList(a1, a3, a4, a5, a2));

        // Prescriptions
        Prescription rx1 = new Prescription();
        rx1.setPrescriptionId("RX_5001");
        rx1.setAppointmentId("APT_9002");
        rx1.setPatientId("PAT_1001");
        rx1.setPatientName("Aarav Verma");
        rx1.setPatientAgeGender("29 yrs • Male");
        rx1.setDoctorId("DOC_02");
        rx1.setDoctorName("Dr. Rajesh Mehta");
        rx1.setDoctorSpecialization("Internal Medicine Physician");
        rx1.setDiagnosis("Acute Viral Upper Respiratory Infection");
        rx1.setMedicines(Arrays.asList(
                new PrescriptionItem("Paracetamol 500mg", "1 Tablet", "TDS (3x daily)", "5 Days"),
                new PrescriptionItem("Cetirizine 10mg", "1 Tablet", "OD (Night)", "5 Days"),
                new PrescriptionItem("Vitamin C 500mg", "1 Chewable", "OD (Morning)", "10 Days")
        ));
        rx1.setInstructions("Drink warm fluids, take adequate rest, avoid cold beverages. Return if fever persists beyond 3 days.");
        rx1.setFollowUpDate(DateUtils.daysFromNowIso(7));
        rx1.setCreatedDate(DateUtils.daysFromNowIso(-6));
        rx1.setCreatedAt(System.currentTimeMillis() - 6L * 86400000L);
        db.prescriptions.add(rx1);

        // Medical Records
        MedicalRecord mr1 = new MedicalRecord();
        mr1.setRecordId("REC_3001");
        mr1.setPatientId("PAT_1001");
        mr1.setPatientName("Aarav Verma");
        mr1.setDoctorId("DOC_02");
        mr1.setDoctorName("Dr. Rajesh Mehta");
        mr1.setRecordType("Diagnosis");
        mr1.setTitle("Annual Health Screening");
        mr1.setDiagnosis("Healthy baseline vitals; mild seasonal allergy");
        mr1.setTreatmentNotes("BP 118/76 mmHg, SpO2 99%, Pulse 72 bpm. Advised regular aerobic exercise and hydration.");
        mr1.setRecommendedTests("Complete Blood Count (CBC), Lipid Profile");
        mr1.setDate(DateUtils.daysFromNowIso(-6));
        mr1.setCreatedAt(System.currentTimeMillis() - 6L * 86400000L);
        db.medicalRecords.add(mr1);

        // Medicines (includes low-stock and expired items for alerts!)
        db.medicines.addAll(Arrays.asList(
                makeMed("MED_01", "Paracetamol 500mg", "Analgesic", "Cipla", 25, 420, 100, DateUtils.daysFromNowIso(240), "Strips"),
                makeMed("MED_02", "Amoxicillin 500mg", "Antibiotic", "Sun Pharma", 95, 18, 50, DateUtils.daysFromNowIso(180), "Strips"),
                makeMed("MED_03", "Atorvastatin 10mg", "Cardiac", "Dr. Reddy's", 140, 140, 40, DateUtils.daysFromNowIso(300), "Strips"),
                makeMed("MED_04", "Metformin 500mg", "Diabetes", "Lupin", 60, 12, 60, DateUtils.daysFromNowIso(190), "Strips"),
                makeMed("MED_05", "Cetirizine 10mg", "Allergy", "GSK", 35, 210, 50, DateUtils.daysFromNowIso(-12), "Strips"),
                makeMed("MED_06", "Epinephrine Injection", "Emergency", "Abbott", 180, 9, 20, DateUtils.daysFromNowIso(120), "Vials"),
                makeMed("MED_07", "Azithromycin 250mg", "Antibiotic", "Alkem", 115, 95, 30, DateUtils.daysFromNowIso(270), "Strips")
        ));

        // Lab Tests & Reports
        db.labTests.addAll(Arrays.asList(
                makeLabTest("TST_01", "Complete Blood Count (CBC)", "Pathology", 450, "WBC 4.5-11.0, Hb 13-17 g/dL", "6 hours"),
                makeLabTest("TST_02", "Lipid Profile", "Biochemistry", 850, "Total Chol < 200 mg/dL", "12 hours"),
                makeLabTest("TST_03", "HbA1c (Diabetes Panel)", "Biochemistry", 650, "4.0% - 5.6%", "8 hours"),
                makeLabTest("TST_04", "Chest X-Ray (PA View)", "Radiology", 600, "Clear lung fields", "2 hours"),
                makeLabTest("TST_05", "12-Lead ECG", "Cardiology", 400, "Normal sinus rhythm", "1 hour"),
                makeLabTest("TST_06", "Brain MRI (Contrast)", "Radiology", 5500, "No acute infarction", "24 hours")
        ));

        LabReport lr1 = new LabReport();
        lr1.setReportId("LAB_7001");
        lr1.setTestId("TST_01");
        lr1.setTestName("Complete Blood Count (CBC)");
        lr1.setPatientId("PAT_1001");
        lr1.setPatientName("Aarav Verma");
        lr1.setDoctorId("DOC_02");
        lr1.setDoctorName("Dr. Rajesh Mehta");
        lr1.setResultSummary("Hemoglobin: 14.8 g/dL | WBC: 7,200 /µL | Platelets: 245,000 /µL — All parameters within normal reference range.");
        lr1.setReferenceRange("Hb 13-17 g/dL, WBC 4.5-11k /µL, Platelets 150-450k /µL");
        lr1.setStatus("completed");
        lr1.setReportDate(DateUtils.daysFromNowIso(-5));
        lr1.setCharge(450);
        lr1.setCreatedAt(System.currentTimeMillis() - 5L * 86400000L);
        db.labReports.add(lr1);

        LabReport lr2 = new LabReport();
        lr2.setReportId("LAB_7002");
        lr2.setTestId("TST_02");
        lr2.setTestName("Lipid Profile");
        lr2.setPatientId("PAT_1001");
        lr2.setPatientName("Aarav Verma");
        lr2.setDoctorId("DOC_01");
        lr2.setDoctorName("Dr. Ananya Sharma");
        lr2.setResultSummary("Sample collected; awaiting biochemistry analyzer verification.");
        lr2.setReferenceRange("Total Cholesterol < 200 mg/dL, LDL < 100 mg/dL");
        lr2.setStatus("processing");
        lr2.setReportDate(DateUtils.todayIso());
        lr2.setCharge(850);
        lr2.setCreatedAt(System.currentTimeMillis());
        db.labReports.add(lr2);

        // Bills & Payments
        Bill b1 = new Bill();
        b1.setBillId("BILL_4001");
        b1.setInvoiceNumber("INV-2026-1001");
        b1.setPatientId("PAT_1001");
        b1.setPatientName("Aarav Verma");
        b1.setAppointmentId("APT_9001");
        b1.setConsultationCharges(1200);
        b1.setMedicineCharges(340);
        b1.setLaboratoryCharges(850);
        b1.setRoomCharges(0);
        b1.setTreatmentCharges(0);
        b1.recalculateTotal();
        b1.setPaymentStatus(Constants.PAY_PENDING);
        b1.setBillDate(DateUtils.todayIso());
        b1.setNotes("Cardiology consultation + Lipid Profile");
        b1.setCreatedAt(System.currentTimeMillis());

        Bill b2 = new Bill();
        b2.setBillId("BILL_4002");
        b2.setInvoiceNumber("INV-2026-0994");
        b2.setPatientId("PAT_1001");
        b2.setPatientName("Aarav Verma");
        b2.setAppointmentId("APT_9002");
        b2.setConsultationCharges(700);
        b2.setMedicineCharges(210);
        b2.setLaboratoryCharges(450);
        b2.setRoomCharges(0);
        b2.setTreatmentCharges(0);
        b2.recalculateTotal();
        b2.setPaymentStatus(Constants.PAY_PAID);
        b2.setPaymentMethod(Constants.METHOD_SIMULATED_ONLINE);
        b2.setBillDate(DateUtils.daysFromNowIso(-6));
        b2.setPaidAt(System.currentTimeMillis() - 6L * 86400000L);
        b2.setNotes("OPD consultation, pharmacy & CBC");

        Bill b3 = new Bill();
        b3.setBillId("BILL_4003");
        b3.setInvoiceNumber("INV-2026-0998");
        b3.setPatientId("PAT_1002");
        b3.setPatientName("Sneha Kulkarni");
        b3.setConsultationCharges(1500);
        b3.setMedicineCharges(1800);
        b3.setLaboratoryCharges(2400);
        b3.setRoomCharges(24000);
        b3.setTreatmentCharges(4500);
        b3.recalculateTotal();
        b3.setPaymentStatus(Constants.PAY_PAID);
        b3.setPaymentMethod(Constants.METHOD_CASH);
        b3.setBillDate(DateUtils.daysFromNowIso(-2));
        b3.setPaidAt(System.currentTimeMillis() - 2L * 86400000L);
        b3.setNotes("ICU 2-day observation package");
        db.bills.addAll(Arrays.asList(b1, b2, b3));

        Payment pay1 = new Payment();
        pay1.setPaymentId("PAY_8001");
        pay1.setBillId("BILL_4002");
        pay1.setInvoiceNumber("INV-2026-0994");
        pay1.setPatientId("PAT_1001");
        pay1.setPatientName("Aarav Verma");
        pay1.setAmount(1360);
        pay1.setMethod(Constants.METHOD_SIMULATED_ONLINE);
        pay1.setStatus("success");
        pay1.setTransactionRef("SIM-TXN-2026994");
        pay1.setPaidDate(DateUtils.daysFromNowIso(-6));
        pay1.setPaidAt(System.currentTimeMillis() - 6L * 86400000L);
        db.payments.add(pay1);

        // Inventory Equipment
        db.inventory.addAll(Arrays.asList(
                makeInv("INV_01", "Ventilator Pro X5", "Life Support", 8, "Good", "ICU", "2026-10-15", "2027-01-15"),
                makeInv("INV_02", "12-Lead ECG Monitor", "Diagnostic", 12, "Good", "Cardiology", "2026-09-20", "2026-12-28"),
                makeInv("INV_03", "Digital X-Ray Unit", "Diagnostic", 3, "Needs Service", "Radiology", "2026-06-10", "2026-12-10"),
                makeInv("INV_04", "Defibrillator Biphasic", "Life Support", 6, "Good", "Emergency", "2026-11-01", "2027-02-01"),
                makeInv("INV_05", "Patient Infusion Pump", "Surgical", 22, "Good", "General Medicine", "2026-11-12", "2027-02-12")
        ));

        // Ambulances
        db.ambulances.addAll(Arrays.asList(
                makeAmb("AMB_01", "DL-01-MC-1081", "ALS (Advanced Life Support)", "Mahesh Yadav", "+91-98101-10801", "available", "Hospital Bay 1"),
                makeAmb("AMB_02", "DL-01-MC-1082", "ICU Mobile Unit", "Ramesh Kumar", "+91-98101-10802", "on_duty", "Sector 15 En Route"),
                makeAmb("AMB_03", "DL-01-MC-1083", "BLS (Basic Life Support)", "Suresh Verma", "+91-98101-10803", "available", "Hospital Bay 2"),
                makeAmb("AMB_04", "DL-01-MC-1084", "ALS (Advanced Life Support)", "Dinesh Singh", "+91-98101-10804", "maintenance", "Service Workshop")
        ));

        // Notifications
        db.notifications.addAll(Arrays.asList(
                new AppNotification("NTF_01", "PAT_1001", "Appointment Confirmed", "Dr. Ananya Sharma confirmed your Cardiology visit today at 10:30 AM.", "appointment"),
                new AppNotification("NTF_02", "PAT_1001", "Pending Invoice INV-2026-1001", "Amount ₹2,390 is pending. View or pay via Billing.", "billing"),
                new AppNotification("NTF_03", "admin", "Low Stock Alert: Epinephrine Injection", "Only 9 Vials remaining (reorder level: 20).", "stock"),
                new AppNotification("NTF_04", "admin", "Expired Medicine Alert: Cetirizine 10mg", "Batch expired 12 days ago. Remove from dispensary immediately.", "stock"),
                new AppNotification("NTF_05", "DOC_01", "Today's Schedule", "You have 3 appointments scheduled today.", "appointment")
        ));

        // Feedback
        Feedback fb = new Feedback();
        fb.setFeedbackId("FB_01");
        fb.setPatientId("PAT_1001");
        fb.setPatientName("Aarav Verma");
        fb.setDoctorId("DOC_02");
        fb.setDoctorName("Dr. Rajesh Mehta");
        fb.setRating(4.8f);
        fb.setComment("Very clear diagnosis and quick digital prescription experience.");
        fb.setDate(DateUtils.daysFromNowIso(-5));
        fb.setCreatedAt(System.currentTimeMillis() - 5L * 86400000L);
        db.feedbacks.add(fb);

        addAuditInternal("SYSTEM", "MediCare Seeder", "system", "DEMO_DATA_INITIALIZED", "ALL_COLLECTIONS", "20 fictional Firestore collections seeded for academic demonstration");
    }

    private Patient makePatient(String id, String uid, String name, String email, String phone, int age,
                                String gender, String blood, String address, String emg, String allergies,
                                String conditions, boolean admitted, String bedId, String ward) {
        Patient p = new Patient();
        p.setPatientId(id); p.setUid(uid); p.setFullName(name); p.setEmail(email); p.setPhone(phone);
        p.setAge(age); p.setGender(gender); p.setBloodGroup(blood); p.setAddress(address);
        p.setEmergencyContact(emg); p.setAllergies(allergies); p.setChronicConditions(conditions);
        p.setAdmitted(admitted); p.setCurrentBedId(bedId); p.setCurrentWardName(ward);
        p.setRegisteredAt(System.currentTimeMillis() - 30L * 86400000L);
        p.setUpdatedAt(System.currentTimeMillis());
        return p;
    }

    private Doctor makeDoctor(String id, String uid, String name, String email, String deptId, String deptName,
                              String spec, String qual, int exp, double fee, double rating, int reviews,
                              String days, String hours, String room, boolean avail, String bio, List<String> slots) {
        Doctor d = new Doctor();
        d.setDoctorId(id); d.setUid(uid); d.setFullName(name); d.setEmail(email); d.setPhone("+91-98111-" + (10000 + exp * 123));
        d.setDepartmentId(deptId); d.setDepartmentName(deptName); d.setSpecialization(spec); d.setQualification(qual);
        d.setExperienceYears(exp); d.setConsultationFee(fee); d.setRating(rating); d.setReviewCount(reviews);
        d.setWorkingDays(days); d.setWorkingHours(hours); d.setRoomNumber(room); d.setAvailable(avail);
        d.setActive(true); d.setBio(bio); d.setAvailableSlots(new ArrayList<>(slots));
        d.setUpdatedAt(System.currentTimeMillis());
        return d;
    }

    private Staff makeStaff(String id, String name, String role, String dept, String phone, String email, String shift) {
        Staff s = new Staff();
        s.setStaffId(id); s.setFullName(name); s.setRoleTitle(role); s.setDepartmentName(dept);
        s.setPhone(phone); s.setEmail(email); s.setShiftSchedule(shift); s.setActive(true);
        s.setJoinedAt(System.currentTimeMillis() - 120L * 86400000L);
        return s;
    }

    private Bed makeBed(String id, String num, String wardId, String wardName, String status, String patId, String patName, double rate) {
        Bed b = new Bed();
        b.setBedId(id); b.setBedNumber(num); b.setWardId(wardId); b.setWardName(wardName);
        b.setStatus(status); b.setPatientId(patId); b.setPatientName(patName); b.setDailyRate(rate);
        b.setUpdatedAt(System.currentTimeMillis());
        return b;
    }

    private Appointment makeAppt(String id, String patId, String patName, String docId, String docName,
                                 String deptId, String deptName, String date, String slot, String reason,
                                 String status, double fee) {
        Appointment a = new Appointment();
        a.setAppointmentId(id); a.setPatientId(patId); a.setPatientName(patName);
        a.setDoctorId(docId); a.setDoctorName(docName); a.setDepartmentId(deptId); a.setDepartmentName(deptName);
        a.setDate(date); a.setTimeSlot(slot); a.setReason(reason); a.setStatus(status); a.setFee(fee);
        a.setQrPayload("MEDICARE|" + id + "|" + date + "|" + slot);
        a.setCreatedAt(System.currentTimeMillis()); a.setUpdatedAt(System.currentTimeMillis());
        return a;
    }

    private Medicine makeMed(String id, String name, String cat, String mfg, double price, int qty, int reorder, String expiry, String unit) {
        Medicine m = new Medicine();
        m.setMedicineId(id); m.setName(name); m.setCategory(cat); m.setManufacturer(mfg);
        m.setPrice(price); m.setStockQuantity(qty); m.setReorderLevel(reorder); m.setExpiryDate(expiry);
        m.setUnit(unit); m.setUpdatedAt(System.currentTimeMillis());
        return m;
    }

    private LabTest makeLabTest(String id, String name, String cat, double price, String range, String tat) {
        LabTest t = new LabTest();
        t.setTestId(id); t.setName(name); t.setCategory(cat); t.setPrice(price);
        t.setNormalRange(range); t.setTurnaroundTime(tat); t.setActive(true);
        return t;
    }

    private InventoryItem makeInv(String id, String name, String cat, int qty, String cond, String dept, String last, String next) {
        InventoryItem i = new InventoryItem();
        i.setItemId(id); i.setName(name); i.setCategory(cat); i.setQuantity(qty);
        i.setCondition(cond); i.setDepartmentName(dept); i.setLastMaintenanceDate(last); i.setNextMaintenanceDate(next);
        i.setNotes("Scheduled preventive maintenance tracked.");
        return i;
    }

    private Ambulance makeAmb(String id, String vehicle, String type, String driver, String phone, String status, String loc) {
        Ambulance a = new Ambulance();
        a.setAmbulanceId(id); a.setVehicleNumber(vehicle); a.setType(type);
        a.setDriverName(driver); a.setDriverPhone(phone); a.setStatus(status); a.setCurrentLocation(loc);
        return a;
    }
}
