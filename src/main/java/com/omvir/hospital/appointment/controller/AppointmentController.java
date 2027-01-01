package com.omvir.hospital.appointment.controller;

import com.omvir.hospital.appointment.dto.request.BookRequest;
import com.omvir.hospital.appointment.dto.request.AdminBookRequest;
import com.omvir.hospital.appointment.dto.response.AppointmentView;
import com.omvir.hospital.appointment.enums.AppointmentStatus;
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
import com.omvir.hospital.appointment.service.AppointmentService;

@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/appointments")
public class AppointmentController {
    private final AppointmentService service;

    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('PATIENT')")
    public AppointmentView book(@Valid @RequestBody BookRequest request) { return service.book(request); }

    @PostMapping("/admin") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public AppointmentView adminBook(@Valid @RequestBody AdminBookRequest request) { return service.adminBook(request); }

    @GetMapping("/admin") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public Page<AppointmentView> adminList(@RequestParam(required = false) String search,
                                          @RequestParam(required = false) AppointmentStatus status,
                                          @RequestParam(required = false) LocalDate from,
                                          @RequestParam(required = false) LocalDate to,
                                          Pageable page) { return service.adminList(search, status, from, to, page); }

    @GetMapping("/schedule") @PreAuthorize("hasRole('DOCTOR')")
    public List<AppointmentView> doctorSchedule(@RequestParam LocalDate from, @RequestParam LocalDate to) {
        return service.doctorSchedule(from, to);
    }

    @GetMapping
    public Page<AppointmentView> list(Pageable page) { return service.list(page); }

    @GetMapping("/{id}")
    public AppointmentView get(@PathVariable Long id) { return service.get(id); }

    @PatchMapping("/{id}/cancel")
    public AppointmentView cancel(@PathVariable Long id) { return service.cancel(id); }

    @PatchMapping("/{id}/complete")
    public AppointmentView complete(@PathVariable Long id) { return service.complete(id); }

    @PatchMapping("/{id}/no-show")
    public AppointmentView noShow(@PathVariable Long id) { return service.noShow(id); }
}
