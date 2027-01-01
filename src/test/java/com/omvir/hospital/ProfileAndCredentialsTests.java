package com.omvir.hospital;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class ProfileAndCredentialsTests {
    @Autowired MockMvc mvc;

    private String unique(String prefix) {
        return prefix + "+" + UUID.randomUUID().toString().substring(0, 10) + "@example.test";
    }

    private String value(String json, String key) {
        Matcher matcher = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        assertThat(matcher.find()).as("Missing " + key + " in " + json).isTrue();
        return matcher.group(1);
    }

    private Long number(String json, String key) {
        Matcher matcher = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)").matcher(json);
        assertThat(matcher.find()).as("Missing " + key + " in " + json).isTrue();
        return Long.valueOf(matcher.group(1));
    }

    private String send(String method, String url, String body, String token, int expected) throws Exception {
        var request = switch (method) {
            case "POST" -> post(url);
            case "PUT" -> put(url);
            default -> throw new IllegalArgumentException(method);
        };
        request.contentType(MediaType.APPLICATION_JSON).content(body);
        if (token != null) request.header("Authorization", "Bearer " + token);
        return mvc.perform(request).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString();
    }

    private String patientToken(String email) throws Exception {
        String body = """
                {"firstName":"Pat","lastName":"One","dateOfBirth":"1990-01-01",
                 "email":"%s","password":"Password123!"}
                """.formatted(email);
        return value(send("POST", "/api/v1/auth/register", body, null, 201), "accessToken");
    }

    private record DoctorAccount(Long id, String token) {}

    private DoctorAccount doctor(String email, String license, String adminToken) throws Exception {
        String application = send("POST", "/api/v1/doctor-applications", """
                {"firstName":"Doc","lastName":"One","email":"%s","specialization":"Cardiology",
                 "qualification":"MD","licenseNumber":"%s","password":"Password123!"}
                """.formatted(email, license), null, 201);
        Long applicationId = number(application, "id");
        String approved = mvc.perform(patch("/api/v1/doctor-applications/" + applicationId + "/approve")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String login = send("POST", "/api/v1/auth/login",
                "{\"email\":\"" + email + "\",\"password\":\"Password123!\"}", null, 200);
        return new DoctorAccount(number(approved, "id"), value(login, "accessToken"));
    }

    private String adminToken() throws Exception {
        return value(send("POST", "/api/v1/auth/login",
                "{\"email\":\"admin@example.test\",\"password\":\"VeryStrongAdmin123!\"}", null, 200), "accessToken");
    }

    @Test
    void patientCanDiscoverAndUpdateOwnCompleteProfile() throws Exception {
        String patientToken = patientToken(unique("profile-patient"));
        MvcResult me = mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.profileId").isNumber()).andReturn();
        Long patientId = number(me.getResponse().getContentAsString(), "profileId");
        String path = "/api/v1/patients/" + patientId;
        mvc.perform(put(path).header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"firstName":"Pat","lastName":"Updated","dateOfBirth":"1990-01-01",
                                 "gender":"FEMALE","bloodGroup":"O+","phone":"1111111111",
                                 "alternatePhone":"2222222222","emailDisplay":"patient@example.test",
                                 "profilePhotoUrl":"https://example.test/patient.png",
                                 "addressLine":"Main Street","city":"Delhi","state":"Delhi",
                                 "postalCode":"110001","country":"India","emergencyContactName":"Family",
                                 "emergencyContactPhone":"3333333333","emergencyContactRelation":"Sibling"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alternatePhone").value("2222222222"))
                .andExpect(jsonPath("$.city").value("Delhi"))
                .andExpect(jsonPath("$.emailDisplay").value("patient@example.test"))
                .andExpect(jsonPath("$.emergencyContactRelation").value("Sibling"))
                .andExpect(jsonPath("$.profilePhotoUrl").value("https://example.test/patient.png"));
        mvc.perform(get(path).header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.lastName").value("Updated"));
        mvc.perform(put(path).header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"firstName":"Pat","lastName":"Updated","dateOfBirth":"2999-01-01"}
                                """))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void doctorProfileAndCredentialsEnforceOwnershipAndValidation() throws Exception {
        String admin = adminToken();
        DoctorAccount owner = doctor(unique("credential-doctor"), "LIC-" + UUID.randomUUID(), admin);
        DoctorAccount stranger = doctor(unique("other-doctor"), "LIC-" + UUID.randomUUID(), admin);
        String patient = patientToken(unique("other-patient"));
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + owner.token()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.profileId").value(owner.id().intValue()));
        mvc.perform(put("/api/v1/doctors/" + owner.id()).header("Authorization", "Bearer " + owner.token())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"firstName":"Updated","dateOfBirth":"1985-01-01","gender":"MALE",
                                 "phone":"1111111111","alternatePhone":"2222222222",
                                 "emailDisplay":"doctor@example.test","profilePhotoUrl":"https://example.test/doctor.png",
                                 "addressLine":"Clinic Road","city":"Delhi","state":"Delhi","postalCode":"110001",
                                 "yearsOfExperience":12,"bio":"Experienced cardiologist","consultationFee":750}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.yearsOfExperience").value(12))
                .andExpect(jsonPath("$.firstName").value("Updated"));
        mvc.perform(get("/api/v1/doctors/me").header("Authorization", "Bearer " + owner.token()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.dateOfBirth").value("1985-01-01"))
                .andExpect(jsonPath("$.addressLine").value("Clinic Road"));
        mvc.perform(get("/api/v1/doctors/" + owner.id()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.dateOfBirth").doesNotExist());
        mvc.perform(get("/api/v1/doctors/me").header("Authorization", "Bearer " + patient))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/doctors/" + owner.id()).header("Authorization", "Bearer " + owner.token())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"yearsOfExperience\":-1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/v1/doctors/" + owner.id()).header("Authorization", "Bearer " + owner.token())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"firstName\":\" \"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_PROFILE"));

        String base = "/api/v1/doctors/" + owner.id();
        String education = send("POST", base + "/education",
                "{\"degree\":\"MBBS\",\"institution\":\"Medical College\",\"graduationYear\":2010}",
                owner.token(), 201);
        Long educationId = number(education, "id");
        mvc.perform(get(base + "/education")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].degree").value("MBBS"));
        send("PUT", base + "/education/" + educationId,
                "{\"degree\":\"MD\",\"institution\":\"Medical College\",\"graduationYear\":2014}",
                owner.token(), 200);
        send("POST", base + "/education", "{\"degree\":\" \", \"institution\":\"School\"}",
                owner.token(), 400);
        send("POST", base + "/education", "{\"degree\":\"MBBS\",\"institution\":\"School\"}",
                stranger.token(), 403);
        send("POST", base + "/education", "{\"degree\":\"MBBS\",\"institution\":\"School\"}",
                patient, 403);
        mvc.perform(put("/api/v1/doctors/" + stranger.id() + "/education/" + educationId)
                        .header("Authorization", "Bearer " + admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"degree\":\"MD\",\"institution\":\"Other\"}"))
                .andExpect(status().isNotFound());

        send("POST", base + "/experience",
                "{\"organization\":\"Clinic\",\"startDate\":\"2025-01-01\",\"endDate\":\"2024-01-01\"}",
                owner.token(), 400);
        Long experienceId = number(send("POST", base + "/experience",
                "{\"organization\":\"Clinic\",\"position\":\"Consultant\",\"startDate\":\"2020-01-01\"}",
                owner.token(), 201), "id");
        mvc.perform(get(base + "/experience")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].organization").value("Clinic"));
        send("PUT", base + "/experience/" + experienceId,
                "{\"organization\":\"Hospital\",\"position\":\"Senior Consultant\"}",
                owner.token(), 200);

        send("POST", base + "/certifications",
                "{\"name\":\"Cardiology Board\",\"issueDate\":\"2025-01-01\",\"expiryDate\":\"2024-01-01\"}",
                owner.token(), 400);
        Long certificateId = number(send("POST", base + "/certifications",
                "{\"name\":\"Cardiology Board\",\"issuingOrganization\":\"Medical Board\"}",
                owner.token(), 201), "id");
        mvc.perform(get(base + "/certifications")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Cardiology Board"));
        send("PUT", base + "/certifications/" + certificateId,
                "{\"name\":\"Cardiology Board Renewed\"}", owner.token(), 200);

        mvc.perform(delete(base + "/education/" + educationId).header("Authorization", "Bearer " + owner.token()))
                .andExpect(status().isNoContent());
        mvc.perform(delete(base + "/experience/" + experienceId).header("Authorization", "Bearer " + admin))
                .andExpect(status().isNoContent());
        mvc.perform(delete(base + "/certifications/" + certificateId).header("Authorization", "Bearer " + owner.token()))
                .andExpect(status().isNoContent());
        mvc.perform(delete(base + "/education/" + educationId).header("Authorization", "Bearer " + owner.token()))
                .andExpect(status().isNotFound());
    }
}
