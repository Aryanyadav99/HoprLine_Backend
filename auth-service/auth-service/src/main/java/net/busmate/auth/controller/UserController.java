package net.busmate.auth.controller;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.busmate.auth.DTO.UserRequestDTO;
import net.busmate.auth.DTO.UserResponseDTO;
import net.busmate.auth.security.AuthCookieUtil;
import net.busmate.auth.security.SecurityUtil;
import net.busmate.auth.services.UserService;
import net.busmate.auth.util.Constants;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final SecurityUtil securityUtil;
    private final AuthCookieUtil authCookieUtil;

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> getUser (@PathVariable String userId){
        UserResponseDTO userById = userService.getUserById(userId);
        UserResponseDTO currentUserDto = securityUtil.getCurrentUserDto();

        if (userById != null && currentUserDto != null) {
            if (!userById.getId().equals(currentUserDto.getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, Constants.ACCESS_DENIED);
            }
            return ResponseEntity.ok(userById);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<UserResponseDTO> getUserByEmail(@RequestParam String email) {
        UserResponseDTO userByEmail = userService.getUserByEmail(email);

        UserResponseDTO currentUserDto = securityUtil.getCurrentUserDto();

        if (userByEmail != null && currentUserDto != null) {
            if (!userByEmail.getId().equals(currentUserDto.getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, Constants.ACCESS_DENIED);
            }
            return ResponseEntity.ok(userByEmail);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody UserRequestDTO userRequest, HttpServletResponse resp) {
        String email = userRequest.getEmail();
        String password = userRequest.getPassword();

        UserResponseDTO userByEmail = userService.getUserByEmail(email);

        // For security, return a generic message
        if (userByEmail == null) {
            clearAuthCookies(resp);
            return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).body("Invalid email or password");
        }
        if (!userByEmail.isVerified()) {
            clearAuthCookies(resp);
            return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).body("Account not verified");
        }

        // Check password
        if (!userService.verifyPassword(email,password)) {
            clearAuthCookies(resp);
            return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).body("Invalid email or password");
        }

        userService.generateAndSetTokens(resp, email);

        return ResponseEntity.ok(Map.of("user",
                Map.of("id", userByEmail.getId(), "isAdmin", userByEmail.isAdmin(), "email", userByEmail.getEmail())));
    }
    // Helper to clear cookies
    private void clearAuthCookies(HttpServletResponse resp) {
        authCookieUtil.clearAuthCookies(resp);
    }
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody UserRequestDTO userRequest, HttpServletResponse resp)
            throws IOException {
        String email = userRequest.getEmail();

        UserResponseDTO userByEmail = userService.getUserByEmail(email);
        if (userByEmail != null) {
            if (userByEmail.isVerified()) {
                return ResponseEntity.status(400).body("User already verified");
            }

            boolean verifyOtp = userService.verifyOtp(userRequest);

            if (verifyOtp) {
                userService.generateAndSetTokens(resp, email);
                return ResponseEntity.ok(Map.of("message", "OTP verified", "user", Map.of("id", userByEmail.getId())));
            }
        }
        return ResponseEntity.status(401).body("Invalid OTP");
    }

    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody UserRequestDTO user) throws IOException {
        if (user.getEmail() == null || user.getPassword() == null) {
            return ResponseEntity.badRequest().body("Email and password are required");
        }

        // Check if user already exists
        UserResponseDTO userByEmail = userService.getUserByEmail(user.getEmail());
        if (userByEmail != null) {
            return ResponseEntity.status(409).body("User already exists with this email");
        }

        userService.registerUser(user);

        return ResponseEntity.ok(Map.of("message", "User registered. Please verify OTP sent to your email."));
    }

    @PostMapping("/refresh")
    @Transactional
    public ResponseEntity<?> refresh(@CookieValue(name = "refreshToken", required = false) String rt,
                                     HttpServletResponse resp) {
        if (rt == null) {
            return ResponseEntity.status(401).body("No refresh token");
        }

        userService.refresh(rt, resp);

        return ResponseEntity.ok(Map.of("message", "Tokens refreshed"));
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        UserResponseDTO userByEmail = userService.getUserByEmail(email);
        if (userByEmail == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        if (userByEmail.isVerified()) {
            return ResponseEntity.status(400).body("User already verified");
        }

        userService.generateAndSendOtp(email, "REGISTRATION");

        return ResponseEntity.ok(Map.of("message", "OTP resent"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> sendForgotOtp(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        UserResponseDTO userByEmail = userService.getUserByEmail(email);
        if (userByEmail == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        userService.generateAndSendOtp(email, "PASSWORD_RESET");

        return ResponseEntity.ok(Map.of("message", "Reset OTP sent to your email"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        UserResponseDTO userByEmail = userService.getUserByEmail(email);
        if (userByEmail == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        UserResponseDTO userResponseDTO = userService.resetPassword(request);
        if (userResponseDTO == null) {
            return ResponseEntity.status(401).body("Invalid OTP");
        }

        return ResponseEntity.ok(Map.of("message", "Password reset successful"));
    }
}
