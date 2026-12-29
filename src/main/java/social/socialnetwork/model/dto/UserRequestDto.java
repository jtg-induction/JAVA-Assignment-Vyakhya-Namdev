package social.socialnetwork.model.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;
import lombok.Data;
import social.socialnetwork.validation.ValidPassword;
import social.socialnetwork.validation.groups.OnCreate;
import social.socialnetwork.validation.groups.OnUpdate;

@Data
public class UserRequestDto {
    @NotBlank(groups = OnCreate.class, message = "Email is required!")
    @Email(groups = {OnCreate.class, OnUpdate.class}, message = "Invalid Email Format!")
    private String email;

    @NotBlank(groups = OnCreate.class, message = "Password is required!")
    @Size(min = 8, groups = {OnCreate.class, OnUpdate.class}, message = "Password must be at least 8 characters long")
    @ValidPassword(groups = {OnCreate.class, OnUpdate.class})
    private String password;
    private Boolean active = true;

    @Valid
    @NotNull(groups = OnCreate.class, message = "User Details required!")
    private UserDetailsRequestDto userDetails;
}
