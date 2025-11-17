package com.mcafirst.findmyevent.models;

import java.util.Date;

public class Registration {
    private String id;
    private String eventId;
    private String userId;
    private Date registeredAt;
    private boolean checkedIn;
    private String ticketId;

    public Registration() {}

    public Registration(String eventId, String userId, Date registeredAt, String ticketId) {
        this.eventId = eventId;
        this.userId = userId;
        this.registeredAt = registeredAt;
        this.ticketId = ticketId;
        this.checkedIn = false;
    }

    // getters & setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public Date getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(Date registeredAt) { this.registeredAt = registeredAt; }
    public boolean isCheckedIn() { return checkedIn; }
    public void setCheckedIn(boolean checkedIn) { this.checkedIn = checkedIn; }
    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
}
