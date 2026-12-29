package social.socialnetwork.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import social.socialnetwork.validation.ValidPassword;

@Data
public class PasswordUpdateRequestDto {
    @NotBlank(message = "Email is required!")
    @NotNull(message = "Email is required!")
    @Email(message = "Invalid Email Format!")
    private String email;

    @NotBlank(message = "Old Password is required!")
    @NotNull(message = "Old Password is required!")
    private String oldPassword;

    @NotBlank(message = "New Password is required!")
    @NotNull(message = "New Password is required!")
    @ValidPassword
    private String newPassword;

    @NotBlank(message = "Confirm Password is required!")
    @NotNull(message = "Confirm Password is required!")
    @ValidPassword
    private String confirmNewPassword;
}
