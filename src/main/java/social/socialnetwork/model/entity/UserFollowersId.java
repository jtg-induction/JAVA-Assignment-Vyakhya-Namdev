package social.socialnetwork.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class UserFollowersId implements Serializable {
    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long followingId;
}
