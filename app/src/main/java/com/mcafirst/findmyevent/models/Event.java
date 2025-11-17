package com.mcafirst.findmyevent.models;

import java.util.HashMap;
import java.util.Map;

public class Event {

    private String id;
    private String title;
    private String description;
    private String location;
    private long eventTimestamp;
    private String category;
    private String organizerId;
    private String imageUrl;
    private long upvoteCount;
    private float totalRating;
    private int numRatings;
    private Map<String, Float> ratings = new HashMap<>();
    private Map<String, Boolean> registeredUsers = new HashMap<>();
    private Map<String, String> feedback = new HashMap<>();
    private Map<String, Boolean> upvotedUsers = new HashMap<>();

    public Event() {
        // Default constructor required for calls to DataSnapshot.getValue(Event.class)
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public long getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(long eventTimestamp) { this.eventTimestamp = eventTimestamp; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getOrganizerId() { return organizerId; }
    public void setOrganizerId(String organizerId) { this.organizerId = organizerId; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public long getUpvoteCount() { return upvoteCount; }
    public void setUpvoteCount(long upvoteCount) { this.upvoteCount = upvoteCount; }

    public float getTotalRating() { return totalRating; }
    public void setTotalRating(float totalRating) { this.totalRating = totalRating; }

    public int getNumRatings() { return numRatings; }
    public void setNumRatings(int numRatings) { this.numRatings = numRatings; }

    public Map<String, Float> getRatings() { return ratings; }
    public void setRatings(Map<String, Float> ratings) { this.ratings = ratings; }

    public Map<String, Boolean> getRegisteredUsers() { return registeredUsers; }
    public void setRegisteredUsers(Map<String, Boolean> registeredUsers) { this.registeredUsers = registeredUsers; }

    public Map<String, String> getFeedback() { return feedback; }
    public void setFeedback(Map<String, String> feedback) { this.feedback = feedback; }

    public Map<String, Boolean> getUpvotedUsers() { return upvotedUsers; }
    public void setUpvotedUsers(Map<String, Boolean> upvotedUsers) { this.upvotedUsers = upvotedUsers; }
}
