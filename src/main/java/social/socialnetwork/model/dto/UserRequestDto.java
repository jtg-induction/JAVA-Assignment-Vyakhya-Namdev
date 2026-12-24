package social.socialnetwork.model.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import social.socialnetwork.constants.StringConstants;
import social.socialnetwork.validation.ValidPassword;

@Data
public class UserRequestDto {
    @NotBlank(message = StringConstants.EMAIL_REQUIRED)
    @Email(message = StringConstants.INVALID_EMAIL_FORMAT)
    private String email;

    @NotBlank(message = StringConstants.PASSWORD_REQUIRED)
    @Size(min = 8, message = StringConstants.PASSWORD_SIZE)
    @ValidPassword
    private String password;

    private Boolean active = true;

    @Valid
    @NotNull(message = StringConstants.USER_DETAILS_REQUIRED)
    @JsonProperty(StringConstants.USER_DETAILS)
    private UserDetailsRequestDto userDetails;
}
