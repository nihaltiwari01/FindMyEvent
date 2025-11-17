package com.mcafirst.findmyevent.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.mcafirst.findmyevent.R;

import java.util.HashMap;
import java.util.Map;

public class ReviewActivity extends AppCompatActivity {
    private EditText etReview, etRating;
    private Button btnSubmit;
    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);

        etReview = findViewById(R.id.etReview);
        etRating = findViewById(R.id.etRating);
        btnSubmit = findViewById(R.id.btnSubmit);
        dbRef = FirebaseDatabase.getInstance().getReference();

        String eventId = getIntent().getStringExtra("eventId");
        btnSubmit.setOnClickListener(v -> {
            String text = etReview.getText().toString().trim();
            int rating = 5;
            try {
                rating = Integer.parseInt(etRating.getText().toString());
            } catch (Exception ignored) {
            }

            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            DatabaseReference reviewRef = dbRef.child("events").child(eventId).child("reviews").push();

            Map<String, Object> rev = new HashMap<>();
            rev.put("userId", userId);
            rev.put("rating", rating);
            rev.put("text", text);
            rev.put("createdAt", ServerValue.TIMESTAMP);

            reviewRef.setValue(rev)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Review submitted", Toast.LENGTH_SHORT).show();
                        finish();
                    }).addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }
}
