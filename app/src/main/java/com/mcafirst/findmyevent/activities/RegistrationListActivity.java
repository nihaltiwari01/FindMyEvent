package com.mcafirst.findmyevent.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.mcafirst.findmyevent.R;
import com.mcafirst.findmyevent.adapters.RegistrationAdapter;
import com.mcafirst.findmyevent.models.Registration;

import java.util.ArrayList;
import java.util.List;

public class RegistrationListActivity extends AppCompatActivity {
    // For brevity, layout uses simple RecyclerView with id recyclerRegs
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration_list);

        String eventId = getIntent().getStringExtra("eventId");
        if (eventId == null) {
            Toast.makeText(this, "No event id", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        androidx.recyclerview.widget.RecyclerView rv = findViewById(R.id.recyclerRegs);
        rv.setLayoutManager(new LinearLayoutManager(this));
        List<Registration> regs = new ArrayList<>();
        RegistrationAdapter adapter = new RegistrationAdapter(regs);
        rv.setAdapter(adapter);

        DatabaseReference registrationsRef = FirebaseDatabase.getInstance().getReference("registrations");
        registrationsRef.orderByChild("eventId").equalTo(eventId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                regs.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Registration r = dataSnapshot.getValue(Registration.class);
                    if (r != null) {
                        r.setId(dataSnapshot.getKey());
                        regs.add(r);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(RegistrationListActivity.this, "Failed to load registrations", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
