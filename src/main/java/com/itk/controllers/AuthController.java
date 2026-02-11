package com.itk.controllers;

import com.itk.model.dto.ReqRes;
import com.itk.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<ReqRes> signUp(@RequestBody ReqRes signUpRequest) {
        ReqRes response = authService.signUp(signUpRequest);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/signin")
    public ResponseEntity<ReqRes> signIn(@RequestBody ReqRes signInRequest) {
        ReqRes response = authService.signIn(signInRequest);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ReqRes> refreshToken(@RequestBody ReqRes refreshTokenRequest) {
        ReqRes response = authService.refreshToken(refreshTokenRequest);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/unlock/")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<ReqRes> unlockUser(@RequestParam String email) {
        ReqRes response = authService.unLockedUser(email);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

}
