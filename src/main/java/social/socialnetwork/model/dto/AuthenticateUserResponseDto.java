package social.socialnetwork.model.dto;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Builder
public class AuthenticateUserResponseDto {
    private TokenReponseDto token;
    private AuthenticationUserDetailsResponseDto user;
}
