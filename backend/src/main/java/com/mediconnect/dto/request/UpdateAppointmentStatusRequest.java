package com.mediconnect.dto.request;

import com.mediconnect.model.AppointmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public class UpdateAppointmentStatusRequest {
    @Schema(example = "CONFIRMED",
            allowableValues = {"PENDING", "CONFIRMED", "CANCELLED", "COMPLETED"})
    @NotNull(message = "Status is required")
    private AppointmentStatus status;
    @Schema(example = "Please arrive 10 minutes early")
    private String notes;

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
