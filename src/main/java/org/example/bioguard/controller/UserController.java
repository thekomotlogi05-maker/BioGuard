
package org.example.bioguard.controller;

import org.example.bioguard.dto.RegisterUserRequest;
import org.example.bioguard.dto.LoginRequest;
import org.example.bioguard.entity.User;
import org.example.bioguard.service.UserService;
import org.example.bioguard.service.LoginRateLimitService;
import org.example.bioguard.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import org.example.bioguard.exception.InvalidCredentialsException;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;
    private final LoginRateLimitService loginRateLimitService;

    public UserController(
            UserService userService,
            JwtService jwtService,
            LoginRateLimitService loginRateLimitService
    ) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.loginRateLimitService = loginRateLimitService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(
            @Valid @RequestBody RegisterUserRequest request
    ) {

        User user = userService.registerUser(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.password()
        );

        Map<String, Object> response = Map.of(
                "message", "User registered successfully.",
                "userId", user.getId(),
                "email", user.getEmail()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginUser(
            @Valid @RequestBody LoginRequest request,
            jakarta.servlet.http.HttpServletRequest httpRequest
    ) {

        String clientIp = httpRequest.getRemoteAddr();

        if (loginRateLimitService.isBlocked(clientIp)) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many failed login attempts. Try again in 15 minutes."
            );
        }

        User user;

        try {
            user = userService.loginUser(
                    request.email(),
                    request.password()
            );
        } catch (InvalidCredentialsException exception) {
            loginRateLimitService.recordFailedAttempt(clientIp);
            throw exception;
        }

        loginRateLimitService.recordSuccessfulLogin(clientIp);

        String token = jwtService.generateToken(user);

        Map<String, Object> response = Map.of(
                "message", "Login successful.",
                "userId", user.getId(),
                "email", user.getEmail(),
                "token", token,
                "tokenType", "Bearer",
                "expiresIn", 900
        );

        return ResponseEntity.ok(response);
    }
}
