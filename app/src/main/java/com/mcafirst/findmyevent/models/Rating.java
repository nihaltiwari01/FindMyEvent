package com.mcafirst.findmyevent.models;

public class Rating {
    private String eventId;
    private String userId;
    private float rating;
    private String feedback;

    public Rating() {
        // Default constructor required for calls to DataSnapshot.getValue(Rating.class)
    }

    public Rating(String eventId, String userId, float rating, String feedback) {
        this.eventId = eventId;
        this.userId = userId;
        this.rating = rating;
        this.feedback = feedback;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}
