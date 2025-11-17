package com.mcafirst.findmyevent.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.mcafirst.findmyevent.R;
import com.mcafirst.findmyevent.models.Event;

import java.text.DateFormat;
import java.util.Calendar;

public class CreateEventActivity extends AppCompatActivity {
    private EditText etTitle, etLocation, etDesc;
    private TextView tvDate, tvTime;
    private Button btnDatePicker, btnTimePicker, btnCreate;
    private Spinner spnCategory;
    private DatabaseReference dbRef;
    private Calendar selectedDateTime = Calendar.getInstance();
    private String eventId;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        etTitle = findViewById(R.id.etTitle);
        etLocation = findViewById(R.id.etLocation);
        etDesc = findViewById(R.id.etDesc);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        btnDatePicker = findViewById(R.id.btnDatePicker);
        btnTimePicker = findViewById(R.id.btnTimePicker);
        btnCreate = findViewById(R.id.btnCreate);
        spnCategory = findViewById(R.id.spnCategory);

        dbRef = FirebaseDatabase.getInstance().getReference();
        eventId = getIntent().getStringExtra("eventId");
        isEditMode = eventId != null;

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.event_categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategory.setAdapter(adapter);

        if (isEditMode) {
            btnCreate.setText("Update Event");
            loadEventData();
        } else {
            btnCreate.setText("Create Event");
            updateDateTimeDisplay();
        }

        btnDatePicker.setOnClickListener(v -> showDatePicker());
        btnTimePicker.setOnClickListener(v -> showTimePicker());
        btnCreate.setOnClickListener(v -> createOrUpdateEvent());
    }

    private void loadEventData() {
        dbRef.child("events").child(eventId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Event event = snapshot.getValue(Event.class);
                if (event != null) {
                    etTitle.setText(event.getTitle());
                    etDesc.setText(event.getDescription());
                    etLocation.setText(event.getLocation());
                    selectedDateTime.setTimeInMillis(event.getEventTimestamp());
                    updateDateTimeDisplay();

                    ArrayAdapter<String> adapter = (ArrayAdapter<String>) spnCategory.getAdapter();
                    int spinnerPosition = adapter.getPosition(event.getCategory());
                    spnCategory.setSelection(spinnerPosition);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CreateEventActivity.this, "Failed to load event data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    selectedDateTime.set(Calendar.YEAR, year);
                    selectedDateTime.set(Calendar.MONTH, month);
                    selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateTimeDisplay();
                },
                selectedDateTime.get(Calendar.YEAR),
                selectedDateTime.get(Calendar.MONTH),
                selectedDateTime.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minute) -> {
                    selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedDateTime.set(Calendar.MINUTE, minute);
                    updateDateTimeDisplay();
                },
                selectedDateTime.get(Calendar.HOUR_OF_DAY),
                selectedDateTime.get(Calendar.MINUTE),
                false);
        timePickerDialog.show();
    }

    private void updateDateTimeDisplay() {
        DateFormat dateFormat = DateFormat.getDateInstance(DateFormat.MEDIUM);
        DateFormat timeFormat = DateFormat.getTimeInstance(DateFormat.SHORT);
        tvDate.setText(dateFormat.format(selectedDateTime.getTime()));
        tvTime.setText(timeFormat.format(selectedDateTime.getTime()));
    }

    private void createOrUpdateEvent() {
        String title = etTitle.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String category = spnCategory.getSelectedItem().toString();

        if (title.isEmpty()) {
            Toast.makeText(this, "Title required", Toast.LENGTH_SHORT).show();
            return;
        }

        Event event = new Event();
        event.setTitle(title);
        event.setDescription(desc);
        event.setLocation(location);
        event.setEventTimestamp(selectedDateTime.getTimeInMillis());
        event.setOrganizerId(FirebaseAuth.getInstance().getCurrentUser().getUid());
        event.setCategory(category);

        if (isEditMode) {
            dbRef.child("events").child(eventId).setValue(event)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(CreateEventActivity.this, "Event updated", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(CreateEventActivity.this, "Failed to update: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        } else {
            String newEventId = dbRef.child("events").push().getKey();
            dbRef.child("events").child(newEventId).setValue(event)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(CreateEventActivity.this, "Event created", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(CreateEventActivity.this, "Failed to create: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }
}
