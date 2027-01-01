package com.omvir.hospital.auth.controller;

import com.omvir.hospital.auth.dto.request.RefreshRequest;
import com.omvir.hospital.auth.dto.request.ChangePasswordRequest;
import com.omvir.hospital.auth.dto.request.LoginRequest;
import com.omvir.hospital.auth.dto.request.RegisterPatientRequest;
import com.omvir.hospital.auth.dto.response.TokenResponse;
import com.omvir.hospital.auth.dto.response.UserResponse;
import com.omvir.hospital.auth.service.AuthService;
import com.omvir.hospital.auth.service.AuthRateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;
    private final AuthRateLimiter rateLimiter;

    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterPatientRequest request, HttpServletRequest httpRequest) {
        rateLimiter.check("register", httpRequest.getRemoteAddr(), null);
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerPatient(request));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        rateLimiter.check("login", httpRequest.getRemoteAddr(), request.getEmail());
        return authService.loginUser(request);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) { return authService.refresh(request.refreshToken()); }

    @GetMapping("/me")
    public UserResponse me() { return authService.me(); }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() { authService.logout(); }

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody ChangePasswordRequest request) { authService.changePassword(request); }

}
