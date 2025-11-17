package com.mcafirst.findmyevent.models;

public class Feedback {
    private String userName;
    private String feedbackText;

    public Feedback() {
        // Default constructor required for calls to DataSnapshot.getValue(Feedback.class)
    }

    public Feedback(String userName, String feedbackText) {
        this.userName = userName;
        this.feedbackText = feedbackText;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getFeedbackText() {
        return feedbackText;
    }

    public void setFeedbackText(String feedbackText) {
        this.feedbackText = feedbackText;
    }
}
