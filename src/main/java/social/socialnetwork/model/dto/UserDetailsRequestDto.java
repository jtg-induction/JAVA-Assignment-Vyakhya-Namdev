package social.socialnetwork.model.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import social.socialnetwork.model.enums.Gender;
import social.socialnetwork.model.enums.MaritalStatus;

@Data
public class UserDetailsRequestDto {
    @NotBlank(message = "User First Name required!")
    @Size(min=2, max=100, message = "First Name should be between 2 to 10 characters")
    private String firstName;

    private String lastName;

    @NotNull(message = "Age is required!")
    private Integer age;

    @NotNull(message = "Gender is required!")
    private Gender gender;

    @NotNull(message = "Marital Status is required!")
    private MaritalStatus maritalStatus;

    @Valid
    @NotNull(message = "Residential Details is required")
    private ResidentialDetailsRequestDto residentialDetails;

    @Valid
    @NotNull(message = "Official Details is required")
    private OfficialDetailsRequestDto officialDetails;
}
