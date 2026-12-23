package social.socialnetwork.model.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AuthenticateUserResponseDto {
    private TokenReponse token;
    private AuthenticationUserDetailsResponseDto user;
}
