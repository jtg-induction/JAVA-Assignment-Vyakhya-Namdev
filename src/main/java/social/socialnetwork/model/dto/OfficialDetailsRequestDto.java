package social.socialnetwork.model.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import social.socialnetwork.constants.RegexConstants;
import social.socialnetwork.validation.groups.OnCreate;
import social.socialnetwork.validation.groups.OnUpdate;

@Data
public class OfficialDetailsRequestDto {
    @NotBlank(groups = OnCreate.class, message = "Employee Code required!")
    private String employeeCode;

    @NotBlank(groups = OnCreate.class, message = "Address Required!")
    private String address;

    @NotBlank(groups = OnCreate.class, message = "City is required!")
    @Size(min = 2, max = 100, groups = {OnCreate.class, OnUpdate.class}, message = "Provide valid city!")
    private String city;

    @NotBlank(groups = OnCreate.class, message = "State is required!")
    @Size(min = 2, max = 100, groups = {OnCreate.class, OnUpdate.class}, message = "Provide valid state!")
    private String state;

    @NotBlank(groups = OnCreate.class, message = "Country is required!")
    @Size(min = 2, max = 100, groups = {OnCreate.class, OnUpdate.class}, message = "Provide valid country!")
    private String country;

    @NotBlank(groups = OnCreate.class, message = "Company Contact Number Required!")
    @Pattern(
            regexp = RegexConstants.CONTACT_NUMBER_REGEX,
            groups = {OnCreate.class, OnUpdate.class},
            message = "Invalid Contact Number!"
    )
    private String companyContactNumber;

    @NotBlank(groups = OnCreate.class, message = "Company email required!")
    @Email(groups = {OnCreate.class, OnUpdate.class}, message = "Invalid Email Format!")
    private String companyEmail;

    @NotBlank(groups = OnCreate.class, message = "Company Name required!")
    private String companyName;
}
