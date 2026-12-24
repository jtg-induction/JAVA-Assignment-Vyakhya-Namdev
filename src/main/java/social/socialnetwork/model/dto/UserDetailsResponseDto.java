package social.socialnetwork.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import social.socialnetwork.constants.StringConstants;
import social.socialnetwork.model.enums.Gender;
import social.socialnetwork.model.enums.MaritalStatus;

@Data
@Builder
public class UserDetailsResponseDto {
    @JsonProperty(StringConstants.FIRST_NAME)
    private String firstName;

    @JsonProperty(StringConstants.LAST_NAME)
    private String lastName;

    private Integer age;
    private Gender gender;

    @JsonProperty(StringConstants.MARITAL_STATUS)
    private MaritalStatus maritalStatus;

    @JsonProperty(StringConstants.RESIDENTIAL_DETAILS)
    private ResidentialDetailsResponseDto residentialDetails;

    @JsonProperty(StringConstants.OFFICIAL_DETAILS)
    private OfficialDetailsResponseDto officialDetails;
}
