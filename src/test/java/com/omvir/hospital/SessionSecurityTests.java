package com.omvir.hospital;

import com.omvir.hospital.auth.service.AuthRateLimiter;
import com.omvir.hospital.common.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class SessionSecurityTests {
    @Autowired MockMvc mvc;

    private String property(String json, String key) {
        Matcher match = Pattern.compile("\"" + key + "\"\\s*:\\s*\"?([^\",}]+)").matcher(json);
        assertThat(match.find()).as(json).isTrue();
        return match.group(1);
    }

    private String register() throws Exception {
        String email = "session+" + UUID.randomUUID() + "@example.test";
        return mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Test\",\"lastName\":\"Patient\",\"dateOfBirth\":\"1990-01-01\",\"email\":\"" + email + "\",\"password\":\"Password123!\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
    }

    private int refreshStatus(String refresh) throws Exception {
        return mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andReturn().getResponse().getStatus();
    }

    @Test
    void concurrentRefreshCanOnlyUseTokenOnce() throws Exception {
        String refresh = property(register(), "refreshToken");
        var pool = Executors.newFixedThreadPool(2);
        var gate = new CountDownLatch(1);
        try {
            java.util.concurrent.Callable<Integer> request = () -> { gate.await(); return refreshStatus(refresh); };
            Future<Integer> first = pool.submit(request);
            Future<Integer> second = pool.submit(request);
            gate.countDown();
            assertThat(java.util.List.of(first.get(), second.get())).containsExactlyInAnyOrder(200, 401);
        } finally { pool.shutdownNow(); }
    }

    @Test
    void logoutRevokesExistingAccessAndRefreshTokens() throws Exception {
        String registration = register();
        String access = property(registration, "accessToken");
        String refresh = property(registration, "refreshToken");
        mvc.perform(post("/api/v1/auth/logout").header("Authorization", "Bearer " + access))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + access))
                .andExpect(status().isUnauthorized());
        assertThat(refreshStatus(refresh)).isEqualTo(401);
    }

    @Test
    void emptyDocumentReturnsClientError() throws Exception {
        String access = property(register(), "accessToken");
        String identity = mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String patientId = property(identity, "profileId");
        MockMultipartFile file = new MockMultipartFile("file", "report.pdf", "application/pdf", new byte[0]);
        mvc.perform(multipart("/api/v1/patients/" + patientId + "/documents")
                        .file(file).param("documentType", "LAB_REPORT")
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void rateLimiterRejectsRepeatedAttempts() {
        var limiter = new AuthRateLimiter(Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));
        for (int i = 0; i < 10; i++) limiter.check("login", "127.0.0.1", "person@example.test");
        assertThatThrownBy(() -> limiter.check("login", "127.0.0.1", "person@example.test"))
                .isInstanceOf(ApiException.class).hasMessageContaining("Too many authentication requests");
    }
}
