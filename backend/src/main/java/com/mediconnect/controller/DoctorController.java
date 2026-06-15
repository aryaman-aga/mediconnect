package com.mediconnect.controller;

import com.mediconnect.dto.request.UpdateDoctorRequest;
import com.mediconnect.dto.response.ApiResponse;
import com.mediconnect.dto.response.DoctorResponse;
import com.mediconnect.dto.response.PageResponse;
import com.mediconnect.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors")
@Tag(name = "Doctors", description = "Public doctor discovery and doctor profile management")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @GetMapping
    @Operation(summary = "List and search doctors",
            description = "Returns doctors ordered by rating. Search matches name, specialty, or hospital.")
    public ResponseEntity<ApiResponse<PageResponse<DoctorResponse>>> getAllDoctors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String specialty) {
        return ResponseEntity.ok(ApiResponse.ok(doctorService.getAllDoctors(page, size, search, specialty)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a doctor by ID")
    public ResponseEntity<ApiResponse<DoctorResponse>> getDoctorById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(doctorService.getDoctorById(id)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get the authenticated doctor's profile")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<DoctorResponse>> getCurrentDoctor() {
        return ResponseEntity.ok(ApiResponse.ok(doctorService.getCurrentDoctor()));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Update the authenticated doctor's profile")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<DoctorResponse>> updateCurrentDoctor(@RequestBody UpdateDoctorRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Profile updated", doctorService.updateCurrentDoctor(request)));
    }
}
