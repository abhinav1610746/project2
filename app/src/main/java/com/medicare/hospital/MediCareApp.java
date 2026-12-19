package com.medicare.hospital;

import android.app.Application;

import com.google.firebase.FirebaseApp;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.services.NotificationHelper;
import com.medicare.hospital.utils.ThemeManager;

public class MediCareApp extends Application {
    private static boolean firebaseActive = false;

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applySavedTheme(this);
        NotificationHelper.createChannels(this);

        // Detect whether a real google-services.json was linked at build time.
        try {
            firebaseActive = !FirebaseApp.getApps(this).isEmpty();
        } catch (Throwable t) {
            firebaseActive = false;
        }

        // Initialize repository (automatically seeds offline fictional demo data if empty).
        MediCareRepository.getInstance(this);
    }

    public static boolean isFirebaseActive() {
        return firebaseActive;
    }
}
