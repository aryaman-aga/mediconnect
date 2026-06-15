package com.mediconnect.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "notifications")
@CompoundIndex(name = "recipient_created_idx", def = "{'recipientUserId': 1, 'createdAt': -1}")
public class Notification {

    @Id
    private String id;
    private String recipientUserId;
    private NotificationType type;
    private String title;
    private String message;
    private String appointmentId;
    private boolean read;
    @CreatedDate
    private LocalDateTime createdAt;

    public Notification() {}

    public static Builder builder() { return new Builder(); }

    public String getId() { return id; }
    public String getRecipientUserId() { return recipientUserId; }
    public NotificationType getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getAppointmentId() { return appointmentId; }
    public boolean isRead() { return read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setRead(boolean read) { this.read = read; }

    public static class Builder {
        private final Notification notification = new Notification();

        public Builder recipientUserId(String value) { notification.recipientUserId = value; return this; }
        public Builder type(NotificationType value) { notification.type = value; return this; }
        public Builder title(String value) { notification.title = value; return this; }
        public Builder message(String value) { notification.message = value; return this; }
        public Builder appointmentId(String value) { notification.appointmentId = value; return this; }
        public Notification build() { return notification; }
    }
}
