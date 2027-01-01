package com.omvir.hospital;

import com.omvir.hospital.auth.repository.UserRepository;
import com.omvir.hospital.appointment.repository.AppointmentRepository;
import com.omvir.hospital.doctor.repository.DoctorRepository;
import com.omvir.hospital.doctor.enums.DoctorApplicationStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.*;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest @AutoConfigureMockMvc
class HospitalFlowTests {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired DoctorRepository applications;
    @Autowired AppointmentRepository appointmentRepository;

    private String post(String url, String body, String token, int expected) throws Exception {
        var request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(url).contentType(MediaType.APPLICATION_JSON).content(body);
        if (token != null) request.header("Authorization", "Bearer " + token);
        var response = mvc.perform(request).andExpect(status().is(expected)).andReturn().getResponse();
        return response.getContentAsString();
    }
    private String patch(String url, String body, String token, int expected) throws Exception {
        return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(url).header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expected)).andReturn().getResponse().getContentAsString();
    }
    private String field(String json, String key) {
        Matcher m = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(json);
        assertThat(m.find()).as(json).isTrue(); return m.group(1);
    }
    private Long id(String json) {
        Matcher m = Pattern.compile("\\\"id\\\"\\s*:\\s*(\\d+)").matcher(json);
        assertThat(m.find()).as(json).isTrue(); return Long.valueOf(m.group(1));
    }

    private void mappedWorkflows(Long patientId, Long doctorId, Long consultationId,
                                 String patientToken, String doctorToken, String adminToken) throws Exception {
        mvc.perform(put("/api/v1/doctors/" + doctorId).header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"phone\":\"9876543210\",\"bio\":\"Cardiology specialist\",\"consultationFee\":550}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.consultationFee").value(550));
        mvc.perform(put("/api/v1/doctors/" + doctorId).header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"phone\":\"9876543211\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.consultationFee").value(550));

        mvc.perform(put("/api/v1/patients/" + patientId).header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"firstName":"Updated","lastName":"Patient","dateOfBirth":"1990-01-01","gender":"Female",
                                 "bloodGroup":"O+","phone":"1234567890","addressLine":"Main Road",
                                 "emergencyContactName":"Family","emergencyContactPhone":"1122334455"}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.patientNumber").isNotEmpty());
        mvc.perform(get("/api/v1/patients/" + patientId).header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Updated"))
                .andExpect(jsonPath("$.emergencyContactName").value("Family"));

        String prescription = post("/api/v1/prescriptions", """
                {"consultationId":%d,"instructions":"After food","items":[{"medicineName":"Medicine A",
                 "dosage":"10mg","frequency":"Daily","route":"Oral","duration":"5 days","quantity":"5","instructions":"At night"}]}
                """.formatted(consultationId), doctorToken, 201);
        assertThat(prescription).contains("Medicine A", "10mg", "At night");
        mvc.perform(get("/api/v1/patients/" + patientId + "/prescriptions").header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].patientId").value(patientId.intValue()))
                .andExpect(jsonPath("$[0].consultationId").value(consultationId.intValue()))
                .andExpect(jsonPath("$[0].items[0].quantity").value("5"));
        Long orderId = id(post("/api/v1/test-orders", "{\"consultationId\":" + consultationId + ",\"testName\":\"CBC\",\"reason\":\"Routine check\",\"priority\":\"ROUTINE\"}", doctorToken, 201));
        post("/api/v1/test-results", "{\"testOrderId\":" + orderId + ",\"result\":\"12\",\"unit\":\"g/dL\",\"referenceRange\":\"11-15\",\"remarks\":\"Normal\"}", doctorToken, 201);
        mvc.perform(get("/api/v1/patients/" + patientId + "/test-results").header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].testOrderId").value(orderId.intValue()))
                .andExpect(jsonPath("$[0].unit").value("g/dL"));

        String patientPath = "/api/v1/patients/" + patientId;
        post(patientPath + "/conditions", "{\"conditionName\":\"Hypertension\",\"description\":\"Follow up\",\"status\":\"CHRONIC\",\"notes\":\"Monitor\"}", doctorToken, 201);
        post(patientPath + "/allergies", "{\"allergen\":\"Peanut\",\"reaction\":\"Rash\",\"severity\":\"MILD\",\"notes\":\"Avoid\"}", doctorToken, 201);
        post(patientPath + "/medical-history", "{\"type\":\"Surgery\",\"description\":\"Appendectomy\",\"eventDate\":\"2020-01-01\",\"hospitalName\":\"City Hospital\",\"notes\":\"Recovered\"}", doctorToken, 201);
        post(patientPath + "/vaccinations", "{\"vaccineName\":\"Tetanus\",\"dose\":\"Booster\",\"administeredDate\":\"2025-01-01\",\"nextDueDate\":\"2030-01-01\",\"notes\":\"Complete\"}", doctorToken, 201);
        for (String[] check : new String[][]{{"conditions", "conditionName", "Hypertension"}, {"allergies", "allergen", "Peanut"},
                {"medical-history", "hospitalName", "City Hospital"}, {"vaccinations", "dose", "Booster"}}) {
            mvc.perform(get(patientPath + "/" + check[0]).header("Authorization", "Bearer " + patientToken))
                    .andExpect(status().isOk()).andExpect(jsonPath("$[0]." + check[1]).value(check[2]));
        }

        mvc.perform(put("/api/v1/hospital").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"City Hospital\",\"registrationNumber\":\"REG-1\",\"contactEmail\":\"office@example.test\",\"city\":\"Delhi\",\"country\":\"India\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/hospital").header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.registrationNumber").value("REG-1"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test void authApprovalBookingAndClinicalAuthorization() throws Exception {
        String patient = post("/api/v1/auth/register", """
                {"firstName":"Pat","lastName":"One","dateOfBirth":"1990-01-01","email":"pat@example.test","password":"Password123!"}
                """, null, 201);
        String patientToken = field(patient, "accessToken");
        assertThat(users.findByEmail("pat@example.test").orElseThrow().getPassword()).startsWith("$2");
        post("/api/v1/auth/login", "{\"email\":\"pat@example.test\",\"password\":\"wrong\"}", null, 401);
        String refresh = field(patient, "refreshToken");
        post("/api/v1/auth/refresh", "{\"refreshToken\":\"" + refresh + "\"}", null, 200);
        post("/api/v1/auth/refresh", "{\"refreshToken\":\"" + refresh + "\"}", null, 401);

        String application = post("/api/v1/doctor-applications", """
                {"firstName":"Doc","lastName":"One","email":"doc@example.test","specialization":"Cardiology","qualification":"MD","licenseNumber":"LIC-ONE","password":"Password123!"}
                """, null, 201);
        Long applicationId = id(application);
        post("/api/v1/auth/login", "{\"email\":\"doc@example.test\",\"password\":\"Password123!\"}", null, 401);
        String adminToken = field(post("/api/v1/auth/login", "{\"email\":\"admin@example.test\",\"password\":\"VeryStrongAdmin123!\"}", null, 200), "accessToken");
        String doctor = patch("/api/v1/doctor-applications/" + applicationId + "/approve", "{}", adminToken, 200);
        Long doctorId = id(doctor);
        String doctorToken = field(post("/api/v1/auth/login", "{\"email\":\"doc@example.test\",\"password\":\"Password123!\"}", null, 200), "accessToken");
        assertThat(applications.findById(applicationId).orElseThrow().getStatus()).isEqualTo(DoctorApplicationStatus.ACTIVE);
        LocalDate date = LocalDate.now().plusDays(2);
        post("/api/v1/doctors/" + doctorId + "/availability", "{\"dayOfWeek\":" + date.getDayOfWeek().getValue() + ",\"startTime\":\"14:00\",\"endTime\":\"16:00\",\"slotDurationMinutes\":30}", doctorToken, 200);
        String overlapping = post("/api/v1/doctors/" + doctorId + "/availability", "{\"dayOfWeek\":" + date.getDayOfWeek().getValue() + ",\"startTime\":\"15:00\",\"endTime\":\"17:00\",\"slotDurationMinutes\":30}", doctorToken, 409);
        assertThat(overlapping).contains("AVAILABILITY_OVERLAP");
        String booked = post("/api/v1/appointments", "{\"doctorId\":" + doctorId + ",\"date\":\"" + date + "\",\"startTime\":\"14:00\"}", patientToken, 201);
        assertThat(booked).contains("BOOKED");
        Long leaveId = id(post("/api/v1/doctors/" + doctorId + "/leaves", "{\"startDate\":\"" + date + "\",\"endDate\":\"" + date + "\",\"reason\":\"Personal\"}", doctorToken, 200));
        String blockedLeave = patch("/api/v1/doctors/leaves/" + leaveId + "/approve", "{}", adminToken, 409);
        assertThat(blockedLeave).contains("APPOINTMENTS_EXIST");
        String conflict = post("/api/v1/appointments", "{\"doctorId\":" + doctorId + ",\"date\":\"" + date + "\",\"startTime\":\"14:00\"}", patientToken, 409);
        assertThat(conflict).contains("SLOT_ALREADY_BOOKED");
        String secondSlot = "{\"doctorId\":" + doctorId + ",\"date\":\"" + date + "\",\"startTime\":\"14:30\"}";
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch gate = new CountDownLatch(1);
        try {
            Callable<Integer> booking = () -> {
                gate.await();
                return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/v1/appointments")
                        .header("Authorization", "Bearer " + patientToken).contentType(MediaType.APPLICATION_JSON).content(secondSlot))
                        .andReturn().getResponse().getStatus();
            };
            Future<Integer> first = pool.submit(booking);
            Future<Integer> second = pool.submit(booking);
            gate.countDown();
            assertThat(Set.of(first.get(), second.get())).containsExactlyInAnyOrder(201, 409);
        } finally { pool.shutdownNow(); }
        Long appointmentId = id(booked);
        mvc.perform(get("/api/v1/appointments/" + appointmentId)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/appointments/" + appointmentId)
                        .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(appointmentId.intValue()));
        mvc.perform(get("/api/v1/appointments")
                        .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(appointmentId.intValue()));
        String consultation = post("/api/v1/consultations", "{\"appointmentId\":" + appointmentId + ",\"symptoms\":\"Pain\"}", doctorToken, 201);
        Long consultationId = id(consultation);
        assertThat(consultation).contains("\"startedAt\":null");
        String earlyStart = post("/api/v1/consultations/" + consultationId + "/start", "{}", doctorToken, 409);
        assertThat(earlyStart).contains("TOO_EARLY");
        post("/api/v1/diagnoses", "{\"consultationId\":" + consultationId + ",\"conditionName\":\"Test\"}", doctorToken, 201);
        Long patientId = Long.valueOf(Pattern.compile("\\\"patientId\\\"\\s*:\\s*(\\d+)").matcher(booked).results().findFirst().orElseThrow().group(1));
        mappedWorkflows(patientId, doctorId, consultationId, patientToken, doctorToken, adminToken);
        mvc.perform(get("/api/v1/patients/" + patientId + "/diagnoses").header("Authorization", "Bearer " + adminToken)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/patients/" + patientId + "/diagnoses").header("Authorization", "Bearer " + patientToken)).andExpect(status().isOk());
        String thirdSlot = "{\"doctorId\":" + doctorId + ",\"date\":\"" + date + "\",\"startTime\":\"15:00\"}";
        Long cancelledId = id(post("/api/v1/appointments", thirdSlot, patientToken, 201));
        patch("/api/v1/appointments/" + cancelledId + "/cancel", "{}", patientToken, 200);
        post("/api/v1/appointments", thirdSlot, patientToken, 201);
        var pastAppointment = appointmentRepository.findById(appointmentId).orElseThrow();
        pastAppointment.setAppointmentDate(LocalDate.now().minusDays(1));
        appointmentRepository.saveAndFlush(pastAppointment);
        ExecutorService transitionPool = Executors.newFixedThreadPool(2);
        CountDownLatch transitionGate = new CountDownLatch(1);
        try {
            Callable<Integer> complete = () -> { transitionGate.await(); return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/appointments/" + appointmentId + "/complete")
                    .header("Authorization", "Bearer " + doctorToken)).andReturn().getResponse().getStatus(); };
            Callable<Integer> noShow = () -> { transitionGate.await(); return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/appointments/" + appointmentId + "/no-show")
                    .header("Authorization", "Bearer " + doctorToken)).andReturn().getResponse().getStatus(); };
            Future<Integer> completed = transitionPool.submit(complete);
            Future<Integer> missed = transitionPool.submit(noShow);
            transitionGate.countDown();
            assertThat(java.util.List.of(completed.get(), missed.get())).containsExactlyInAnyOrder(200, 409);
        } finally { transitionPool.shutdownNow(); }
        patch("/api/v1/doctors/" + doctorId + "/status", "{\"status\":\"SUSPENDED\"}", adminToken, 200);
        post("/api/v1/auth/login", "{\"email\":\"doc@example.test\",\"password\":\"Password123!\"}", null, 401);
        mvc.perform(get("/api/v1/appointments/" + appointmentId).header("Authorization", "Bearer " + doctorToken)).andExpect(status().isUnauthorized());
        patch("/api/v1/doctors/" + doctorId + "/status", "{\"status\":\"ACTIVE\"}", adminToken, 200);
    }
}
