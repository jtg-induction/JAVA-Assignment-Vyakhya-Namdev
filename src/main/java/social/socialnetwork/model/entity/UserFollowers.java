package social.socialnetwork.model.entity;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class UserFollowers {
    @EmbeddedId
    private UserFollowersId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(nullable = false)
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("followingId")
    @JoinColumn( nullable = false)
    private Users following;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
