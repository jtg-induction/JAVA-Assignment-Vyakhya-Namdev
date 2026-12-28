package social.socialnetwork.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AuthenticateUserRequestDto {
    @NotBlank(message = "Email is required!")
    @NotNull(message = "Email is required!")
    @Email(message = "Invalid Email Format!")
    private String email;

    @NotBlank(message = "Password is required!")
    @NotNull(message = "Password is required!")
    private String password;
}
