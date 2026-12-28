package social.socialnetwork.model.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import social.socialnetwork.constants.RegexConstants;

@Data
public class ResidentialDetailsRequestDto {
    @NotBlank(message = "Address Required!")
    private String address;

    @NotBlank(message = "City is required!")
    @Size(min = 2, max = 100, message = "Provide Valid state!")
    private String city;

    @NotBlank(message = "State is required!")
    @Size(min = 2, max = 100, message = "Provide valid state!")
    private String state;

    @NotBlank(message = "Country is required!")
    @Size(min = 2, max = 100, message = "Provide valid country!")
    private String country;

    @NotBlank(message = "At least 1 Contact Number Required!")
    @Pattern(
            regexp = RegexConstants.CONTACT_NUMBER_REGEX,
            message = "Invalid Contact Number!"
    )
    private String contactNumber1;

    @Pattern(
            regexp = RegexConstants.CONTACT_NUMBER_REGEX,
            message = "Invalid Contact Number!"
    )
    private String contactNumber2;
}
