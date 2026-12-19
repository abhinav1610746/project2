package com.medicare.hospital.repositories;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.medicare.hospital.MediCareApp;
import com.medicare.hospital.authentication.SessionManager;
import com.medicare.hospital.models.*;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.SecurityUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Unified MVVM Repository facade.
 * Uses persistent LocalDemoStore immediately so the app is 100% functional offline,
 * and mirrors every write to live Cloud Firestore/Auth when google-services.json is configured.
 */
public class MediCareRepository {
    private static volatile MediCareRepository instance;
    private final Context appContext;
    private final LocalDemoStore store;
    private final SessionManager session;
    private FirebaseRepository firebaseRepo;
    private final MutableLiveData<Integer> dataVersion = new MutableLiveData<>(0);

    private MediCareRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.store = new LocalDemoStore(appContext);
        this.session = new SessionManager(appContext);
        if (MediCareApp.isFirebaseActive()) {
            try {
                this.firebaseRepo = new FirebaseRepository();
            } catch (Throwable t) {
                this.firebaseRepo = null;
            }
        }
    }

    public static MediCareRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (MediCareRepository.class) {
                if (instance == null) {
                    instance = new MediCareRepository(context);
                }
            }
        }
        return instance;
    }

    public LiveData<Integer> getDataVersion() {
        return dataVersion;
    }

    public void notifyChanged() {
        Integer cur = dataVersion.getValue();
        dataVersion.postValue(cur == null ? 1 : cur + 1);
    }

    public SessionManager getSession() { return session; }
    public LocalDemoStore getStore() { return store; }
    public boolean isLiveFirebase() { return firebaseRepo != null; }

    private User currentActor() {
        User u = session.getCurrentUser();
        return u != null ? u : new User("SYSTEM", "system@medicare", "System", Constants.ROLE_ADMIN, "");
    }

    // ---------------- AUTH ----------------
    public interface AuthCallback {
        void onSuccess(User user, String linkedId);
        void onError(String error);
    }

    public void login(String email, String password, AuthCallback cb) {
        if (isLiveFirebase()) {
            firebaseRepo.signIn(email, password, new FirebaseRepository.Callback<User>() {
                @Override public void onSuccess(User u) {
                    String linked = store.findLinkedEntityId(u);
                    session.saveSession(u, linked);
                    cb.onSuccess(u, linked);
                }
                @Override public void onError(String msg) { cb.onError(msg); }
            });
            return;
        }
        User u = store.login(email, password);
        if (u != null) {
            String linked = store.findLinkedEntityId(u);
            session.saveSession(u, linked);
            cb.onSuccess(u, linked);
        } else {
            cb.onError("Invalid credentials. In Demo Mode, register a new account or tap a Demo Role button below.");
        }
    }

    public void registerPatient(String name, String email, String phone, String password,
                                int age, String gender, String bloodGroup, AuthCallback cb) {
        if (isLiveFirebase()) {
            firebaseRepo.registerPatient(name, email, phone, password, age, gender, bloodGroup, new FirebaseRepository.Callback<User>() {
                @Override public void onSuccess(User u) {
                    session.saveSession(u, u.getUid());
                    cb.onSuccess(u, u.getUid());
                }
                @Override public void onError(String msg) { cb.onError(msg); }
            });
            return;
        }
        User u = store.registerPatient(name, email, phone, password, age, gender, bloodGroup);
        if (u != null) {
            String linked = store.findLinkedEntityId(u);
            session.saveSession(u, linked);
            notifyChanged();
            cb.onSuccess(u, linked);
        } else {
            cb.onError("An account with this email already exists.");
        }
    }

    public void loginAsDemoRole(String role, AuthCallback cb) {
        User u = store.getDemoRoleUser(role);
        if (u == null) {
            cb.onError("Demo account unavailable for role: " + role);
            return;
        }
        String linked = store.findLinkedEntityId(u);
        session.saveSession(u, linked);
        store.addAuditInternal(u.getUid(), u.getFullName(), u.getRole(), "DEMO_LOGIN", u.getRole(), "Entered Demo Sandbox Mode");
        store.save();
        cb.onSuccess(u, linked);
    }

    public void logout() {
        if (firebaseRepo != null) firebaseRepo.signOut();
        session.clearSession();
    }

    // ---------------- READ HELPERS ----------------
    public List<Department> getDepartments() { return new ArrayList<>(store.getDb().departments); }
    public List<Doctor> getDoctors() { return new ArrayList<>(store.getDb().doctors); }
    public List<Patient> getPatients() { return new ArrayList<>(store.getDb().patients); }
    public List<Staff> getStaff() { return new ArrayList<>(store.getDb().staff); }
    public List<Appointment> getAppointments() { return new ArrayList<>(store.getDb().appointments); }
    public List<Prescription> getPrescriptions() { return new ArrayList<>(store.getDb().prescriptions); }
    public List<MedicalRecord> getMedicalRecords() { return new ArrayList<>(store.getDb().medicalRecords); }
    public List<Ward> getWards() { return new ArrayList<>(store.getDb().wards); }
    public List<Bed> getBeds() { return new ArrayList<>(store.getDb().beds); }
    public List<Admission> getAdmissions() { return new ArrayList<>(store.getDb().admissions); }
    public List<Medicine> getMedicines() { return new ArrayList<>(store.getDb().medicines); }
    public List<LabTest> getLabTests() { return new ArrayList<>(store.getDb().labTests); }
    public List<LabReport> getLabReports() { return new ArrayList<>(store.getDb().labReports); }
    public List<Bill> getBills() { return new ArrayList<>(store.getDb().bills); }
    public List<Payment> getPayments() { return new ArrayList<>(store.getDb().payments); }
    public List<InventoryItem> getInventory() { return new ArrayList<>(store.getDb().inventory); }
    public List<Ambulance> getAmbulances() { return new ArrayList<>(store.getDb().ambulances); }
    public List<AuditLog> getAuditLogs() { return new ArrayList<>(store.getDb().auditLogs); }
    public List<Feedback> getFeedbacks() { return new ArrayList<>(store.getDb().feedbacks); }

    public List<AppNotification> getNotificationsForCurrentUser() {
        User u = session.getCurrentUser();
        String linked = session.getLinkedEntityId();
        List<AppNotification> out = new ArrayList<>();
        for (AppNotification n : store.getDb().notifications) {
            if ("all".equals(n.getTargetUserId())
                    || (u != null && u.getRole().equalsIgnoreCase(n.getTargetUserId()))
                    || (linked != null && linked.equals(n.getTargetUserId()))
                    || (u != null && u.getUid().equals(n.getTargetUserId()))) {
                out.add(n);
            }
        }
        return out;
    }

    public Doctor getDoctorById(String id) {
        for (Doctor d : store.getDb().doctors) if (d.getDoctorId().equals(id)) return d;
        return null;
    }

    public Patient getPatientById(String id) {
        for (Patient p : store.getDb().patients) {
            if (p.getPatientId().equals(id) || (p.getUid() != null && p.getUid().equals(id))) return p;
        }
        return null;
    }

    public Appointment getAppointmentById(String id) {
        for (Appointment a : store.getDb().appointments) if (a.getAppointmentId().equals(id)) return a;
        return null;
    }

    // ---------------- APPOINTMENTS ----------------
    public String bookAppointment(Appointment appt) {
        String res = store.bookAppointmentAtomic(appt, currentActor());
        if (!"CONFLICT".equals(res)) {
            if (firebaseRepo != null) firebaseRepo.syncDocument(Constants.COL_APPOINTMENTS, res, appt);
            notifyChanged();
        }
        return res;
    }

    public boolean rescheduleAppointment(String appointmentId, String newDate, String newSlot) {
        Appointment a = getAppointmentById(appointmentId);
        if (a == null) return false;
        if (store.isSlotBooked(a.getDoctorId(), newDate, newSlot, appointmentId)) return false;
        a.setDate(newDate);
        a.setTimeSlot(newSlot);
        a.setStatus(Constants.APPT_PENDING);
        a.setQrPayload("MEDICARE|" + appointmentId + "|" + newDate + "|" + newSlot);
        a.setUpdatedAt(System.currentTimeMillis());
        store.addAuditInternal(currentActor().getUid(), currentActor().getFullName(), currentActor().getRole(),
                "APPOINTMENT_RESCHEDULED", appointmentId, newDate + " " + newSlot);
        store.save();
        if (firebaseRepo != null) firebaseRepo.syncDocument(Constants.COL_APPOINTMENTS, appointmentId, a);
        notifyChanged();
        return true;
    }

    public void updateAppointmentStatus(String appointmentId, String status) {
        Appointment a = getAppointmentById(appointmentId);
        if (a == null) return;
        a.setStatus(status);
        a.setUpdatedAt(System.currentTimeMillis());
        store.getDb().notifications.add(0, new AppNotification(
                SecurityUtils.generateId("NTF"), a.getPatientId(),
                "Appointment " + status.substring(0, 1).toUpperCase() + status.substring(1),
                a.getDoctorName() + " • " + a.getDate() + " at " + a.getTimeSlot(),
                "appointment"));
        store.addAuditInternal(currentActor().getUid(), currentActor().getFullName(), currentActor().getRole(),
                "APPOINTMENT_" + status.toUpperCase(), appointmentId, a.getPatientName());
        store.save();
        if (firebaseRepo != null) firebaseRepo.syncDocument(Constants.COL_APPOINTMENTS, appointmentId, a);
        notifyChanged();
    }

    // ---------------- PRESCRIPTIONS & RECORDS ----------------
    public void addPrescription(Prescription rx) {
        if (rx.getPrescriptionId() == null || rx.getPrescriptionId().isEmpty()) {
            rx.setPrescriptionId(SecurityUtils.generateId("RX"));
        }
        rx.setCreatedDate(DateUtils.todayIso());
        rx.setCreatedAt(System.currentTimeMillis());
        store.getDb().prescriptions.add(0, rx);

        // Also mirror summary into medical records
        MedicalRecord mr = new MedicalRecord();
        mr.setRecordId(SecurityUtils.generateId("REC"));
        mr.setPatientId(rx.getPatientId());
        mr.setPatientName(rx.getPatientName());
        mr.setDoctorId(rx.getDoctorId());
        mr.setDoctorName(rx.getDoctorName());
        mr.setRecordType("Prescription");
        mr.setTitle("Rx: " + rx.getDiagnosis());
        mr.setDiagnosis(rx.getDiagnosis());
        mr.setTreatmentNotes(rx.getMedicines().size() + " medicine(s) prescribed. " + rx.getInstructions());
        mr.setRecommendedTests("");
        mr.setDate(DateUtils.todayIso());
        mr.setCreatedAt(System.currentTimeMillis());
        store.getDb().medicalRecords.add(0, mr);

        store.getDb().notifications.add(0, new AppNotification(
                SecurityUtils.generateId("NTF"), rx.getPatientId(),
                "New Digital Prescription",
                rx.getDoctorName() + " issued a prescription for " + rx.getDiagnosis(),
                "prescription"));
        store.addAuditInternal(currentActor().getUid(), currentActor().getFullName(), currentActor().getRole(),
                "PRESCRIPTION_ISSUED", rx.getPrescriptionId(), rx.getPatientName());
        store.save();
        if (firebaseRepo != null) {
            firebaseRepo.syncDocument(Constants.COL_PRESCRIPTIONS, rx.getPrescriptionId(), rx);
            firebaseRepo.syncDocument(Constants.COL_MEDICAL_RECORDS, mr.getRecordId(), mr);
        }
        notifyChanged();
    }

    public void addMedicalRecord(MedicalRecord mr) {
        if (mr.getRecordId() == null || mr.getRecordId().isEmpty()) {
            mr.setRecordId(SecurityUtils.generateId("REC"));
        }
        mr.setDate(DateUtils.todayIso());
        mr.setCreatedAt(System.currentTimeMillis());
        store.getDb().medicalRecords.add(0, mr);
        store.addAuditInternal(currentActor().getUid(), currentActor().getFullName(), currentActor().getRole(),
                "MEDICAL_RECORD_ADDED", mr.getRecordId(), mr.getPatientName() + " - " + mr.getTitle());
        store.save();
        if (firebaseRepo != null) firebaseRepo.syncDocument(Constants.COL_MEDICAL_RECORDS, mr.getRecordId(), mr);
        notifyChanged();
    }

    // ---------------- PATIENTS / DOCTORS / STAFF / DEPTS ----------------
    public void savePatient(Patient p) {
        boolean found = false;
        List<Patient> list = store.getDb().patients;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getPatientId().equals(p.getPatientId())) {
                p.setUpdatedAt(System.currentTimeMillis());
                list.set(i, p);
                found = true;
                break;
            }
        }
        if (!found) {
            p.setPatientId(SecurityUtils.generateId("PAT"));
            p.setRegisteredAt(System.currentTimeMillis());
            p.setUpdatedAt(System.currentTimeMillis());
            list.add(0, p);
        }
        // Keep session name synced if editing self
        User cur = session.getCurrentUser();
        if (cur != null && cur.getUid().equals(p.getUid())) {
            cur.setFullName(p.getFullName());
            cur.setPhone(p.getPhone());
            session.saveSession(cur, p.getPatientId());
        }
        store.save();
        if (firebaseRepo != null) firebaseRepo.syncDocument(Constants.COL_PATIENTS, p.getPatientId(), p);
        notifyChanged();
    }

    public void saveDoctor(Doctor d) {
        boolean found = false;
        List<Doctor> list = store.getDb().doctors;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getDoctorId().equals(d.getDoctorId())) {
                d.setUpdatedAt(System.currentTimeMillis());
                list.set(i, d);
                found = true;
                break;
            }
        }
        if (!found) {
            d.setDoctorId(SecurityUtils.generateId("DOC"));
            d.setActive(true);
            d.setAvailable(true);
            d.setRating(4.8);
            d.setUpdatedAt(System.currentTimeMillis());
            list.add(0, d);
            store.addAuditInternal(currentActor().getUid(), currentActor().getFullName(), currentActor().getRole(),
                    "DOCTOR_CREATED", d.getDoctorId(), d.getFullName() + " (" + d.getDepartmentName() + ")");
        } else {
            store.addAuditInternal(currentActor().getUid(), currentActor().getFullName(), currentActor().getRole(),
                    "DOCTOR_UPDATED", d.getDoctorId(), d.getFullName());
        }
        store.save();
        if (firebaseRepo != null) firebaseRepo.syncDocument(Constants.COL_DOCTORS, d.getDoctorId(), d);
        notifyChanged();
    }

    public void saveStaff(Staff s) {
        List<Staff> list = store.getDb().staff;
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getStaffId().equals(s.getStaffId())) { list.set(i, s); found = true; break; }
        }
        if (!found) {
            s.setStaffId(SecurityUtils.generateId("STF"));
            s.setActive(true);
            s.setJoinedAt(System.currentTimeMillis());
            list.add(0, s);
        }
        store.save();
        if (firebaseRepo != null) firebaseRepo.syncDocument(Constants.COL_STAFF, s.getStaffId(), s);
        notifyChanged();
    }

    public void saveDepartment(Department dept) {
        List<Department> list = store.getDb().departments;
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getDepartmentId().equals(dept.getDepartmentId())) { list.set(i, dept); found = true; break; }
        }
        if (!found) {
            dept.setDepartmentId(SecurityUtils.generateId("DEPT"));
            dept.setActive(true);
            list.add(dept);
        }
        store.save();
        if (firebaseRepo != null) firebaseRepo.syncDocument(Constants.COL_DEPARTMENTS, dept.getDepartmentId(), dept);
        notifyChanged();
    }

    // ---------------- BEDS / PHARMACY / LAB / BILLING ----------------
    public boolean allocateBed(String bedId, String patientId, String doctorId, String reason) {
        boolean ok = store.allocateBedAtomic(bedId, patientId, doctorId, reason, currentActor());
        if (ok) notifyChanged();
        return ok;
    }

    public boolean dischargeBed(String bedId) {
        boolean ok = store.dischargeBedAtomic(bedId, currentActor());
        if (ok) notifyChanged();
        return ok;
    }

    public void saveMedicine(Medicine m) {
        List<Medicine> list = store.getDb().medicines;
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getMedicineId().equals(m.getMedicineId())) { list.set(i, m); found = true; break; }
        }
        if (!found) {
            m.setMedicineId(SecurityUtils.generateId("MED"));
            list.add(0, m);
        }
        m.setUpdatedAt(System.currentTimeMillis());
        store.save();
        if (firebaseRepo != null) firebaseRepo.syncDocument(Constants.COL_MEDICINES, m.getMedicineId(), m);
        notifyChanged();
    }

    public boolean adjustStock(String medicineId, int delta) {
        boolean ok = store.adjustMedicineStockAtomic(medicineId, delta, currentActor());
        if (ok) notifyChanged();
        return ok;
    }

    public void saveLabTest(LabTest t) {
        List<LabTest> list = store.getDb().labTests;
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getTestId().equals(t.getTestId())) { list.set(i, t); found = true; break; }
        }
        if (!found) {
            t.setTestId(SecurityUtils.generateId("TST"));
            t.setActive(true);
            list.add(0, t);
        }
        store.save();
        notifyChanged();
    }

    public void saveLabReport(LabReport r) {
        List<LabReport> list = store.getDb().labReports;
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getReportId().equals(r.getReportId())) { list.set(i, r); found = true; break; }
        }
        if (!found) {
            r.setReportId(SecurityUtils.generateId("LAB"));
            r.setReportDate(DateUtils.todayIso());
            r.setCreatedAt(System.currentTimeMillis());
            list.add(0, r);
            store.getDb().notifications.add(0, new AppNotification(
                    SecurityUtils.generateId("NTF"), r.getPatientId(),
                    "Lab Report Update: " + r.getTestName(),
                    "Status: " + r.getStatus().toUpperCase(), "system"));
        }
        store.save();
        if (firebaseRepo != null) firebaseRepo.syncDocument(Constants.COL_LAB_REPORTS, r.getReportId(), r);
        notifyChanged();
    }

    public void saveBill(Bill b) {
        b.recalculateTotal();
        List<Bill> list = store.getDb().bills;
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getBillId().equals(b.getBillId())) { list.set(i, b); found = true; break; }
        }
        if (!found) {
            b.setBillId(SecurityUtils.generateId("BILL"));
            b.setInvoiceNumber("INV-2026-" + (1002 + list.size()));
            b.setBillDate(DateUtils.todayIso());
            b.setPaymentStatus(Constants.PAY_PENDING);
            b.setCreatedAt(System.currentTimeMillis());
            list.add(0, b);
            store.getDb().notifications.add(0, new AppNotification(
                    SecurityUtils.generateId("NTF"), b.getPatientId(),
                    "New Invoice " + b.getInvoiceNumber(),
                    "Total payable: " + DateUtils.formatCurrency(b.getTotalAmount()), "billing"));
        }
        store.save();
        if (firebaseRepo != null) firebaseRepo.syncDocument(Constants.COL_BILLS, b.getBillId(), b);
        notifyChanged();
    }

    public void payBill(String billId, String method) {
        for (Bill b : store.getDb().bills) {
            if (b.getBillId().equals(billId)) {
                b.setPaymentStatus(Constants.PAY_PAID);
                b.setPaymentMethod(method);
                b.setPaidAt(System.currentTimeMillis());

                Payment p = new Payment();
                p.setPaymentId(SecurityUtils.generateId("PAY"));
                p.setBillId(b.getBillId());
                p.setInvoiceNumber(b.getInvoiceNumber());
                p.setPatientId(b.getPatientId());
                p.setPatientName(b.getPatientName());
                p.setAmount(b.getTotalAmount());
                p.setMethod(method);
                p.setStatus("success");
                p.setTransactionRef((Constants.METHOD_SIMULATED_ONLINE.equals(method) ? "SIM-TXN-" : "CASH-") + (System.currentTimeMillis() % 1000000));
                p.setPaidDate(DateUtils.todayIso());
                p.setPaidAt(System.currentTimeMillis());
                store.getDb().payments.add(0, p);

                store.addAuditInternal(currentActor().getUid(), currentActor().getFullName(), currentActor().getRole(),
                        "BILL_PAID", b.getInvoiceNumber(), DateUtils.formatCurrency(b.getTotalAmount()) + " via " + method);
                store.save();
                if (firebaseRepo != null) {
                    firebaseRepo.syncDocument(Constants.COL_BILLS, b.getBillId(), b);
                    firebaseRepo.syncDocument(Constants.COL_PAYMENTS, p.getPaymentId(), p);
                }
                notifyChanged();
                return;
            }
        }
    }

    public void saveInventoryItem(InventoryItem item) {
        List<InventoryItem> list = store.getDb().inventory;
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getItemId().equals(item.getItemId())) { list.set(i, item); found = true; break; }
        }
        if (!found) {
            item.setItemId(SecurityUtils.generateId("INV"));
            list.add(0, item);
        }
        store.save();
        notifyChanged();
    }

    public void saveAmbulance(Ambulance amb) {
        List<Ambulance> list = store.getDb().ambulances;
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getAmbulanceId().equals(amb.getAmbulanceId())) { list.set(i, amb); found = true; break; }
        }
        if (!found) {
            amb.setAmbulanceId(SecurityUtils.generateId("AMB"));
            list.add(0, amb);
        }
        store.save();
        notifyChanged();
    }

    public void addFeedback(Feedback fb) {
        fb.setFeedbackId(SecurityUtils.generateId("FB"));
        fb.setDate(DateUtils.todayIso());
        fb.setCreatedAt(System.currentTimeMillis());
        store.getDb().feedbacks.add(0, fb);
        store.save();
        notifyChanged();
    }

    public void markAllNotificationsRead() {
        for (AppNotification n : store.getDb().notifications) n.setRead(true);
        store.save();
        notifyChanged();
    }

    public void resetDemoData() {
        store.resetDemoData();
        notifyChanged();
    }
}
