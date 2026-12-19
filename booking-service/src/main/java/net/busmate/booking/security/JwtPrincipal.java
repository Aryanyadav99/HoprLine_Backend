package net.busmate.booking.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Who the caller is, taken from the JWT itself. Catalog has no User table
 * (decision 1A), so — unlike Auth — it cannot load the user from a DB.
 * isAdmin comes from the "admin" claim Auth puts in the access token.
 */
@Getter
@AllArgsConstructor
public class JwtPrincipal {
    private final String userId;
    private final String email;
    private final boolean admin;
}
