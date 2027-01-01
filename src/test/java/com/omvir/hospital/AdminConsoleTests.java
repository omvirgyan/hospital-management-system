package com.omvir.hospital;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class AdminConsoleTests {
    @Autowired MockMvc mvc;
    private long id(String content) {
        Matcher matcher = Pattern.compile("\\\"id\\\"\\s*:\\s*(\\d+)").matcher(content);
        assertThat(matcher.find()).isTrue();
        return Long.parseLong(matcher.group(1));
    }
    private String field(String content, String name) {
        Matcher matcher = Pattern.compile("\\\"" + name + "\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(content);
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }
    private long number(String content, String name) {
        Matcher matcher = Pattern.compile("\\\"" + name + "\\\"\\s*:\\s*(\\d+)").matcher(content);
        assertThat(matcher.find()).isTrue();
        return Long.parseLong(matcher.group(1));
    }
    private String token(String email, String password) throws Exception {
        String content = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return field(content, "accessToken");
    }

    @Test void suspendedDoctorRemainsVisibleToAdminAndCanBeReactivatedWithAuditTrail() throws Exception {
        String admin = token("admin@example.test", "VeryStrongAdmin123!");
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String application = mvc.perform(post("/api/v1/doctor-applications").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Admin\",\"lastName\":\"Test\",\"email\":\"test-" + suffix + "@example.test\",\"specialization\":\"Cardiology\",\"licenseNumber\":\"LIC-" + suffix + "\",\"password\":\"Password123!\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long applicationId = id(application);
        mvc.perform(get("/api/v1/doctor-applications/" + applicationId).header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Admin"));
        String approved = mvc.perform(patch("/api/v1/doctor-applications/" + applicationId + "/approve")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long doctorId = id(approved);

        mvc.perform(patch("/api/v1/doctors/" + doctorId + "/status").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SUSPENDED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("SUSPENDED"));
        mvc.perform(get("/api/v1/doctors/" + doctorId)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/admin/doctors").param("status", "SUSPENDED").param("search", "Admin Test")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value((int) doctorId))
                .andExpect(jsonPath("$.content[0].status").value("SUSPENDED"));
        mvc.perform(get("/api/v1/admin/doctors/" + doctorId).header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("test-" + suffix + "@example.test"));
        mvc.perform(get("/api/v1/admin/doctors")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/admin/audit-logs?search=DOCTOR_STATUS:" + doctorId)
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].action").value("CHANGE_DOCTOR_STATUS:" + doctorId + ":SUSPENDED"));

        mvc.perform(patch("/api/v1/doctors/" + doctorId + "/status").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ACTIVE"));
        mvc.perform(get("/api/v1/doctors/" + doctorId)).andExpect(status().isOk());
        String audit = mvc.perform(get("/api/v1/admin/audit-logs?search=DOCTOR_STATUS:" + doctorId)
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(audit).contains("CHANGE_DOCTOR_STATUS:" + doctorId + ":SUSPENDED",
                "CHANGE_DOCTOR_STATUS:" + doctorId + ":ACTIVE");

        String doctor = token("test-" + suffix + "@example.test", "Password123!");
        LocalDate slot = LocalDate.now().plusDays(7);
        String published = mvc.perform(post("/api/v1/doctors/" + doctorId + "/availability").header("Authorization", "Bearer " + doctor)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"dayOfWeek\":" + slot.getDayOfWeek().getValue() + ",\"startTime\":\"09:00\",\"endTime\":\"17:00\",\"slotDurationMinutes\":30}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long availabilityId = id(published);
        String patientEmail = "patient-" + suffix + "@example.test";
        String patientTokens = mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Appointment\",\"lastName\":\"Test\",\"dateOfBirth\":\"1990-01-01\",\"email\":\"" + patientEmail + "\",\"password\":\"PatientPass123!\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String patientMe = mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + field(patientTokens, "accessToken")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long patientId = number(patientMe, "profileId");
        String booked = mvc.perform(post("/api/v1/appointments/admin").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"patientId\":" + patientId + ",\"doctorId\":" + doctorId + ",\"date\":\"" + slot + "\",\"startTime\":\"09:00\",\"reason\":\"Follow-up\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.patientName").value("Appointment Test"))
                .andReturn().getResponse().getContentAsString();
        long appointmentId = id(booked);
        mvc.perform(get("/api/v1/appointments/admin").header("Authorization", "Bearer " + admin)
                        .param("search", "Appointment Test").param("status", "BOOKED"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value((int) appointmentId));
        mvc.perform(get("/api/v1/appointments/schedule").header("Authorization", "Bearer " + doctor)
                        .param("from", slot.toString()).param("to", slot.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value((int) appointmentId));
        mvc.perform(put("/api/v1/doctors/" + doctorId + "/availability/" + availabilityId)
                        .header("Authorization", "Bearer " + doctor).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dayOfWeek\":" + slot.getDayOfWeek().getValue() + ",\"startTime\":\"10:00\",\"endTime\":\"17:00\",\"slotDurationMinutes\":30}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.startTime").value("10:00:00"));
        mvc.perform(delete("/api/v1/doctors/" + doctorId + "/availability/" + availabilityId)
                        .header("Authorization", "Bearer " + doctor))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/doctors/" + doctorId + "/availability"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(0)));
        mvc.perform(get("/api/v1/appointments/schedule").header("Authorization", "Bearer " + doctor)
                        .param("from", slot.toString()).param("to", slot.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value((int) appointmentId));
        mvc.perform(patch("/api/v1/appointments/" + appointmentId + "/cancel").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test void passwordChangeRequiresCurrentPasswordAndRevokesExistingSession() throws Exception {
        String email = "password-test-" + UUID.randomUUID().toString().substring(0, 8) + "@example.test";
        String registered = mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Password\",\"lastName\":\"Test\",\"dateOfBirth\":\"1990-01-01\",\"email\":\"" + email + "\",\"password\":\"OriginalPass123!\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String oldToken = field(registered, "accessToken");
        mvc.perform(post("/api/v1/auth/change-password").header("Authorization", "Bearer " + oldToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"currentPassword\":\"wrong\",\"newPassword\":\"ReplacementPass123!\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/change-password").header("Authorization", "Bearer " + oldToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"currentPassword\":\"OriginalPass123!\",\"newPassword\":\"ReplacementPass123!\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + oldToken))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"OriginalPass123!\"}"))
                .andExpect(status().isUnauthorized());
        token(email, "ReplacementPass123!");
    }
}
