package social.socialnetwork.model.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FollowListResponseDto {
    private Long userId;
    private List<Long> followingIds;
    private List<Long> followerIds;
}
