package social.socialnetwork.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import social.socialnetwork.constants.StringConstants;

import java.time.Instant;

@Data
public class AuthenticationUserDetailsResponseDto {
    @JsonProperty(StringConstants.USER_ID)
    private Long userId;

    private boolean active;
    private String email;

    @JsonProperty(StringConstants.FIRST_NAME)
    private String firstName;

    @JsonProperty(StringConstants.LAST_NAME)
    private String lastName;

    @JsonProperty(StringConstants.LAST_MODIFIED)
    private Instant lastModified;
}
