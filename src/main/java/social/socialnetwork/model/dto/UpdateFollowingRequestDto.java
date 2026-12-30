package social.socialnetwork.model.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

import lombok.Data;

@Data
public class UpdateFollowingRequestDto {
    @NotNull(message = "Following IDs list cannot be null")
    private List<Long> followingIds;
}
