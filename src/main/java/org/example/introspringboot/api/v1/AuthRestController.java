package org.example.introspringboot.api.v1;

import org.example.introspringboot.api.v1.dto.AuthRequest;
import org.example.introspringboot.security.CustomUserDetailService;
import org.example.introspringboot.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthRestController {

    private final CustomUserDetailService userDetailService;
    private final JwtService tokenService;

    public AuthRestController(CustomUserDetailService userDetailService, JwtService tokenService) {
        this.userDetailService = userDetailService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> authenticateUser(@RequestBody AuthRequest credentials) {
        UserDetails userInfo = null;
        try {
            userInfo = userDetailService.loadUserByUsername(credentials.getUsername());
        } catch (UsernameNotFoundException e) {
            return buildErrorResponse("Invalid credentials", HttpStatus.UNAUTHORIZED);
        }

        String jwtToken = tokenService.generateToken(userInfo);
        return buildSuccessResponse(credentials.getUsername(), jwtToken);
    }

    private ResponseEntity<Map<String, Object>> buildSuccessResponse(String username, String token) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("user", username);
        result.put("token", token);
        return ResponseEntity.ok(result);
    }

    private ResponseEntity<Map<String, Object>> buildErrorResponse(String message, HttpStatus status) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("error", message);
        return ResponseEntity.status(status).body(result);
    }

}
