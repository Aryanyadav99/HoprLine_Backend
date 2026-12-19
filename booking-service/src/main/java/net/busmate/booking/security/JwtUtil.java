package net.busmate.booking.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Verify-only copy of Auth's JwtUtil (decision 4A: every service verifies
 * the JWT itself with the SAME shared secret from JWT_SECRET_KEY).
 * Catalog never issues tokens, so there are no generate* methods here.
 */
@Component
public class JwtUtil {

    @Value("${spring.app.jwtSecret}")
    private String secret;

    public Claims parseClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(Keys.hmacShaKeyFor(secret.getBytes())).build()
                .parseClaimsJws(token).getBody();
    }
}
