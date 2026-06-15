package com.mediconnect.dto.request;

import com.mediconnect.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RegisterRequest {
    @Schema(example = "Aarav Sharma")
    @NotBlank(message = "Name is required")
    private String name;

    @Schema(example = "aarav@example.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @Schema(example = "password123", format = "password", minLength = 6)
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @Schema(example = "PATIENT", allowableValues = {"PATIENT", "DOCTOR"})
    @NotNull(message = "Role is required")
    private Role role;

    @Schema(example = "Cardiology", description = "Doctor registration only")
    private String specialty;
    @Schema(example = "Apollo Hospital", description = "Doctor registration only")
    private String hospital;
    @Schema(example = "+91 98765 43210")
    private String phone;
    private String bio;
    private Integer experience;
    private String consultationFee;
    private String education;
    @Schema(example = "1995-08-15", description = "Patient registration only")
    private String dateOfBirth;
    @Schema(example = "O+", description = "Patient registration only")
    private String bloodGroup;
    private String address;
    @Schema(example = "Male", description = "Patient registration only")
    private String gender;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getHospital() { return hospital; }
    public void setHospital(String hospital) { this.hospital = hospital; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public Integer getExperience() { return experience; }
    public void setExperience(Integer experience) { this.experience = experience; }
    public String getConsultationFee() { return consultationFee; }
    public void setConsultationFee(String consultationFee) { this.consultationFee = consultationFee; }
    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
}
