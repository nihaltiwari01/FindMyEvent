package com.mcafirst.findmyevent.models;

public class User {
    private String uid;
    private String name;
    private String email;
    private String photoUrl;
    private boolean isOrganizer;

    public User() {}

    public User(String uid, String name, String email, boolean isOrganizer) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.isOrganizer = isOrganizer;
    }

    public User(String name, String receivedEmailID, String role) {
    }

    // getters & setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public boolean isOrganizer() { return isOrganizer; }
    public void setOrganizer(boolean organizer) { isOrganizer = organizer; }
}
