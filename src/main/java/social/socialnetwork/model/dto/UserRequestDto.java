package social.socialnetwork.model.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;
import lombok.Data;
import social.socialnetwork.validation.ValidPassword;

@Data
public class UserRequestDto {
    @NotBlank(message = "Email is required!")
    @Email(message = "Invalid Email Format!")
    private String email;

    @NotBlank(message = "Password is required!")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    @ValidPassword
    private String password;

    private Boolean active = true;

    @Valid
    @NotNull(message = "User Details required!")
    private UserDetailsRequestDto userDetails;
}
