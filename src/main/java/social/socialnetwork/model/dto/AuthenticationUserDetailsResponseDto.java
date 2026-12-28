package social.socialnetwork.model.dto;

import lombok.Data;

import java.time.Instant;

@Data
public class AuthenticationUserDetailsResponseDto {
    private Long userId;
    private boolean active;
    private String email;
    private String firstName;
    private String lastName;
    private Instant lastModified;
}
