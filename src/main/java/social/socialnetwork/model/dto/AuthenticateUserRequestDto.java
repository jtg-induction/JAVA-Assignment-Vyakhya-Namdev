package social.socialnetwork.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import social.socialnetwork.constants.StringConstants;

@Data
public class AuthenticateUserRequestDto {
    @NotBlank(message = StringConstants.EMAIL_REQUIRED)
    @NotNull(message = StringConstants.EMAIL_REQUIRED)
    @Email(message = StringConstants.INVALID_EMAIL_FORMAT)
    private String email;

    @NotBlank(message = StringConstants.PASSWORD_REQUIRED)
    @NotNull(message = StringConstants.PASSWORD_REQUIRED)
    private String password;
}
