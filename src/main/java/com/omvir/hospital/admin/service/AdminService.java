package com.omvir.hospital.admin.service;

import com.omvir.hospital.admin.mapper.AdminMapper;
import org.springframework.stereotype.Service;
import com.omvir.hospital.admin.dto.request.CreateAdminRequest;
import com.omvir.hospital.admin.dto.response.AdminView;
import com.omvir.hospital.admin.dto.response.AdminDirectoryView;
import com.omvir.hospital.admin.dto.request.ChangeStatusRequest;
import com.omvir.hospital.auth.entity.User;
import com.omvir.hospital.admin.entity.HospitalAdminProfile;
import com.omvir.hospital.admin.repository.AdminProfileRepository;
import com.omvir.hospital.audit.service.AuditService;
import com.omvir.hospital.auth.repository.UserRepository;
import com.omvir.hospital.common.ApiException;
import com.omvir.hospital.common.CurrentUser;
import com.omvir.hospital.auth.enums.Role;
import com.omvir.hospital.auth.enums.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service  @RequiredArgsConstructor @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
public class AdminService {
    private final AdminMapper mapper;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final CurrentUser currentUser;
    private final AuditService audit;
    private final AdminProfileRepository profiles;

    @Transactional(readOnly = true)
    public Page<AdminDirectoryView> list(Pageable page) {
        return profiles.findAll(page).map(profile -> new AdminDirectoryView(profile.getUser().getId(),
                profile.getFirstName(), profile.getLastName(), profile.getUser().getEmail(),
                profile.getUser().getStatus(), profile.getUser().getLastLoginAt()));
    }

    @Transactional
    public AdminView create(CreateAdminRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new ApiException(HttpStatus.CONFLICT, "EMAIL_EXISTS", "Email already exists");
        User admin = mapper.toUser(request, email, encoder.encode(request.password()));
        admin.setRole(Role.HOSPITAL_ADMIN); admin.setStatus(Status.ACTIVE);
        admin.setCreatedAt(LocalDateTime.now()); admin.setUpdatedAt(LocalDateTime.now());
        admin = users.save(admin);
        HospitalAdminProfile profile = mapper.toProfile(request, admin);
        profile.setCreatedAt(LocalDateTime.now()); profile.setUpdatedAt(LocalDateTime.now());
        profiles.save(profile);
        AdminView created = mapper.toResponse(admin); audit.record("CREATE_ADMIN:" + created.id(), null); return created;
    }

     @Transactional
    public AdminView status(Long id, ChangeStatusRequest request) {
        User admin = users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Admin not found"));
        if (admin.getRole() != Role.HOSPITAL_ADMIN) throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Admin not found");
        if (admin.getId().equals(currentUser.get().getId()) && request.status() != Status.ACTIVE)
            throw new ApiException(HttpStatus.CONFLICT, "SELF_DISABLE", "Cannot disable your own admin account");
        mapper.updateStatus(request, admin); admin.setUpdatedAt(LocalDateTime.now());
        audit.record("CHANGE_ADMIN_STATUS:" + id, null); return mapper.toResponse(admin);
    }
}
