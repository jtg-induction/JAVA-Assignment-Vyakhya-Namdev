package social.socialnetwork.model.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ActiveUserResponseDto {
    private Long userId;
    private String email;
}
