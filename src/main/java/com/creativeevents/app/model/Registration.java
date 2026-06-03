package com.creativeevents.app.model;

import java.time.LocalDateTime;

public class Registration {
    private Integer registrationId;
    private Integer userId;
    private Integer eventId;
    private String ticketCode;
    private String status; // CONFIRMED, CANCELLED, CHECKED_IN
    private LocalDateTime registrationDate;
    private LocalDateTime checkedInAt;
    private LocalDateTime createdAt;
    
    // Additional fields for display
    private String userName;
    private String userEmail;
    private String eventTitle;
    private String eventVenue;
    private LocalDateTime eventStartDatetime;

    // Constructors
    public Registration() {}

    public Registration(Integer userId, Integer eventId, String ticketCode) {
        this.userId = userId;
        this.eventId = eventId;
        this.ticketCode = ticketCode;
        this.status = "CONFIRMED";
    }

    // Getters and Setters
    public Integer getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(Integer registrationId) {
        this.registrationId = registrationId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getEventId() {
        return eventId;
    }

    public void setEventId(Integer eventId) {
        this.eventId = eventId;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }

    public LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }

    public void setCheckedInAt(LocalDateTime checkedInAt) {
        this.checkedInAt = checkedInAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public String getEventVenue() {
        return eventVenue;
    }

    public void setEventVenue(String eventVenue) {
        this.eventVenue = eventVenue;
    }

    public LocalDateTime getEventStartDatetime() {
        return eventStartDatetime;
    }

    public void setEventStartDatetime(LocalDateTime eventStartDatetime) {
        this.eventStartDatetime = eventStartDatetime;
    }

    // Helper methods
    public boolean isConfirmed() {
        return "CONFIRMED".equals(this.status);
    }

    public boolean isCheckedIn() {
        return "CHECKED_IN".equals(this.status);
    }

    public boolean isCancelled() {
        return "CANCELLED".equals(this.status);
    }

    @Override
    public String toString() {
        return "Registration{" +
                "registrationId=" + registrationId +
                ", ticketCode='" + ticketCode + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}