package com.omvir.hospital.auth.service;

import com.omvir.hospital.auth.mapper.UserMapper;
import com.omvir.hospital.patient.mapper.PatientMapper;
import com.omvir.hospital.auth.dto.request.LoginRequest;
import com.omvir.hospital.auth.dto.request.ChangePasswordRequest;
import com.omvir.hospital.auth.dto.request.RegisterPatientRequest;
import com.omvir.hospital.auth.dto.response.TokenResponse;
import com.omvir.hospital.auth.dto.response.UserResponse;
import com.omvir.hospital.auth.entity.RefreshToken;
import com.omvir.hospital.auth.entity.User;
import com.omvir.hospital.auth.repository.RefreshTokenRepository;
import com.omvir.hospital.auth.repository.UserRepository;
import com.omvir.hospital.doctor.repository.DoctorRepository;
import com.omvir.hospital.doctor.enums.DoctorApplicationStatus;
import com.omvir.hospital.common.ApiException;
import com.omvir.hospital.patient.entity.PatientProfile;
import com.omvir.hospital.patient.repository.PatientRepository;
import com.omvir.hospital.doctor.repository.DoctorProfileRepository;
import com.omvir.hospital.admin.repository.AdminProfileRepository;
import com.omvir.hospital.audit.service.AuditService;
import com.omvir.hospital.common.CurrentUser;
import com.omvir.hospital.patient.enums.PatientStatus;
import com.omvir.hospital.auth.enums.Role;
import com.omvir.hospital.auth.enums.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserMapper mapper;
    private final PatientMapper patientMapper;
    private final UserRepository users;
    private final PatientRepository patients;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final DoctorRepository doctorApplications;
    private final DoctorProfileRepository doctorProfiles;
    private final AdminProfileRepository adminProfiles;
    private final CurrentUser currentUser;
    private final AuditService audit;
    private final SecureRandom random = new SecureRandom();

    @Transactional(readOnly = true)
    public UserResponse me() {
        User user = currentUser.get();
        UserResponse response = mapper.toResponse(user);
        Long profileId = switch (user.getRole()) {
            case PATIENT -> patients.findByUserId(user.getId()).map(PatientProfile::getId).orElse(null);
            case DOCTOR -> doctorProfiles.findByUserId(user.getId()).map(com.omvir.hospital.doctor.entity.DoctorProfile::getId).orElse(null);
            case HOSPITAL_ADMIN -> adminProfiles.findByUserId(user.getId()).map(com.omvir.hospital.admin.entity.HospitalAdminProfile::getId).orElse(null);
        };
        response.setProfileId(profileId);
        return response;
    }

    @Transactional
    public TokenResponse registerPatient(RegisterPatientRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new ApiException(HttpStatus.CONFLICT, "EMAIL_EXISTS", "Email already exists");
        LocalDateTime now = LocalDateTime.now();
        User user = mapper.toEntity(request, email, passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.PATIENT);
        user.setStatus(Status.ACTIVE);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user = users.save(user);
        PatientProfile profile = patientMapper.fromRegistration(request, user);
        profile.setPatientNumber("PAT-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        profile.setStatus(PatientStatus.ACTIVE);
        profile.setCreatedAt(now);
        profile.setUpdatedAt(now);
        patients.save(profile);
        return issue(user);
    }

    @Transactional
    public TokenResponse loginUser(LoginRequest request) {
        User user = users.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(this::invalidCredentials);
        if (user.getStatus() != Status.ACTIVE || !passwordEncoder.matches(request.getPassword(), user.getPassword()))
            throw invalidCredentials();
        user.setLastLoginAt(LocalDateTime.now());
        if (user.getRole() == Role.DOCTOR) doctorApplications.findByEmailIgnoreCase(user.getEmail())
                .filter(a -> a.getStatus() == DoctorApplicationStatus.APPROVED)
                .ifPresent(a -> { a.setStatus(DoctorApplicationStatus.ACTIVE); a.setUpdatedAt(LocalDateTime.now()); });
        return issue(user);
    }

    @Transactional
    public TokenResponse refresh(String rawToken) {
        String tokenHash = hash(rawToken);
        Long userId = refreshTokens.findUserIdByTokenHash(tokenHash).orElseThrow(this::invalidCredentials);
        User user = users.lockById(userId).orElseThrow(this::invalidCredentials);
        RefreshToken token = refreshTokens.lockByTokenHash(tokenHash).orElseThrow(this::invalidCredentials);
        if (token.getUsedAt() != null || token.getExpiresAt().isBefore(Instant.now())
                || user.getStatus() != Status.ACTIVE || version(token.getTokenVersion()) != version(user.getTokenVersion()))
            throw invalidCredentials();
        token.setUsedAt(Instant.now());
        return issue(user);
    }

    @Transactional
    public void logout() {
        User user = users.lockById(currentUser.get().getId()).orElseThrow(this::invalidCredentials);
        user.setTokenVersion(version(user.getTokenVersion()) + 1);
        user.setUpdatedAt(LocalDateTime.now());
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = users.lockById(currentUser.get().getId()).orElseThrow(this::invalidCredentials);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) throw invalidCredentials();
        if (passwordEncoder.matches(request.newPassword(), user.getPassword()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "PASSWORD_UNCHANGED", "Choose a different password");
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        user.setTokenVersion(version(user.getTokenVersion()) + 1);
        audit.record("CHANGE_PASSWORD", null);
    }

    private TokenResponse issue(User user) {
        Instant now = Instant.now();
        long accessSeconds = 15 * 60;
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer("https://hospital.local")
                .subject(user.getId().toString()).issuedAt(now).expiresAt(now.plusSeconds(accessSeconds))
                .claim("role", user.getRole().name()).claim("tokenVersion", version(user.getTokenVersion())).build();
        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String rawRefresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshToken refresh = new RefreshToken();
        refresh.setUser(user);
        refresh.setTokenHash(hash(rawRefresh));
        refresh.setExpiresAt(now.plus(7, ChronoUnit.DAYS));
        refresh.setTokenVersion(version(user.getTokenVersion()));
        refreshTokens.save(refresh);
        return mapper.toTokenResponse(accessToken, rawRefresh, accessSeconds, user.getRole());
    }

    private String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    private ApiException invalidCredentials() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid credentials");
    }

    private int version(Integer value) { return value == null ? 0 : value; }
}
