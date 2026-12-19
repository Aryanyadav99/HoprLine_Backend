package net.busmate.booking.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Local copy of Auth's UserResponseDTO (decision D2D — DTOs duplicated per
 * service). Built from JWT claims by SecurityUtil; Catalog never calls Auth
 * to build it.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {
    private String id;
    private String email;
    @JsonProperty("isAdmin")
    private boolean isAdmin;
    @JsonProperty("isVerified")
    private boolean isVerified;
}
