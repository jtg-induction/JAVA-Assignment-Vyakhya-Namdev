package social.socialnetwork.model.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import social.socialnetwork.constants.Constants;
import social.socialnetwork.constants.StringConstants;
import social.socialnetwork.model.enums.Gender;
import social.socialnetwork.model.enums.MaritalStatus;

@Data
public class UserDetailsRequestDto {
    @NotBlank(message = StringConstants.FIRST_NAME_REQUIRED)
    @Size(min=Constants.MIN_LENGTH, max=Constants.MAX_LENGTH, message = StringConstants.FIRST_NAME_SIZE)
    @JsonProperty(StringConstants.FIRST_NAME)
    private String firstName;

    @JsonProperty(StringConstants.LAST_NAME)
    private String lastName;

    @NotNull(message = StringConstants.AGE_REQUIRED)
    private Integer age;

    @NotNull(message = StringConstants.GENDER_REQUIRED)
    private Gender gender;

    @NotNull(message = StringConstants.MARITAL_STATUS_REQUIRED)
    @JsonProperty(StringConstants.MARITAL_STATUS)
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
