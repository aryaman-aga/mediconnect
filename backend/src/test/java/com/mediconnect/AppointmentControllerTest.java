package com.mediconnect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediconnect.dto.request.AppointmentRequest;
import com.mediconnect.dto.request.RegisterRequest;
import com.mediconnect.model.Appointment;
import com.mediconnect.model.Role;
import com.mediconnect.repository.AppointmentRepository;
import com.mediconnect.repository.DoctorRepository;
import com.mediconnect.repository.NotificationRepository;
import com.mediconnect.repository.PatientRepository;
import com.mediconnect.repository.UserRepository;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.PartialIndexFilter;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    private String patientToken;
    private String doctorToken;
    private String doctorId;

    @BeforeEach
    void setUp() throws Exception {
        appointmentRepository.deleteAll();
        notificationRepository.deleteAll();
        doctorRepository.deleteAll();
        patientRepository.deleteAll();
        userRepository.deleteAll();
        mongoTemplate.indexOps(Appointment.class).ensureIndex(
                new Index()
                        .on("doctorId", Sort.Direction.ASC)
                        .on("appointmentDate", Sort.Direction.ASC)
                        .on("appointmentTime", Sort.Direction.ASC)
                        .named("unique_active_doctor_slot_idx")
                        .unique()
                        .partial(PartialIndexFilter.of(Document.parse(
                                "{'status': {'$in': ['PENDING', 'CONFIRMED', 'COMPLETED']}}"
                        )))
        );

        RegisterRequest doctorReq = new RegisterRequest();
        doctorReq.setName("Dr. Appointment");
        doctorReq.setEmail("appt.doctor@test.com");
        doctorReq.setPassword("password123");
        doctorReq.setRole(Role.DOCTOR);
        doctorReq.setSpecialty("General");

        MvcResult doctorResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(doctorReq)))
                .andReturn();

        doctorId = objectMapper.readTree(doctorResult.getResponse().getContentAsString())
                .path("data").path("profileId").asText();
        doctorToken = objectMapper.readTree(doctorResult.getResponse().getContentAsString())
                .path("data").path("token").asText();

        RegisterRequest patientReq = new RegisterRequest();
        patientReq.setName("Test Patient");
        patientReq.setEmail("appt.patient@test.com");
        patientReq.setPassword("password123");
        patientReq.setRole(Role.PATIENT);

        MvcResult patientResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patientReq)))
                .andReturn();

        patientToken = objectMapper.readTree(patientResult.getResponse().getContentAsString())
                .path("data").path("token").asText();
    }

    @Test
    void book_appointment_returns_201() throws Exception {
        AppointmentRequest req = new AppointmentRequest();
        req.setDoctorId(doctorId);
        req.setAppointmentDate("2025-12-15");
        req.setAppointmentTime("10:00 AM");
        req.setReason("General checkup");

        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.reason").value("General checkup"));
    }

    @Test
    void book_appointment_duplicate_slot_returns_400() throws Exception {
        AppointmentRequest req = new AppointmentRequest();
        req.setDoctorId(doctorId);
        req.setAppointmentDate("2025-12-16");
        req.setAppointmentTime("09:00 AM");
        req.setReason("First booking");

        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());

        AppointmentRequest dup = new AppointmentRequest();
        dup.setDoctorId(doctorId);
        dup.setAppointmentDate("2025-12-16");
        dup.setAppointmentTime("09:00 AM");
        dup.setReason("Duplicate booking");

        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dup)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void concurrent_booking_allows_only_one_appointment_per_slot() throws Exception {
        AppointmentRequest req = new AppointmentRequest();
        req.setDoctorId(doctorId);
        req.setAppointmentDate("2025-12-17");
        req.setAppointmentTime("10:30 AM");
        req.setReason("Concurrent booking");
        String requestBody = objectMapper.writeValueAsString(req);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            List<Future<Integer>> results = List.of(
                    executor.submit(() -> performConcurrentBooking(requestBody, ready, start)),
                    executor.submit(() -> performConcurrentBooking(requestBody, ready, start))
            );

            ready.await();
            start.countDown();

            List<Integer> statuses = List.of(results.get(0).get(), results.get(1).get());
            assertEquals(1, statuses.stream().filter(status -> status == 201).count());
            assertEquals(1, statuses.stream().filter(status -> status == 400).count());
            assertEquals(1, appointmentRepository.count());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void booking_notifies_doctor_and_confirmation_notifies_patient() throws Exception {
        AppointmentRequest req = new AppointmentRequest();
        req.setDoctorId(doctorId);
        req.setAppointmentDate("2025-12-18");
        req.setAppointmentTime("11:00 AM");
        req.setReason("Notification test");

        MvcResult bookingResult = mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        String appointmentId = objectMapper.readTree(bookingResult.getResponse().getContentAsString())
                .path("data").path("id").asText();

        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].type").value("APPOINTMENT_REQUESTED"))
                .andExpect(jsonPath("$.data.content[0].appointmentId").value(appointmentId))
                .andExpect(jsonPath("$.data.content[0].read").value(false));

        mockMvc.perform(patch("/api/appointments/{id}/status", appointmentId)
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CONFIRMED\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].type").value("APPOINTMENT_CONFIRMED"))
                .andExpect(jsonPath("$.data.content[0].appointmentId").value(appointmentId))
                .andExpect(jsonPath("$.data.content[0].read").value(false));
    }

    @Test
    void get_patient_appointments_requires_auth() throws Exception {
        mockMvc.perform(get("/api/appointments/patient"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void get_patient_appointments_returns_list() throws Exception {
        mockMvc.perform(get("/api/appointments/patient")
                        .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray());
    }

    private int performConcurrentBooking(
            String requestBody, CountDownLatch ready, CountDownLatch start) throws Exception {
        ready.countDown();
        start.await();
        return mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andReturn()
                .getResponse()
                .getStatus();
    }
}
