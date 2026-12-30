package social.socialnetwork.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import social.socialnetwork.model.dto.FollowListResponseDto;
import social.socialnetwork.model.dto.UpdateFollowingRequestDto;
import social.socialnetwork.model.dto.UpdateFollowingResponseDto;
import social.socialnetwork.repository.UserFollowersRepository;
import social.socialnetwork.repository.UsersRepository;

@ExtendWith(MockitoExtension.class)
class UserFollowServiceTest {
    @Mock private UsersRepository usersRepository;
    @Mock private UserFollowersRepository userFollowersRepository;
    @InjectMocks private UserFollowService userFollowService;
    private UpdateFollowingRequestDto requestDto;

    @BeforeEach
    void setUp() {
        requestDto = new UpdateFollowingRequestDto();
        requestDto.setFollowingIds(List.of(2L, 3L));
    }

    @Test
    void updateUserFollowingList_ValidRequest_DeletesOldAndInsertsNew() {
        when(usersRepository.existsById(1L)).thenReturn(true);
        UpdateFollowingResponseDto response =
                userFollowService.updateUserFollowingList(1L, requestDto);

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals(Set.of(2L, 3L), response.getFollowingIds());
        assertEquals("Following list updated successfully", response.getMessage());

        verify(usersRepository, times(1)).existsById(1L);
        verify(userFollowersRepository, times(1)).deleteRemovedFollows(1L, Set.of(2L, 3L));
        verify(userFollowersRepository, times(1)).insertNewFollows(1L, Set.of(2L, 3L));
        verify(userFollowersRepository, never()).deleteAllByUserId(anyLong());
    }

    @Test
    void updateUserFollowingList_WithDuplicatesAndSelfFollow_DeduplicatesAndRemovesSelf() {
        requestDto.setFollowingIds(List.of(1L, 2L, 2L, 3L));
        when(usersRepository.existsById(1L)).thenReturn(true);

        UpdateFollowingResponseDto response =
                userFollowService.updateUserFollowingList(1L, requestDto);

        assertNotNull(response);
        assertEquals(Set.of(2L, 3L), response.getFollowingIds());
        verify(userFollowersRepository, times(1)).deleteRemovedFollows(1L, Set.of(2L, 3L));
        verify(userFollowersRepository, times(1)).insertNewFollows(1L, Set.of(2L, 3L));
    }

    @Test
    void updateUserFollowingList_EmptyList_DeletesAllFollows() {
        requestDto.setFollowingIds(List.of());
        when(usersRepository.existsById(1L)).thenReturn(true);

        UpdateFollowingResponseDto response =
                userFollowService.updateUserFollowingList(1L, requestDto);

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertTrue(response.getFollowingIds().isEmpty());
        assertEquals("All following users removed successfully", response.getMessage());
        verify(userFollowersRepository, times(1)).deleteAllByUserId(1L);
        verify(userFollowersRepository, never()).deleteRemovedFollows(anyLong(), anySet());
        verify(userFollowersRepository, never()).insertNewFollows(anyLong(), anySet());
    }

    @Test
    void updateUserFollowingList_OnlySelfFollowId_DeletesAllFollows() {
        requestDto.setFollowingIds(List.of(1L));
        when(usersRepository.existsById(1L)).thenReturn(true);
        UpdateFollowingResponseDto response =
                userFollowService.updateUserFollowingList(1L, requestDto);

        assertNotNull(response);
        assertTrue(response.getFollowingIds().isEmpty());
        assertEquals("All following users removed successfully", response.getMessage());
        verify(userFollowersRepository, times(1)).deleteAllByUserId(1L);
        verify(userFollowersRepository, never()).deleteRemovedFollows(anyLong(), anySet());
        verify(userFollowersRepository, never()).insertNewFollows(anyLong(), anySet());
    }

    @Test
    void updateUserFollowingList_UserNotFound_ThrowsNotFoundException() {
        when(usersRepository.existsById(99L)).thenReturn(false);
        ResponseStatusException ex =
                assertThrows(
                        ResponseStatusException.class,
                        () -> userFollowService.updateUserFollowingList(99L, requestDto));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("User not found!", ex.getReason());
        verify(userFollowersRepository, never()).deleteAllByUserId(anyLong());
        verify(userFollowersRepository, never()).deleteRemovedFollows(anyLong(), anySet());
        verify(userFollowersRepository, never()).insertNewFollows(anyLong(), anySet());
    }

    @Test
    void getUsersFollowedBy_ValidUserId_ReturnsFollowingIds() {
        when(usersRepository.existsById(1L)).thenReturn(true);
        when(userFollowersRepository.findFollowingIdsByUserId(1L)).thenReturn(List.of(2L, 3L));
        FollowListResponseDto response = userFollowService.getUsersFollowedBy(1L);

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals(List.of(2L, 3L), response.getFollowingIds());
        assertNull(response.getFollowerIds());
        verify(usersRepository, times(1)).existsById(1L);
        verify(userFollowersRepository, times(1)).findFollowingIdsByUserId(1L);
    }

    @Test
    void getUsersFollowedBy_NoFollows_ReturnsEmptyList() {
        when(usersRepository.existsById(1L)).thenReturn(true);
        when(userFollowersRepository.findFollowingIdsByUserId(1L)).thenReturn(List.of());

        FollowListResponseDto response = userFollowService.getUsersFollowedBy(1L);
        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertTrue(response.getFollowingIds().isEmpty());
        assertNull(response.getFollowerIds());
        verify(userFollowersRepository, times(1)).findFollowingIdsByUserId(1L);
    }

    @Test
    void getUsersFollowedBy_UserNotFound_ThrowsNotFoundException() {
        when(usersRepository.existsById(99L)).thenReturn(false);

        ResponseStatusException ex =
                assertThrows(
                        ResponseStatusException.class,
                        () -> userFollowService.getUsersFollowedBy(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("User not found!", ex.getReason());
        verify(userFollowersRepository, never()).findFollowingIdsByUserId(anyLong());
    }

    @Test
    void getUserFollowers_ValidUserId_ReturnsFollowerIds() {
        when(usersRepository.existsById(2L)).thenReturn(true);
        when(userFollowersRepository.findFollowerIdsByUserId(2L)).thenReturn(List.of(1L, 3L));

        FollowListResponseDto response = userFollowService.getUserFollowers(2L);
        assertNotNull(response);
        assertEquals(2L, response.getUserId());
        assertEquals(List.of(1L, 3L), response.getFollowerIds());
        assertNull(response.getFollowingIds());
        verify(usersRepository, times(1)).existsById(2L);
        verify(userFollowersRepository, times(1)).findFollowerIdsByUserId(2L);
    }

    @Test
    void getUserFollowers_NoFollowers_ReturnsEmptyList() {
        when(usersRepository.existsById(2L)).thenReturn(true);
        when(userFollowersRepository.findFollowerIdsByUserId(2L)).thenReturn(List.of());

        FollowListResponseDto response = userFollowService.getUserFollowers(2L);
        assertNotNull(response);
        assertEquals(2L, response.getUserId());
        assertTrue(response.getFollowerIds().isEmpty());
        assertNull(response.getFollowingIds());
        verify(userFollowersRepository, times(1)).findFollowerIdsByUserId(2L);
    }

    @Test
    void getUserFollowers_UserNotFound_ThrowsNotFoundException() {
        when(usersRepository.existsById(99L)).thenReturn(false);

        ResponseStatusException ex =
                assertThrows(
                        ResponseStatusException.class,
                        () -> userFollowService.getUserFollowers(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("User not found!", ex.getReason());
        verify(userFollowersRepository, never()).findFollowerIdsByUserId(anyLong());
    }
}
