package social.socialnetwork.model.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import social.socialnetwork.constants.Constants;
import social.socialnetwork.constants.RegexConstants;
import social.socialnetwork.constants.StringConstants;

@Data
public class OfficialDetailsRequestDto {
    @NotBlank(message = StringConstants.EMPLOYEE_CODE_REQUIRED)
    @JsonProperty(StringConstants.EMPLOYEE_CODE)
    private String employeeCode;

    @NotBlank(message = StringConstants.ADDRESS_REQUIRED)
    private String address;

    @NotBlank(message = StringConstants.CITY_REQUIRED)
    @Size(min = Constants.MIN_LENGTH, max = Constants.MAX_LENGTH, message = StringConstants.VALID_CITY_REQUIRED)
    private String city;

    @NotBlank(message = StringConstants.STATE_REQUIRED)
    @Size(min = Constants.MIN_LENGTH, max = Constants.MAX_LENGTH, message = StringConstants.VALID_STATE_REQUIRED)
    private String state;

    @NotBlank(message = StringConstants.COUNTRY_REQUIRED)
    @Size(min = Constants.MIN_LENGTH, max = Constants.MAX_LENGTH, message = StringConstants.VALID_COUNTRY_REQUIRED)
    private String country;

    @NotBlank(message = StringConstants.COMPANY_CONTACT_NUMBER_REQUIRED)
    @Pattern(
            regexp = RegexConstants.CONTACT_NUMBER_REGEX,
            message = StringConstants.INVALID_CONTACT_NUMBER
    )
    @JsonProperty(StringConstants.COMPANY_CONTACT_NO)
    private String companyContactNumber;

    @NotBlank(message = StringConstants.COMPANY_EMAIL_REQUIRED)
    @Email(message = StringConstants.INVALID_EMAIL_FORMAT)
    @JsonProperty(StringConstants.COMPANY_CONTACT_EMAIL)
    private String companyEmail;

    @NotBlank(message = StringConstants.COMPANY_NAME_REQUIRED)
    @JsonProperty(StringConstants.COMPANY_NAME)
    private String CompanyName;
}
