package com.omvir.hospital.admin.controller;

import com.omvir.hospital.admin.dto.request.CreateAdminRequest;
import com.omvir.hospital.admin.dto.response.AdminView;
import com.omvir.hospital.admin.dto.request.ChangeStatusRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.omvir.hospital.admin.service.AdminService;
import com.omvir.hospital.admin.dto.response.AdminDirectoryView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/admins") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
public class AdminController {
    private final AdminService service;

    @GetMapping
    public Page<AdminDirectoryView> list(Pageable page) { return service.list(page); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public AdminView create(@Valid @RequestBody CreateAdminRequest request) { return service.create(request); }

    @PatchMapping("/{id}/status")
    public AdminView status(@PathVariable Long id, @Valid @RequestBody ChangeStatusRequest request) { return service.status(id, request); }
}
