package com.voice.Voca.Controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.voice.Voca.DTO.AuthLoginResponse;
import com.voice.Voca.DTO.AdminRegisterRequest;
import com.voice.Voca.DTO.LoginRequest;
import com.voice.Voca.DTO.StudentRegisterRequest;
import com.voice.Voca.DTO.UserProfileResponse;
import com.voice.Voca.Services.AuthService;
import com.voice.Voca.Services.JwtService;
import com.voice.Voca.Services.UserPrincipal;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/register/student")
    public ResponseEntity<UserProfileResponse> registerStudent(@RequestBody StudentRegisterRequest request) {
        return ResponseEntity.ok(UserProfileResponse.from(authService.registerStudent(request)));
    }

    @PostMapping("/register/admin")
    public ResponseEntity<UserProfileResponse> registerAdmin(@RequestBody AdminRegisterRequest request) {
        return ResponseEntity.ok(UserProfileResponse.from(authService.registerAdmin(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthLoginResponse> login(@RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String jwtToken = jwtService.generateToken(principal);

        return ResponseEntity.ok(AuthLoginResponse.builder()
                .token(jwtToken)
                .user(UserProfileResponse.from(principal.getUser()))
                .build());
    }
}
