package social.socialnetwork.model.dto;

import lombok.Data;

@Data
public class TokenReponseDto {
    private String key;
    private Long expiryTime;
}
