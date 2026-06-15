package com.mediconnect.dto.response;

import com.mediconnect.model.NotificationType;

import java.time.LocalDateTime;

public class NotificationResponse {
    private String id;
    private NotificationType type;
    private String title;
    private String message;
    private String appointmentId;
    private boolean read;
    private LocalDateTime createdAt;

    public NotificationResponse() {}

    public static Builder builder() { return new Builder(); }

    public String getId() { return id; }
    public NotificationType getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getAppointmentId() { return appointmentId; }
    public boolean isRead() { return read; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static class Builder {
        private final NotificationResponse response = new NotificationResponse();

        public Builder id(String value) { response.id = value; return this; }
        public Builder type(NotificationType value) { response.type = value; return this; }
        public Builder title(String value) { response.title = value; return this; }
        public Builder message(String value) { response.message = value; return this; }
        public Builder appointmentId(String value) { response.appointmentId = value; return this; }
        public Builder read(boolean value) { response.read = value; return this; }
        public Builder createdAt(LocalDateTime value) { response.createdAt = value; return this; }
        public NotificationResponse build() { return response; }
    }
}
