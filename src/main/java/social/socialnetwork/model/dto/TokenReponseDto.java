package social.socialnetwork.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import social.socialnetwork.constants.StringConstants;

@Data
public class TokenReponseDto {
    private String key;

    @JsonProperty(StringConstants.EXPIRY_TIME)
    private Long expiryTime;
}
