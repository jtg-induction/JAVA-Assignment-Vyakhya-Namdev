package social.socialnetwork.model.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import social.socialnetwork.constants.Constants;
import social.socialnetwork.constants.StringConstants;
import social.socialnetwork.model.enums.Gender;
import social.socialnetwork.model.enums.MaritalStatus;

@Getter
@Setter
public class UserDetailsRequestDto {
    @NotBlank(message = StringConstants.FIRST_NAME_REQUIRED)
    @Size(min=Constants.MIN_LENGTH, max=Constants.MAX_LENGTH, message = StringConstants.FIRST_NAME_SIZE)
    private String firstName;

    @NotBlank(message = StringConstants.LAST_NAME_REQUIRED)
    @Size(min=Constants.MIN_LENGTH, max=Constants.MAX_LENGTH, message = StringConstants.LAST_NAME_SIZE)
    private String lastName;

    @NotNull(message = StringConstants.AGE_REQUIRED)
    private Integer age;

    @NotBlank(message = StringConstants.GENDER_REQUIRED)
    private Gender gender;

    @NotBlank(message = StringConstants.MARITAL_STATUS_REQUIRED)
    private MaritalStatus maritalStatus;

    @Valid
    @NotNull(message = StringConstants.RESIDENTIAL_DETAILS_REQUIRED)
    @JsonProperty(StringConstants.RESIDENTIAL_DETAILS)
    private ResidentialDetailsRequestDto residentialDetails;

    @Valid
    @NotNull(message = StringConstants.OFFICIAL_DETAILS_REQUIRED)
    @JsonProperty(StringConstants.OFFICIAL_DETAILS)
    private OfficialDetailsRequestDto officialDetails;
}
