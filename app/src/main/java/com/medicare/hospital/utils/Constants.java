package com.medicare.hospital.utils;

public final class Constants {
    private Constants() {}

    // Roles
    public static final String ROLE_PATIENT = "patient";
    public static final String ROLE_DOCTOR = "doctor";
    public static final String ROLE_ADMIN = "admin";

    // Firestore collection names (all 20 collections)
    public static final String COL_USERS = "users";
    public static final String COL_PATIENTS = "patients";
    public static final String COL_DOCTORS = "doctors";
    public static final String COL_DEPARTMENTS = "departments";
    public static final String COL_STAFF = "staff";
    public static final String COL_APPOINTMENTS = "appointments";
    public static final String COL_PRESCRIPTIONS = "prescriptions";
    public static final String COL_MEDICAL_RECORDS = "medical_records";
    public static final String COL_BEDS = "beds";
    public static final String COL_WARDS = "wards";
    public static final String COL_ADMISSIONS = "admissions";
    public static final String COL_MEDICINES = "medicines";
    public static final String COL_LAB_TESTS = "laboratory_tests";
    public static final String COL_LAB_REPORTS = "laboratory_reports";
    public static final String COL_BILLS = "bills";
    public static final String COL_PAYMENTS = "payments";
    public static final String COL_INVENTORY = "inventory";
    public static final String COL_AMBULANCES = "ambulances";
    public static final String COL_NOTIFICATIONS = "notifications";
    public static final String COL_AUDIT_LOGS = "audit_logs";
    public static final String COL_FEEDBACK = "feedback";

    // Appointment Status
    public static final String APPT_PENDING = "pending";
    public static final String APPT_CONFIRMED = "confirmed";
    public static final String APPT_COMPLETED = "completed";
    public static final String APPT_CANCELLED = "cancelled";
    public static final String APPT_REJECTED = "rejected";

    // Bed Status
    public static final String BED_AVAILABLE = "available";
    public static final String BED_OCCUPIED = "occupied";
    public static final String BED_MAINTENANCE = "maintenance";

    // Payment Status / Method
    public static final String PAY_PENDING = "pending";
    public static final String PAY_PAID = "paid";
    public static final String METHOD_CASH = "cash";
    public static final String METHOD_SIMULATED_ONLINE = "simulated_online";

    // Preferences
    public static final String PREFS_SESSION = "medicare_session";
    public static final String PREFS_DEMO_DB = "medicare_demo_db";
    public static final String PREFS_THEME = "medicare_theme";
    public static final String KEY_ONBOARDING_DONE = "onboarding_done";
    public static final String KEY_DARK_MODE = "dark_mode";

    // Intent Extras
    public static final String EXTRA_DOCTOR_ID = "extra_doctor_id";
    public static final String EXTRA_PATIENT_ID = "extra_patient_id";
    public static final String EXTRA_APPOINTMENT_ID = "extra_appointment_id";
    public static final String EXTRA_DEPARTMENT_NAME = "extra_department_name";
    public static final String EXTRA_USERS_TAB = "extra_users_tab";
}
