package net.busmate.booking.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Like Auth's filter, but there is no User table here: identity comes
 * purely from the verified JWT claims (subject = user id, email + admin
 * claims). A bad/expired token leaves the request unauthenticated and
 * Spring Security then returns 401 for protected endpoints.
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain)
            throws ServletException, IOException {
        String token = null;
        if (req.getCookies() != null) {
            for (var cookie : req.getCookies()) {
                if ("accessToken".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }
        if (token == null) {
            chain.doFilter(req, res);
            return;
        }
        try {
            Claims claims = jwtUtil.parseClaims(token);
            String userId = claims.getSubject();
            String email = claims.get("email", String.class);
            Boolean admin = claims.get("admin", Boolean.class);
            JwtPrincipal principal = new JwtPrincipal(userId, email, Boolean.TRUE.equals(admin));
            List<SimpleGrantedAuthority> authorities = principal.isAdmin()
                    ? List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                    : List.of(new SimpleGrantedAuthority("ROLE_USER"));
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(principal, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (JwtException e) {
            log.warn("JWT error: {}", e.getMessage());
        }
        chain.doFilter(req, res);
    }
}
