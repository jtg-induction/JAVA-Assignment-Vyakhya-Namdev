package social.socialnetwork.model.dto;

import lombok.Builder;
import lombok.Data;
import social.socialnetwork.model.enums.Gender;
import social.socialnetwork.model.enums.MaritalStatus;

@Data
@Builder
public class UserDetailsResponseDto {
    private String firstName;

    private String lastName;

    private Integer age;
    private Gender gender;

    private MaritalStatus maritalStatus;

    private ResidentialDetailsResponseDto residentialDetails;

    private OfficialDetailsResponseDto officialDetails;
}
