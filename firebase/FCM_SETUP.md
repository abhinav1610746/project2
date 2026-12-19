# Firebase Cloud Messaging (FCM) Setup

The project includes **full local Android notification channels and scheduled reminders** out of the box via `NotificationHelper` and `AppointmentReminderReceiver`.

To activate **remote push notifications via FCM**:

1. Sync Gradle with internet access and uncomment this line in `app/build.gradle`:
   ```gradle
   implementation 'com.google.firebase:firebase-messaging'
   ```
2. Place your real `google-services.json` inside `app/`.
3. Copy `MediCareMessagingService.java.template` to:
   `app/src/main/java/com/medicare/hospital/services/MediCareMessagingService.java`
4. Register the service in `app/src/main/AndroidManifest.xml`:
   ```xml
   <service
       android:name=".services.MediCareMessagingService"
       android:exported="false">
       <intent-filter>
           <action android:name="com.google.firebase.MESSAGING_EVENT" />
       </intent-filter>
   </service>
   ```
5. Store the device token inside `users/{uid}.fcmToken` (never expose server keys in the Android app; send pushes from Firebase Cloud Functions / Admin SDK).
