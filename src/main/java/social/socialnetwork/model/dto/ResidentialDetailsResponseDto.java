package social.socialnetwork.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import social.socialnetwork.constants.StringConstants;

@Data
@Builder
public class ResidentialDetailsResponseDto {
    private String address;
    private String city;
    private String state;
    private String country;

    @JsonProperty(StringConstants.CONTACT_NO_1)
    private String contactNo1;

    @JsonProperty(StringConstants.CONTACT_NO_2)
    private String contactNo2;
}
