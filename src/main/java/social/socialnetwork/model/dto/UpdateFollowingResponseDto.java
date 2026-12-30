package social.socialnetwork.model.dto;

import java.util.Set;

import lombok.Data;

@Data
public class UpdateFollowingResponseDto {
    private Long userId;
    private Set<Long> followingIds;
    private String message;
}
