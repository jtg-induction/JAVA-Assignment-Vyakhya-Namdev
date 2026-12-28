package social.socialnetwork.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import social.socialnetwork.constants.StringConstants;
import social.socialnetwork.validation.ValidPassword;

@Data
public class PasswordUpdateRequestDto {
    @NotBlank(message = StringConstants.EMAIL_REQUIRED)
    @NotNull(message = StringConstants.EMAIL_REQUIRED)
    @Email(message = StringConstants.INVALID_EMAIL_FORMAT)
    private String email;

    @NotBlank(message = StringConstants.PASSWORD_REQUIRED)
    @NotNull(message = StringConstants.PASSWORD_REQUIRED)
    @JsonProperty(StringConstants.OLD_PASSWORD)
    private String oldPassword;

    @NotBlank(message = StringConstants.PASSWORD_REQUIRED)
    @NotNull(message = StringConstants.PASSWORD_REQUIRED)
    @JsonProperty(StringConstants.NEW_PASSWORD)
    @ValidPassword
    private String newPassword;

    @NotBlank(message = StringConstants.PASSWORD_REQUIRED)
    @NotNull(message = StringConstants.PASSWORD_REQUIRED)
    @JsonProperty(StringConstants.CONFIRM_NEW_PASSWORD)
    @ValidPassword
    private String confirmNewPassword;
}
