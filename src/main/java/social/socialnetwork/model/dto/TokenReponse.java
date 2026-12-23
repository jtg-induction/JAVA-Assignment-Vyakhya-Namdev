package social.socialnetwork.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import social.socialnetwork.constants.StringConstants;

@Getter
@Setter
@Builder
public class TokenReponse {
    private String key;

    @JsonProperty(StringConstants.EXPIRY_TIME)
    private Long expiryTime;
}
