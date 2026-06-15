package com.mediconnect.controller;

import com.mediconnect.dto.request.AppointmentRequest;
import com.mediconnect.dto.request.UpdateAppointmentStatusRequest;
import com.mediconnect.dto.response.ApiResponse;
import com.mediconnect.dto.response.AppointmentResponse;
import com.mediconnect.dto.response.PageResponse;
import com.mediconnect.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
@Tag(name = "Appointments", description = "Book, view, update, and cancel appointments")
@SecurityRequirement(name = "bearerAuth")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Book an appointment",
            description = "Patient-only. A doctor slot can have only one active appointment.")
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(@Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Appointment booked successfully", appointmentService.bookAppointment(request)));
    }

    @GetMapping("/patient")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "List the authenticated patient's appointments")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getPatientAppointments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(appointmentService.getPatientAppointments(page, size)));
    }

    @GetMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "List the authenticated doctor's appointments")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getDoctorAppointments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(appointmentService.getDoctorAppointments(page, size)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update an appointment status",
            description = "Doctors may update their appointments. Patients may only set their own appointment to CANCELLED.")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateStatus(
            @PathVariable String id, @Valid @RequestBody UpdateAppointmentStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Status updated", appointmentService.updateAppointmentStatus(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Cancel an appointment",
            description = "Patient-only. Marks the appointment as cancelled and releases the doctor's slot.")
    public ResponseEntity<ApiResponse<Void>> cancelAppointment(@PathVariable String id) {
        appointmentService.cancelAppointment(id);
        return ResponseEntity.ok(ApiResponse.ok("Appointment cancelled", null));
    }
}
