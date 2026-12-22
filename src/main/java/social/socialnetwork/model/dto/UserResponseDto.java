package social.socialnetwork.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import social.socialnetwork.constants.StringConstants;

import java.time.Instant;

@Getter
@Setter
@Builder
public class UserResponseDto {
    @JsonProperty(StringConstants.USER_ID)
    private Long userId;

    private String email;
    private Boolean active;

    @JsonProperty(StringConstants.LAST_MODIFIED)
    private Instant lastModified;

    @JsonProperty(StringConstants.USER_DETAILS)
    private UserDetailsResponseDto userDetails;
}
