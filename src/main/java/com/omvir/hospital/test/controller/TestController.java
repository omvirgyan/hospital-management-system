package com.omvir.hospital.test.controller;

import com.omvir.hospital.test.dto.request.OrderRequest;
import com.omvir.hospital.test.dto.response.OrderView;
import com.omvir.hospital.test.dto.request.ResultRequest;
import com.omvir.hospital.test.dto.response.ResultView;
import com.omvir.hospital.test.service.TestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequiredArgsConstructor
public class TestController {
    private final TestService service;
    @PostMapping("/api/v1/test-orders") @PreAuthorize("hasRole('DOCTOR')") @ResponseStatus(HttpStatus.CREATED)
    public OrderView order(@Valid @RequestBody OrderRequest request) { return service.order(request); }

    @PostMapping("/api/v1/test-results") @PreAuthorize("hasRole('DOCTOR')") @ResponseStatus(HttpStatus.CREATED)
    public ResultView result(@Valid @RequestBody ResultRequest request) { return service.result(request); }

    @GetMapping("/api/v1/patients/{patientId}/test-results") 
    public List<ResultView> results(@PathVariable Long patientId) { return service.results(patientId); }
}
