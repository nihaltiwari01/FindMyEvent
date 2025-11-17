package com.mcafirst.findmyevent.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.mcafirst.findmyevent.R;
import com.mcafirst.findmyevent.activities.CreateEventActivity;
import com.mcafirst.findmyevent.activities.EventDetailActivity;
import com.mcafirst.findmyevent.activities.LoginActivity;
import com.mcafirst.findmyevent.adapters.EventsAdapter;
import com.mcafirst.findmyevent.models.Event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HomeFragment extends Fragment implements EventsAdapter.OnEventClickListener {
    private RecyclerView recyclerView;
    private EventsAdapter adapter;
    private List<Event> events;
    private List<Event> allEvents;
    private DatabaseReference dbRef;
    private ChildEventListener childEventListener;
    private ProgressBar progressBar;
    private Toolbar toolbar;
    private SearchView searchView;
    private Spinner categorySpinner, sortSpinner;
    private Query eventsQuery;

    public HomeFragment() {}

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);
        recyclerView = v.findViewById(R.id.recyclerEvents);
        progressBar = v.findViewById(R.id.progress);
        toolbar = v.findViewById(R.id.toolbar);
        searchView = v.findViewById(R.id.searchView);
        categorySpinner = v.findViewById(R.id.categorySpinner);
        sortSpinner = v.findViewById(R.id.sortSpinner);

        events = new ArrayList<>();
        allEvents = new ArrayList<>();
        adapter = new EventsAdapter(events, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
        dbRef = FirebaseDatabase.getInstance().getReference("events");
        eventsQuery = dbRef.orderByChild("eventTimestamp");

        setupCategorySpinner();
        setupSortSpinner();
        setupSearchView();

        View fab = v.findViewById(R.id.fabCreate);
        fab.setVisibility(View.GONE);

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        Boolean isOrganizer = snapshot.child("organizer").getValue(Boolean.class);
                        if (isOrganizer != null && isOrganizer) {
                            fab.setVisibility(View.VISIBLE);
                            fab.setOnClickListener(view -> startActivity(new Intent(getContext(), CreateEventActivity.class)));
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        }
        return v;
    }

    @Override
    public void onStart() {
        super.onStart();
        attachDatabaseListener();
    }

    @Override
    public void onStop() {
        super.onStop();
        detachDatabaseListener();
    }

    private void attachDatabaseListener() {
        if (childEventListener == null) {
            allEvents.clear();
            events.clear();
            adapter.notifyDataSetChanged();
            progressBar.setVisibility(View.VISIBLE);

            childEventListener = new ChildEventListener() {
                @Override
                public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                    Event event = snapshot.getValue(Event.class);
                    if (event != null) {
                        event.setId(snapshot.getKey());
                        allEvents.add(event);
                        if (isAdded()) {
                            filterAndSortEvents();
                        }
                    }
                    progressBar.setVisibility(View.GONE);
                }

                @Override
                public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                    Event changedEvent = snapshot.getValue(Event.class);
                    if (changedEvent != null) {
                        String eventId = snapshot.getKey();
                        changedEvent.setId(eventId);
                        for (int i = 0; i < allEvents.size(); i++) {
                            if (allEvents.get(i).getId().equals(eventId)) {
                                allEvents.set(i, changedEvent);
                                break;
                            }
                        }
                        if (isAdded()) {
                            filterAndSortEvents();
                        }
                    }
                }

                @Override
                public void onChildRemoved(@NonNull DataSnapshot snapshot) {
                    String eventId = snapshot.getKey();
                    for (int i = 0; i < allEvents.size(); i++) {
                        if (allEvents.get(i).getId().equals(eventId)) {
                            allEvents.remove(i);
                            break;
                        }
                    }
                    if (isAdded()) {
                        filterAndSortEvents();
                    }
                }

                @Override
                public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    progressBar.setVisibility(View.GONE);
                }
            };
            eventsQuery.addChildEventListener(childEventListener);
        }
    }

    private void detachDatabaseListener() {
        if (childEventListener != null) {
            eventsQuery.removeEventListener(childEventListener);
            childEventListener = null;
        }
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterAndSortEvents();
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterAndSortEvents();
                return false;
            }
        });
    }

    private void setupCategorySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getContext(),
                R.array.event_categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterAndSortEvents();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSortSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getContext(),
                R.array.sort_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(adapter);
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterAndSortEvents();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ((AppCompatActivity) getActivity()).setSupportActionBar(toolbar);
    }

    private void filterAndSortEvents() {
        if (searchView == null || categorySpinner == null || sortSpinner == null || categorySpinner.getSelectedItem() == null || sortSpinner.getSelectedItem() == null) {
            return;
        }

        String query = searchView.getQuery().toString();
        String category = categorySpinner.getSelectedItem().toString();
        String sortOption = sortSpinner.getSelectedItem().toString();

        events.clear();
        for (Event event : allEvents) {
            boolean matchesCategory = category.equals("All") || (event.getCategory() != null && event.getCategory().equalsIgnoreCase(category));
            boolean matchesQuery = query.isEmpty() || (event.getTitle() != null && event.getTitle().toLowerCase().contains(query.toLowerCase()));

            if (matchesCategory && matchesQuery) {
                events.add(event);
            }
        }

        if (sortOption.equals("Sort by Upvotes")) {
            Collections.sort(events, (o1, o2) -> Long.compare(o2.getUpvoteCount(), o1.getUpvoteCount()));
        } else { // Sort by Date
            Collections.sort(events, (o1, o2) -> Long.compare(o1.getEventTimestamp(), o2.getEventTimestamp()));
        }

        if (isAdded()) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onEventClick(Event event) {
        Intent i = new Intent(getContext(), EventDetailActivity.class);
        i.putExtra("eventId", event.getId());
        startActivity(i);
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.main_menu, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
