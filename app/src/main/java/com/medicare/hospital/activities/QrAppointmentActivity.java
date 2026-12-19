package com.medicare.hospital.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.medicare.hospital.R;
import com.medicare.hospital.models.Appointment;
import com.medicare.hospital.repositories.MediCareRepository;
import com.medicare.hospital.utils.Constants;
import com.medicare.hospital.utils.DateUtils;
import com.medicare.hospital.utils.QrCodeGenerator;
import com.medicare.hospital.utils.UiHelper;

public class QrAppointmentActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_appointment);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        String apptId = getIntent().getStringExtra(Constants.EXTRA_APPOINTMENT_ID);
        Appointment a = MediCareRepository.getInstance(this).getAppointmentById(apptId);
        if (a == null) {
            finish();
            return;
        }

        String payload = a.getQrPayload() != null ? a.getQrPayload() : ("MEDICARE|" + a.getAppointmentId());
        Bitmap qr = QrCodeGenerator.generateQrBitmap(payload, 560);
        ((ImageView) findViewById(R.id.ivQr)).setImageBitmap(qr);
        ((TextView) findViewById(R.id.tvApptId)).setText(a.getAppointmentId());
        ((TextView) findViewById(R.id.tvQrDetails)).setText(
                a.getDoctorName() + " (" + a.getDepartmentName() + ")\n"
                        + "Patient: " + a.getPatientName() + "\n"
                        + DateUtils.formatIsoToDisplay(a.getDate()) + "  •  " + a.getTimeSlot()
        );
        UiHelper.styleStatusBadge(findViewById(R.id.tvQrStatus), a.getStatus());
    }
}
