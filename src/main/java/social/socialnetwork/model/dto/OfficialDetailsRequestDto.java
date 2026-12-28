package social.socialnetwork.model.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import social.socialnetwork.constants.RegexConstants;

@Data
public class OfficialDetailsRequestDto {
    @NotBlank(message = "Employee Code required!")
    private String employeeCode;

    @NotBlank(message = "Address Required!")
    private String address;

    @NotBlank(message = "City is required!")
    @Size(min = 2, max = 100, message = "Provide valid State!")
    private String city;

    @NotBlank(message = "State is required!")
    @Size(min = 2, max = 100, message = "Provide valid State!")
    private String state;

    @NotBlank(message = "Country is required!")
    @Size(min = 2, max = 100, message = "Provide valid Country!")
    private String country;

    @NotBlank(message = "Company Contact Number Required!")
    @Pattern(
            regexp = RegexConstants.CONTACT_NUMBER_REGEX,
            message = "Invalid Contact Number!"
    )
    private String companyContactNumber;

    @NotBlank(message = "Company email required!")
    @Email(message = "Invalid Email Format!")
    private String companyEmail;

    @NotBlank(message = "Company Name required!")
    private String companyName;;
}
