package com.medicare.hospital.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.medicare.hospital.R;
import com.medicare.hospital.models.Doctor;
import com.medicare.hospital.models.Feedback;
import com.medicare.hospital.models.User;
import com.medicare.hospital.repositories.MediCareRepository;

import java.util.ArrayList;
import java.util.List;

public class FeedbackActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        MediCareRepository repo = MediCareRepository.getInstance(this);
        List<Doctor> doctors = repo.getDoctors();
        List<String> names = new ArrayList<>();
        for (Doctor d : doctors) names.add(d.getFullName() + " (" + d.getDepartmentName() + ")");

        AutoCompleteTextView acDoctor = findViewById(R.id.acDoctor);
        acDoctor.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names));
        if (!names.isEmpty()) acDoctor.setText(names.get(0), false);

        RatingBar ratingBar = findViewById(R.id.ratingBar);
        TextInputEditText etComment = findViewById(R.id.etComment);

        findViewById(R.id.btnSubmit).setOnClickListener(v -> {
            String comment = String.valueOf(etComment.getText()).trim();
            if (comment.isEmpty()) {
                etComment.setError("Please enter a short comment");
                return;
            }
            String chosen = String.valueOf(acDoctor.getText());
            Doctor doc = doctors.isEmpty() ? null : doctors.get(0);
            for (int i = 0; i < names.size(); i++) {
                if (names.get(i).equals(chosen)) { doc = doctors.get(i); break; }
            }
            User u = repo.getSession().getCurrentUser();
            Feedback fb = new Feedback();
            fb.setPatientId(repo.getSession().getLinkedEntityId());
            fb.setPatientName(u != null ? u.getFullName() : "Patient");
            fb.setDoctorId(doc != null ? doc.getDoctorId() : "");
            fb.setDoctorName(doc != null ? doc.getFullName() : "MediCare Hospital");
            fb.setRating(ratingBar.getRating());
            fb.setComment(comment);
            repo.addFeedback(fb);
            Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
