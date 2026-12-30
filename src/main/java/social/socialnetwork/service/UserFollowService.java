package social.socialnetwork.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import social.socialnetwork.model.dto.FollowListResponseDto;
import social.socialnetwork.model.dto.UpdateFollowingRequestDto;
import social.socialnetwork.model.dto.UpdateFollowingResponseDto;
import social.socialnetwork.repository.UserFollowersRepository;
import social.socialnetwork.repository.UsersRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserFollowService {
    private final UsersRepository usersRepository;
    private final UserFollowersRepository userFollowersRepository;

    @Transactional
    public UpdateFollowingResponseDto updateUserFollowingList(
            Long userId, UpdateFollowingRequestDto request) {
        log.info("Updating following list for userId: {}", userId);

        if (!usersRepository.existsById(userId)) {
            log.warn("User not found with userId: {}", userId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!");
        }

        // Remove self-follow & duplicate IDs if accidentally sent
        Set<Long> newIds = new HashSet<>(request.getFollowingIds());
        boolean removedSelf = newIds.remove(userId);
        if (removedSelf) {
            log.debug("Removed self-follow userId: {} from following list", userId);
        }

        // Handle empty list, remove all following users
        if (newIds.isEmpty()) {
            log.info("Empty following list received for userId: {}. Deleting all existing follows.", userId);
            userFollowersRepository.deleteAllByUserId(userId);

            UpdateFollowingResponseDto response = new UpdateFollowingResponseDto();
            response.setUserId(userId);
            response.setFollowingIds(Set.of());
            response.setMessage("All following users removed successfully");
            return response;
        }

        userFollowersRepository.deleteRemovedFollows(userId, newIds);
        userFollowersRepository.insertNewFollows(userId, newIds);
        log.info("Successfully updated following list for userId: {} with {} IDs", userId, newIds.size());

        UpdateFollowingResponseDto response = new UpdateFollowingResponseDto();
        response.setUserId(userId);
        response.setFollowingIds(newIds);
        response.setMessage("Following list updated successfully");
        return response;
    }

    @Transactional(readOnly = true)
    public FollowListResponseDto getUsersFollowedBy(Long userId) {
        log.info("Fetching users followed by userId: {}", userId);
        if (!usersRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!");
        }

        List<Long> followingIds = userFollowersRepository.findFollowingIdsByUserId(userId);
        log.info("Fetched {} following IDs for userId: {}", followingIds.size(), userId);
        FollowListResponseDto response = new FollowListResponseDto();
        response.setUserId(userId);
        response.setFollowingIds(followingIds);
        return response;
    }

    @Transactional(readOnly = true)
    public FollowListResponseDto getUserFollowers(Long userId) {
        log.info("Fetching followers for userId: {}", userId);
        if (!usersRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!");
        }

        List<Long> followerIds = userFollowersRepository.findFollowerIdsByUserId(userId);
        log.info("Fetched {} follower IDs for userId: {}", followerIds.size(), userId);
        FollowListResponseDto response = new FollowListResponseDto();
        response.setUserId(userId);
        response.setFollowerIds(followerIds);
        return response;
    }
}
