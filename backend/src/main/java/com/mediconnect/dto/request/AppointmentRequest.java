package com.mediconnect.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public class AppointmentRequest {
    @Schema(example = "665f6a1257dd4937d4f86142")
    @NotBlank(message = "Doctor ID is required")
    private String doctorId;
    @Schema(example = "2026-07-15", format = "date")
    @NotBlank(message = "Appointment date is required")
    private String appointmentDate;
    @Schema(example = "10:00 AM")
    @NotBlank(message = "Appointment time is required")
    private String appointmentTime;
    @Schema(example = "Routine cardiac consultation")
    @NotBlank(message = "Reason is required")
    private String reason;

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
    public String getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(String appointmentDate) { this.appointmentDate = appointmentDate; }
    public String getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(String appointmentTime) { this.appointmentTime = appointmentTime; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
