package social.socialnetwork.repository;

import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import social.socialnetwork.model.entity.UserFollowers;
import social.socialnetwork.model.entity.UserFollowersId;

@Repository
public interface UserFollowersRepository extends JpaRepository<UserFollowers, UserFollowersId> {
    // unfollow everyone when sent empty list
    @Modifying
    @Query(value = "DELETE FROM user_followers WHERE user_id = :userId",
            nativeQuery = true)
    void deleteAllByUserId(@Param("userId") Long userId);

    // removes user old following
    @Modifying
    @Query(value = """
          DELETE FROM user_followers
          WHERE user_id = :userId
          AND following_id NOT IN (:newIds)
          """, nativeQuery = true)
    void deleteRemovedFollows(@Param("userId") Long userId, @Param("newIds") Set<Long> newIds);

    // removes user new following & avoid inserting duplicates
    @Modifying
    @Query(value = """
          INSERT IGNORE INTO user_followers (user_id, following_id)
          SELECT :userId, u.id FROM users u
          WHERE u.id IN (:newIds)
            AND u.id <> :userId
            AND u.is_active = true
          """, nativeQuery = true)
    void insertNewFollows(@Param("userId") Long userId, @Param("newIds") Set<Long> newIds);

    @Query("SELECT uf.id.followingId FROM UserFollowers uf WHERE uf.id.userId = :userId")
    List<Long> findFollowingIdsByUserId(@Param("userId") Long userId);

    @Query("SELECT uf.id.userId FROM UserFollowers uf WHERE uf.id.followingId = :userId")
    List<Long> findFollowerIdsByUserId(@Param("userId") Long userId);
}
