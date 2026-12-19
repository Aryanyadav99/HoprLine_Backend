package net.busmate.booking.security;

import lombok.RequiredArgsConstructor;
import net.busmate.booking.DTO.UserResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Same API the copied controllers expect, but backed by the JWT principal
 * instead of a UserRepository lookup (no User table in Booking, 1A/4A).
 * isVerified is true by construction: Auth only issues tokens after OTP
 * verification (login refuses unverified accounts).
 */
@Component
@RequiredArgsConstructor
public class SecurityUtil {

    public JwtPrincipal getCurrentPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || !(auth.getPrincipal() instanceof JwtPrincipal principal)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return principal;
    }

    /** Replaces the monolith's getCurrentUser().getId() (User entity). */
    public String getCurrentUserId() {
        return getCurrentPrincipal().getUserId();
    }

    public UserResponseDTO getCurrentUserDto() {
        JwtPrincipal p = getCurrentPrincipal();
        return new UserResponseDTO(p.getUserId(), p.getEmail(), p.isAdmin(), true);
    }

    public boolean isCurrentUserAdmin() {
        return getCurrentPrincipal().isAdmin();
    }
}
