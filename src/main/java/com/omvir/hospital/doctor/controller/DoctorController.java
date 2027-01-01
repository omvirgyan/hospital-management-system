package com.omvir.hospital.doctor.controller;

import com.omvir.hospital.doctor.dto.request.ApplicationRequest;
import com.omvir.hospital.doctor.dto.response.ApplicationView;
import com.omvir.hospital.doctor.dto.response.DoctorView;
import com.omvir.hospital.doctor.dto.response.DoctorProfileView;
import com.omvir.hospital.doctor.dto.response.AdminDoctorView;
import com.omvir.hospital.doctor.dto.request.AvailabilityRequest;
import com.omvir.hospital.doctor.dto.response.AvailabilityView;
import com.omvir.hospital.doctor.dto.request.LeaveRequest;
import com.omvir.hospital.doctor.dto.response.LeaveView;
import com.omvir.hospital.doctor.dto.request.RejectRequest;
import com.omvir.hospital.doctor.dto.request.UpdateDoctorRequest;
import com.omvir.hospital.doctor.dto.request.DoctorStatusRequest;
import com.omvir.hospital.doctor.enums.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.List;
import com.omvir.hospital.doctor.service.DoctorService;
import com.omvir.hospital.auth.service.AuthRateLimiter;
import jakarta.servlet.http.HttpServletRequest;

@RestController @RequiredArgsConstructor 
public class DoctorController {
    private final DoctorService service;
    private final AuthRateLimiter rateLimiter;

    @PostMapping("/api/v1/doctor-applications") @ResponseStatus(HttpStatus.CREATED)
    public ApplicationView apply(@Valid @RequestBody ApplicationRequest request, HttpServletRequest httpRequest) {
        rateLimiter.check("doctor-application", httpRequest.getRemoteAddr(), null);
        return service.apply(request);
    }

    @GetMapping("/api/v1/doctor-applications") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public Page<ApplicationView> applications(@RequestParam(defaultValue = "") String search,
                                               @RequestParam(required = false) DoctorApplicationStatus status,
                                               @RequestParam(required = false) LocalDate from,
                                               @RequestParam(required = false) LocalDate to, Pageable page) {
        return service.applications(search, status, from, to, page);
    }

    @GetMapping("/api/v1/doctor-applications/{id}") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public ApplicationView application(@PathVariable Long id) { return service.applicationView(id); }

    @PatchMapping("/api/v1/doctor-applications/{id}/approve") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public DoctorView approve(@PathVariable Long id) { return service.approve(id); }

    @PatchMapping("/api/v1/doctor-applications/{id}/reject") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public ApplicationView reject(@PathVariable Long id, @Valid @RequestBody RejectRequest request) { return service.reject(id, request); }

    @GetMapping("/api/v1/doctors")
    public Page<DoctorView> doctors(@RequestParam(defaultValue = "") String specialization, Pageable page) { return service.doctors(specialization, page); }

    @GetMapping("/api/v1/admin/doctors") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public Page<AdminDoctorView> adminDoctors(@RequestParam(defaultValue = "") String search,
                                         @RequestParam(required = false) DoctorStatus status,
                                         @RequestParam(required = false) LocalDate from,
                                         @RequestParam(required = false) LocalDate to, Pageable page) {
        return service.adminDoctors(search, status, from, to, page);
    }

    @GetMapping("/api/v1/admin/doctors/{id}") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public AdminDoctorView adminDoctor(@PathVariable Long id) { return service.adminDoctor(id); }

    @GetMapping("/api/v1/doctors/{id}")
    public DoctorView doctor(@PathVariable Long id) { return service.doctor(id); }

    @GetMapping("/api/v1/doctors/me") @PreAuthorize("hasRole('DOCTOR')")
    public DoctorProfileView ownProfile() { return service.ownProfile(); }

    @PutMapping("/api/v1/doctors/{id}")
    public DoctorView update(@PathVariable Long id, @Valid @RequestBody UpdateDoctorRequest request) { return service.update(id, request); }

    @PatchMapping("/api/v1/doctors/{id}/status") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public DoctorView status(@PathVariable Long id, @Valid @RequestBody DoctorStatusRequest request) { return service.status(id, request); }

    @PostMapping("/api/v1/doctors/{id}/availability")
    public AvailabilityView addAvailability(@PathVariable Long id, @Valid @RequestBody AvailabilityRequest request) { return service.addAvailability(id, request); }

    @GetMapping("/api/v1/doctors/{id}/availability")
    public List<AvailabilityView> availability(@PathVariable Long id) { return service.availability(id); }

    @PutMapping("/api/v1/doctors/{id}/availability/{availabilityId}")
    public AvailabilityView updateAvailability(@PathVariable Long id, @PathVariable Long availabilityId,
                                                @Valid @RequestBody AvailabilityRequest request) {
        return service.updateAvailability(id, availabilityId, request);
    }

    @DeleteMapping("/api/v1/doctors/{id}/availability/{availabilityId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAvailability(@PathVariable Long id, @PathVariable Long availabilityId) {
        service.removeAvailability(id, availabilityId);
    }

    @PostMapping("/api/v1/doctors/{id}/leaves")
    public LeaveView leave(@PathVariable Long id, @Valid @RequestBody LeaveRequest request) { return service.leave(id, request); }

    @PatchMapping("/api/v1/doctors/leaves/{id}/approve") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public LeaveView approveLeave(@PathVariable Long id) { return service.approveLeave(id); }
}
