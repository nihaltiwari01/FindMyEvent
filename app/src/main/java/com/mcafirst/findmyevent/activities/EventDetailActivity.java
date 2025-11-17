package com.mcafirst.findmyevent.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.mcafirst.findmyevent.R;
import com.mcafirst.findmyevent.adapters.FeedbackAdapter;
import com.mcafirst.findmyevent.models.Event;
import com.mcafirst.findmyevent.models.Feedback;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EventDetailActivity extends AppCompatActivity {

    private ImageView eventImage;
    private TextView eventTitle, eventDate, eventLocation, eventDescription, ratingInfo, noFeedbackText, upvoteCountText;
    private Button registerButton, remindMeButton;
    private RatingBar ratingBar;
    private Event event;
    private String eventId;
    private DatabaseReference eventRef;
    private FirebaseUser currentUser;
    private boolean isEventClosed;

    private View feedbackSection;
    private EditText feedbackEditText;
    private Button submitFeedbackButton;
    private RecyclerView feedbackRecyclerView;
    private FeedbackAdapter feedbackAdapter;
    private List<Feedback> feedbackList;

    private View upvoteSection;
    private TextView upvoteIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        eventId = getIntent().getStringExtra("eventId");
        if (eventId == null) {
            Toast.makeText(this, "Event ID is missing.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        eventRef = FirebaseDatabase.getInstance().getReference("events").child(eventId);

        initViews();
        fetchEventDetails();
    }

    private void initViews() {
        eventImage = findViewById(R.id.event_image);
        eventTitle = findViewById(R.id.event_title);
        eventDate = findViewById(R.id.event_date);
        eventLocation = findViewById(R.id.event_location);
        eventDescription = findViewById(R.id.event_description);
        registerButton = findViewById(R.id.register_button);
        remindMeButton = findViewById(R.id.remind_me_button);
        ratingBar = findViewById(R.id.rating_bar);
        ratingInfo = findViewById(R.id.rating_info);

        feedbackSection = findViewById(R.id.feedback_section);
        feedbackEditText = findViewById(R.id.feedback_edit_text);
        submitFeedbackButton = findViewById(R.id.submit_feedback_button);
        feedbackRecyclerView = findViewById(R.id.feedback_recycler_view);
        noFeedbackText = findViewById(R.id.no_feedback_text);

        feedbackList = new ArrayList<>();
        feedbackAdapter = new FeedbackAdapter(feedbackList);
        feedbackRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        feedbackRecyclerView.setAdapter(feedbackAdapter);

        upvoteSection = findViewById(R.id.upvote_section);
        upvoteIcon = findViewById(R.id.upvote_icon);
        upvoteCountText = findViewById(R.id.upvote_count_text);

        registerButton.setOnClickListener(v -> registerForEvent());
        submitFeedbackButton.setOnClickListener(v -> submitFeedback());
        upvoteIcon.setOnClickListener(v -> onUpvoteClicked());
    }

    private void fetchEventDetails() {
        eventRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    event = snapshot.getValue(Event.class);
                    if (event != null) {
                        event.setId(snapshot.getKey());
                        updateUI();
                    }
                } else {
                    Toast.makeText(EventDetailActivity.this, "Event not found.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EventDetailActivity.this, "Failed to load event.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        if (event == null) return;

        isEventClosed = event.getEventTimestamp() < System.currentTimeMillis();
        invalidateOptionsMenu();

        eventTitle.setText(event.getTitle());
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy 'at' h:mm a", Locale.getDefault());
        eventDate.setText(sdf.format(new Date(event.getEventTimestamp())));
        eventLocation.setText(event.getLocation());
        eventDescription.setText(event.getDescription());

        if (isEventClosed) {
            remindMeButton.setVisibility(View.GONE);
        } else {
            remindMeButton.setVisibility(View.VISIBLE);
        }

        if (event.getImageUrl() != null && !event.getImageUrl().isEmpty()) {
            Glide.with(this).load(event.getImageUrl()).into(eventImage);
        }

        updateRegistrationStatus();
        updateRatingSection();
        updateFeedbackSection();
        updateFeedbackList();
        updateUpvoteSection();
    }

    private void updateRegistrationStatus() {
        if (currentUser != null && event.getOrganizerId() != null && event.getOrganizerId().equals(currentUser.getUid())) {
            registerButton.setVisibility(View.GONE);
            return;
        }

        registerButton.setVisibility(View.VISIBLE);
        if (isEventClosed) {
            registerButton.setText("Event Closed");
            registerButton.setEnabled(false);
        } else {
            if (currentUser != null && event.getRegisteredUsers().containsKey(currentUser.getUid())) {
                registerButton.setText("View Ticket");
                registerButton.setEnabled(true);
            } else {
                registerButton.setText("Register");
                registerButton.setEnabled(true);
            }
        }
    }

    private void updateRatingSection() {
        if (isEventClosed) {
            findViewById(R.id.rating_section).setVisibility(View.VISIBLE);

            float averageRating = 0;
            if (event.getNumRatings() > 0) {
                averageRating = event.getTotalRating() / event.getNumRatings();
            }
            ratingInfo.setText(String.format(Locale.getDefault(), "(%.1f/5.0 from %d ratings)", averageRating, event.getNumRatings()));

            if (currentUser != null) {
                if (event.getRatings() != null && event.getRatings().containsKey(currentUser.getUid())) {
                    ratingBar.setRating(event.getRatings().get(currentUser.getUid()));
                    ratingBar.setIsIndicator(true);
                } else {
                    ratingBar.setIsIndicator(false);
                    ratingBar.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
                        if (fromUser) {
                            submitRating(rating);
                        }
                    });
                }
            } else {
                ratingBar.setRating(averageRating);
                ratingBar.setIsIndicator(true);
            }
        } else {
            findViewById(R.id.rating_section).setVisibility(View.GONE);
        }
    }

    private void updateFeedbackSection() {
        if (isEventClosed && currentUser != null && event.getRegisteredUsers().containsKey(currentUser.getUid())) {
            feedbackSection.setVisibility(View.VISIBLE);
        } else {
            feedbackSection.setVisibility(View.GONE);
        }
    }

    private void updateFeedbackList() {
        View feedbackListSection = findViewById(R.id.feedback_list_section);
        if (isEventClosed) {
            feedbackListSection.setVisibility(View.VISIBLE);
            DatabaseReference feedbackRef = eventRef.child("feedback");

            Query feedbackQuery = feedbackRef.limitToLast(5);

            feedbackQuery.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        feedbackList.clear();
                        List<String> userIds = new ArrayList<>();
                        Map<String, String> userIdToFeedbackMap = new HashMap<>();

                        for (DataSnapshot feedbackSnapshot : snapshot.getChildren()) {
                            String userId = feedbackSnapshot.getKey();
                            String feedbackText = feedbackSnapshot.getValue(String.class);
                            if (userId != null && feedbackText != null) {
                                userIds.add(userId);
                                userIdToFeedbackMap.put(userId, feedbackText);
                            }
                        }

                        if (userIds.isEmpty()) {
                            showNoFeedback();
                            return;
                        }

                        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
                        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot usersSnapshot) {
                                Map<String, String> userIdToNameMap = new HashMap<>();
                                for (String userId : userIds) {
                                    if (usersSnapshot.hasChild(userId)) {
                                        String name = usersSnapshot.child(userId).child("name").getValue(String.class);
                                        userIdToNameMap.put(userId, name != null ? name : "Anonymous");
                                    } else {
                                        userIdToNameMap.put(userId, "Anonymous");
                                    }
                                }

                                for (String userId : userIds) {
                                    String userName = userIdToNameMap.get(userId);
                                    String feedbackText = userIdToFeedbackMap.get(userId);
                                    feedbackList.add(new Feedback(userName, feedbackText));
                                }

                                Collections.reverse(feedbackList);

                                feedbackAdapter.notifyDataSetChanged();

                                if (feedbackList.isEmpty()) {
                                    showNoFeedback();
                                } else {
                                    showFeedbackList();
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                showNoFeedback();
                            }
                        });

                    } else {
                        showNoFeedback();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    showNoFeedback();
                }
            });
        } else {
            feedbackListSection.setVisibility(View.GONE);
        }
    }

    private void showNoFeedback() {
        noFeedbackText.setVisibility(View.VISIBLE);
        feedbackRecyclerView.setVisibility(View.GONE);
    }

    private void showFeedbackList() {
        noFeedbackText.setVisibility(View.GONE);
        feedbackRecyclerView.setVisibility(View.VISIBLE);
    }

    private void submitRating(float rating) {
        if (currentUser == null) return;

        float newTotalRating = event.getTotalRating() + rating;
        int newNumRatings = event.getNumRatings() + 1;

        eventRef.child("totalRating").setValue(newTotalRating);
        eventRef.child("numRatings").setValue(newNumRatings);
        eventRef.child("ratings").child(currentUser.getUid()).setValue(rating).addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Rating submitted!", Toast.LENGTH_SHORT).show();
            ratingBar.setIsIndicator(true);
        });
    }

    private void submitFeedback() {
        if (currentUser == null) return;

        String feedbackText = feedbackEditText.getText().toString().trim();
        if (feedbackText.isEmpty()) {
            Toast.makeText(this, "Please enter your feedback", Toast.LENGTH_SHORT).show();
            return;
        }

        eventRef.child("feedback").child(currentUser.getUid()).setValue(feedbackText)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Feedback submitted!", Toast.LENGTH_SHORT).show();
                    feedbackEditText.setText("");
                    updateFeedbackList();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to submit feedback", Toast.LENGTH_SHORT).show());
    }

    private void registerForEvent() {
        if (currentUser == null) return;

        if (registerButton.getText().toString().equals("View Ticket")) {
            showTicketDialog();
            return;
        }

        eventRef.child("registeredUsers").child(currentUser.getUid()).setValue(true)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Registered successfully!", Toast.LENGTH_SHORT).show();
                    updateRegistrationStatus();
                    showTicketDialog();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Registration failed.", Toast.LENGTH_SHORT).show());
    }

    private void showTicketDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_ticket, null);
        builder.setView(dialogView);

        ImageView qrCodeImageView = dialogView.findViewById(R.id.qr_code_image);
        TextView ticketEventTitle = dialogView.findViewById(R.id.ticket_event_title);
        TextView ticketEventDate = dialogView.findViewById(R.id.ticket_event_date);
        TextView ticketEventLocation = dialogView.findViewById(R.id.ticket_event_location);

        ticketEventTitle.setText(event.getTitle());
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy 'at' h:mm a", Locale.getDefault());
        ticketEventDate.setText(sdf.format(new Date(event.getEventTimestamp())));
        ticketEventLocation.setText(event.getLocation());

        try {
            JSONObject qrCodeData = new JSONObject();
            qrCodeData.put("eventId", eventId);
            qrCodeData.put("userId", currentUser.getUid());

            MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
            BitMatrix bitMatrix = multiFormatWriter.encode(qrCodeData.toString(), BarcodeFormat.QR_CODE, 600, 600);
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);
            qrCodeImageView.setImageBitmap(bitmap);

        } catch (WriterException | JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Could not generate ticket.", Toast.LENGTH_SHORT).show();
        }

        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void updateUpvoteSection() {
        if (isEventClosed) {
            upvoteSection.setVisibility(View.GONE);
        } else {
            upvoteSection.setVisibility(View.VISIBLE);
            upvoteCountText.setText(String.valueOf(event.getUpvoteCount()));

            if (currentUser != null && event.getUpvotedUsers().containsKey(currentUser.getUid())) {
                upvoteIcon.setAlpha(1.0f);
            } else {
                upvoteIcon.setAlpha(0.5f);
            }
        }
    }

    private void onUpvoteClicked() {
        if (currentUser == null) return;

        eventRef.runTransaction(new com.google.firebase.database.Transaction.Handler() {
            @NonNull
            @Override
            public com.google.firebase.database.Transaction.Result doTransaction(@NonNull com.google.firebase.database.MutableData mutableData) {
                Event e = mutableData.getValue(Event.class);
                if (e == null) {
                    return com.google.firebase.database.Transaction.success(mutableData);
                }

                if (e.getUpvotedUsers().containsKey(currentUser.getUid())) {
                    e.setUpvoteCount(e.getUpvoteCount() - 1);
                    e.getUpvotedUsers().remove(currentUser.getUid());
                } else {
                    e.setUpvoteCount(e.getUpvoteCount() + 1);
                    e.getUpvotedUsers().put(currentUser.getUid(), true);
                }

                mutableData.setValue(e);
                return com.google.firebase.database.Transaction.success(mutableData);
            }

            @Override
            public void onComplete(@androidx.annotation.Nullable DatabaseError error, boolean committed, @androidx.annotation.Nullable DataSnapshot currentData) {
                // Transaction completed
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.event_detail_menu, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        if (event != null && currentUser != null && event.getOrganizerId() != null && event.getOrganizerId().equals(currentUser.getUid())) {
            menu.findItem(R.id.action_delete).setVisible(true);
            if (!isEventClosed) {
                menu.findItem(R.id.action_edit).setVisible(true);
            } else {
                menu.findItem(R.id.action_edit).setVisible(false);
            }
        } else {
            menu.findItem(R.id.action_edit).setVisible(false);
            menu.findItem(R.id.action_delete).setVisible(false);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == android.R.id.home) {
            finish();
            return true;
        } else if (itemId == R.id.action_edit) {
            editEvent();
            return true;
        } else if (itemId == R.id.action_delete) {
            confirmDeleteEvent();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void editEvent() {
        Intent intent = new Intent(this, CreateEventActivity.class);
        intent.putExtra("eventId", eventId);
        startActivity(intent);
    }

    private void confirmDeleteEvent() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Event")
                .setMessage("Are you sure you want to delete this event?")
                .setPositiveButton("Delete", (dialog, which) -> deleteEvent())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteEvent() {
        eventRef.removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Event deleted successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to delete event", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
