package social.socialnetwork.model.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class UserResponseDto {
    private Long userId;

    private String email;
    private Boolean active;

    private Instant lastModified;

    private UserDetailsResponseDto userDetails;
}
