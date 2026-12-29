package social.socialnetwork.model.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import social.socialnetwork.model.enums.Gender;
import social.socialnetwork.model.enums.MaritalStatus;
import social.socialnetwork.validation.groups.OnCreate;
import social.socialnetwork.validation.groups.OnUpdate;

@Data
public class UserDetailsRequestDto {
    @NotBlank(groups = OnCreate.class, message = "User First Name required!")
    @Size(min = 2, max = 100, groups = {OnCreate.class, OnUpdate.class}, message = "First Name should be between 2 to 100 characters")
    private String firstName;

    private String lastName;

    @NotNull(groups = OnCreate.class, message = "Age is required!")
    private Integer age;

    @NotNull(groups = OnCreate.class, message = "Gender is required!")
    private Gender gender;

    @NotNull(groups = OnCreate.class, message = "Marital Status is required!")
    private MaritalStatus maritalStatus;

    @Valid
    @NotNull(groups = OnCreate.class, message = "Residential Details is required")
    private ResidentialDetailsRequestDto residentialDetails;

    @Valid
    @NotNull(groups = OnCreate.class, message = "Official Details is required")
    private OfficialDetailsRequestDto officialDetails;
}
