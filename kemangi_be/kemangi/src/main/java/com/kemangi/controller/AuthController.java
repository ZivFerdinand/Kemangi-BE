package com.kemangi.controller;

import com.kemangi.model.User;
import com.kemangi.repository.UserRepository;
import com.kemangi.security.JwtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Slf4j
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    @Autowired
    private UserRepository userRepository;

    public AuthController(
            AuthenticationManager authenticationManager,
            UserDetailsService userDetailsService,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    public record LoginRequest(String userId, String password) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

//        String encoded = new BCryptPasswordEncoder().encode("12345");
//        log.info(encoded);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.userId(), request.password())
            );

            UserDetails userDetails = userDetailsService.loadUserByUsername(request.userId());
            String token = jwtService.generateToken(userDetails);

            User user = userRepository.findByUserIdAndDeletionFlagFalse(request.userId()).orElse(null);

            return ResponseEntity.ok(Map.of(
                    "accessToken", token,
                    "tokenType", "Bearer",
                    "roleId", user.getRoleId()
            ));
        } catch (Exception ex) {
            log.error("Failed Authenticating: {} - {}", ex.getClass().getSimpleName(), ex.getMessage(), ex);

            return ResponseEntity.status(401).body(Map.of("error", ex.getMessage()));
        }
    }
}