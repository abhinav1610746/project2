package com.medicare.hospital.repositories;

import android.net.Uri;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.medicare.hospital.models.*;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.SecurityUtils;

/**
 * Live Firebase backend layer (Authentication, Cloud Firestore transactions, Firebase Storage).
 * Activated automatically once a valid google-services.json is placed in app/.
 */
public class FirebaseRepository {
    private final FirebaseAuth auth;
    private final FirebaseFirestore db;
    private final FirebaseStorage storage;

    public interface Callback<T> {
        void onSuccess(T data);
        void onError(String message);
    }

    public FirebaseRepository() {
        this.auth = FirebaseAuth.getInstance();
        this.db = FirebaseFirestore.getInstance();
        this.storage = FirebaseStorage.getInstance();
    }

    public void signIn(String email, String password, Callback<User> cb) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(res -> {
                    String uid = res.getUser().getUid();
                    db.collection(Constants.COL_USERS).document(uid).get()
                            .addOnSuccessListener(snap -> {
                                User u = snap.toObject(User.class);
                                if (u != null) {
                                    u.setEmailVerified(res.getUser().isEmailVerified());
                                    cb.onSuccess(u);
                                } else {
                                    cb.onError("User profile missing in Firestore.");
                                }
                            })
                            .addOnFailureListener(e -> cb.onError(e.getMessage()));
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void registerPatient(String name, String email, String phone, String password,
                                int age, String gender, String bloodGroup, Callback<User> cb) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(res -> {
                    String uid = res.getUser().getUid();
                    res.getUser().sendEmailVerification();
                    User user = new User(uid, email, name, Constants.ROLE_PATIENT, phone);
                    Patient p = new Patient();
                    p.setPatientId(uid);
                    p.setUid(uid);
                    p.setFullName(name);
                    p.setEmail(email);
                    p.setPhone(phone);
                    p.setAge(age);
                    p.setGender(gender);
                    p.setBloodGroup(bloodGroup);
                    p.setRegisteredAt(System.currentTimeMillis());
                    p.setUpdatedAt(System.currentTimeMillis());

                    db.collection(Constants.COL_USERS).document(uid).set(user)
                            .addOnSuccessListener(v -> db.collection(Constants.COL_PATIENTS).document(uid).set(p)
                                    .addOnSuccessListener(v2 -> cb.onSuccess(user))
                                    .addOnFailureListener(e -> cb.onError(e.getMessage())))
                            .addOnFailureListener(e -> cb.onError(e.getMessage()));
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void sendPasswordReset(String email, Callback<Boolean> cb) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(v -> cb.onSuccess(true))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    /**
     * Firestore transaction locking deterministic slot doc ID to prevent double-booking.
     */
    public void bookAppointmentTransaction(Appointment appt, Callback<String> cb) {
        String slotLockId = appt.getDoctorId() + "_" + appt.getDate() + "_" + appt.getTimeSlot().replaceAll("[^A-Za-z0-9]", "");
        DocumentReference apptRef = db.collection(Constants.COL_APPOINTMENTS).document(slotLockId);

        db.runTransaction(transaction -> {
            if (transaction.get(apptRef).exists()) {
                String status = transaction.get(apptRef).getString("status");
                if (!Constants.APPT_CANCELLED.equals(status) && !Constants.APPT_REJECTED.equals(status)) {
                    throw new IllegalStateException("This slot is already booked.");
                }
            }
            appt.setAppointmentId(slotLockId);
            appt.setStatus(Constants.APPT_PENDING);
            appt.setCreatedAt(System.currentTimeMillis());
            appt.setUpdatedAt(System.currentTimeMillis());
            appt.setQrPayload("MEDICARE|" + slotLockId + "|" + appt.getDate() + "|" + appt.getTimeSlot());
            transaction.set(apptRef, appt);
            return slotLockId;
        }).addOnSuccessListener(cb::onSuccess).addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    /**
     * Firestore transaction preventing two patients from taking the same bed simultaneously.
     */
    public void allocateBedTransaction(String bedId, String patientId, String patientName,
                                       String doctorId, String doctorName, String reason, Callback<Boolean> cb) {
        DocumentReference bedRef = db.collection(Constants.COL_BEDS).document(bedId);
        DocumentReference patRef = db.collection(Constants.COL_PATIENTS).document(patientId);
        String admId = SecurityUtils.generateId("ADM");
        DocumentReference admRef = db.collection(Constants.COL_ADMISSIONS).document(admId);

        db.runTransaction(tx -> {
            String status = tx.get(bedRef).getString("status");
            if (!Constants.BED_AVAILABLE.equals(status)) {
                throw new IllegalStateException("Bed is no longer available.");
            }
            String bedNum = tx.get(bedRef).getString("bedNumber");
            String wardName = tx.get(bedRef).getString("wardName");
            tx.update(bedRef, "status", Constants.BED_OCCUPIED, "patientId", patientId,
                    "patientName", patientName, "updatedAt", System.currentTimeMillis());
            tx.update(patRef, "admitted", true, "currentBedId", bedId, "currentWardName", wardName);
            Admission adm = new Admission();
            adm.setAdmissionId(admId); adm.setPatientId(patientId); adm.setPatientName(patientName);
            adm.setDoctorId(doctorId); adm.setDoctorName(doctorName); adm.setBedId(bedId);
            adm.setBedNumber(bedNum); adm.setWardName(wardName); adm.setReason(reason);
            adm.setAdmittedDate(DateUtils.todayIso()); adm.setStatus("active");
            adm.setAdmittedAt(System.currentTimeMillis());
            tx.set(admRef, adm);
            return true;
        }).addOnSuccessListener(cb::onSuccess).addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void uploadLabReportFile(String reportId, Uri fileUri, Callback<String> cb) {
        StorageReference ref = storage.getReference("lab_reports/" + reportId + ".pdf");
        ref.putFile(fileUri)
                .continueWithTask(task -> ref.getDownloadUrl())
                .addOnSuccessListener(uri -> {
                    db.collection(Constants.COL_LAB_REPORTS).document(reportId)
                            .update("reportUrl", uri.toString());
                    cb.onSuccess(uri.toString());
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void syncDocument(String collection, String docId, Object model) {
        try {
            db.collection(collection).document(docId).set(model);
        } catch (Exception ignored) {
        }
    }

    public void deleteDocument(String collection, String docId) {
        try {
            db.collection(collection).document(docId).delete();
        } catch (Exception ignored) {
        }
    }

    public void signOut() {
        try {
            auth.signOut();
        } catch (Exception ignored) {
        }
    }
}
