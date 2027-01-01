package com.omvir.hospital.config;

import com.omvir.hospital.auth.entity.User;
import com.omvir.hospital.admin.entity.HospitalAdminProfile;
import com.omvir.hospital.admin.repository.AdminProfileRepository;
import com.omvir.hospital.auth.repository.UserRepository;
import com.omvir.hospital.auth.enums.Role;
import com.omvir.hospital.auth.enums.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import java.time.LocalDateTime;

@Component @RequiredArgsConstructor @ConditionalOnProperty(name = "app.bootstrap.enabled", havingValue = "true", matchIfMissing = true)
public class AdminBootstrap implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AdminProfileRepository profiles;
    @Value("${app.bootstrap.email:}") private String email;
    @Value("${app.bootstrap.password:}") private String password;

    @Override public void run(String... args) {
        if (users.existsByRole(Role.HOSPITAL_ADMIN)) return;
        if (email.isBlank() || password.isBlank()) throw new IllegalStateException("Set BOOTSTRAP_ADMIN_EMAIL and BOOTSTRAP_ADMIN_PASSWORD for initial setup");
        if (password.length() < 12) throw new IllegalStateException("Bootstrap admin password must be at least 12 characters");
        User admin = new User();
        admin.setEmail(email.trim().toLowerCase());
        admin.setPassword(encoder.encode(password));
        admin.setRole(Role.HOSPITAL_ADMIN);
        admin.setStatus(Status.ACTIVE);
        admin.setCreatedAt(LocalDateTime.now());
        admin.setUpdatedAt(LocalDateTime.now());
        admin = users.save(admin);
        HospitalAdminProfile profile = new HospitalAdminProfile();
        profile.setUser(admin); profile.setFirstName("Initial"); profile.setLastName("Administrator");
        profile.setCreatedAt(LocalDateTime.now()); profile.setUpdatedAt(LocalDateTime.now());
        profiles.save(profile);
    }
}
