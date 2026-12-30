package social.socialnetwork.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import social.socialnetwork.model.dto.FollowListResponseDto;
import social.socialnetwork.model.dto.UpdateFollowingRequestDto;
import social.socialnetwork.model.dto.UpdateFollowingResponseDto;
import social.socialnetwork.service.UserFollowService;

@ExtendWith(MockitoExtension.class)
class UserFollowControllerTest {
    @Mock private UserFollowService userFollowService;
    @InjectMocks private UserFollowController userFollowController;
    private UpdateFollowingRequestDto requestDto;
    private UpdateFollowingResponseDto responseDto;

    @BeforeEach
    void setUp() {
        requestDto = new UpdateFollowingRequestDto();
        requestDto.setFollowingIds(List.of(2L, 3L));
        responseDto = new UpdateFollowingResponseDto();
        responseDto.setUserId(1L);
        responseDto.setFollowingIds(Set.of(2L, 3L));
        responseDto.setMessage("Following list updated successfully");
    }

    @Test
    void updateUserFollowingList_ValidRequest_ReturnsOkResponse() {
        when(userFollowService.updateUserFollowingList(eq(1L), any(UpdateFollowingRequestDto.class)))
                .thenReturn(responseDto);

        ResponseEntity<UpdateFollowingResponseDto> response =
                userFollowController.updateUserFollowingList(1L, requestDto);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getUserId());
        assertEquals(Set.of(2L, 3L), response.getBody().getFollowingIds());
        assertEquals("Following list updated successfully", response.getBody().getMessage());
        verify(userFollowService, times(1)).updateUserFollowingList(1L, requestDto);
    }

    @Test
    void updateUserFollowingList_EmptyList_ReturnsOkResponse() {
        UpdateFollowingRequestDto emptyRequest = new UpdateFollowingRequestDto();
        emptyRequest.setFollowingIds(List.of());
        UpdateFollowingResponseDto emptyResponse = new UpdateFollowingResponseDto();
        emptyResponse.setUserId(1L);
        emptyResponse.setFollowingIds(Set.of());
        emptyResponse.setMessage("All following users removed successfully");

        when(userFollowService.updateUserFollowingList(eq(1L), any(UpdateFollowingRequestDto.class)))
                .thenReturn(emptyResponse);

        ResponseEntity<UpdateFollowingResponseDto> response =
                userFollowController.updateUserFollowingList(1L, emptyRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getUserId());
        assertTrue(response.getBody().getFollowingIds().isEmpty());
        assertEquals("All following users removed successfully", response.getBody().getMessage());
        verify(userFollowService, times(1)).updateUserFollowingList(1L, emptyRequest);
    }

    @Test
    void updateUserFollowingList_UserNotFound_ThrowsNotFoundException() {
        when(userFollowService.updateUserFollowingList(eq(99L), any(UpdateFollowingRequestDto.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!"));

        ResponseStatusException ex =
                assertThrows(
                        ResponseStatusException.class,
                        () -> userFollowController.updateUserFollowingList(99L, requestDto));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("User not found!", ex.getReason());
        verify(userFollowService, times(1)).updateUserFollowingList(99L, requestDto);
    }

    @Test
    void getUsersFollowedBy_ValidUserId_ReturnsOkResponse() {
        FollowListResponseDto responseDto = new FollowListResponseDto();
        responseDto.setUserId(1L);
        responseDto.setFollowingIds(List.of(2L, 3L));
        when(userFollowService.getUsersFollowedBy(1L)).thenReturn(responseDto);

        ResponseEntity<FollowListResponseDto> response = userFollowController.getUsersFollowedBy(1L);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getUserId());
        assertEquals(List.of(2L, 3L), response.getBody().getFollowingIds());
        assertNull(response.getBody().getFollowerIds());
        verify(userFollowService, times(1)).getUsersFollowedBy(1L);
    }

    @Test
    void getUsersFollowedBy_UserNotFound_ThrowsNotFoundException() {
        when(userFollowService.getUsersFollowedBy(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!"));

        ResponseStatusException ex =
                assertThrows(
                        ResponseStatusException.class,
                        () -> userFollowController.getUsersFollowedBy(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("User not found!", ex.getReason());
        verify(userFollowService, times(1)).getUsersFollowedBy(99L);
    }

    @Test
    void getUserFollowers_ValidUserId_ReturnsOkResponse() {
        FollowListResponseDto responseDto = new FollowListResponseDto();
        responseDto.setUserId(2L);
        responseDto.setFollowerIds(List.of(1L, 3L));

        when(userFollowService.getUserFollowers(2L)).thenReturn(responseDto);
        ResponseEntity<FollowListResponseDto> response = userFollowController.getUserFollowers(2L);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2L, response.getBody().getUserId());
        assertEquals(List.of(1L, 3L), response.getBody().getFollowerIds());
        assertNull(response.getBody().getFollowingIds());
        verify(userFollowService, times(1)).getUserFollowers(2L);
    }

    @Test
    void getUserFollowers_UserNotFound_ThrowsNotFoundException() {
        when(userFollowService.getUserFollowers(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!"));

        ResponseStatusException ex =
                assertThrows(
                        ResponseStatusException.class,
                        () -> userFollowController.getUserFollowers(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("User not found!", ex.getReason());
        verify(userFollowService, times(1)).getUserFollowers(99L);
    }
}
