package social.socialnetwork.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import social.socialnetwork.model.dto.UpdateFollowingRequestDto;
import social.socialnetwork.model.dto.UpdateFollowingResponseDto;
import social.socialnetwork.service.UserFollowService;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserFollowController {
    private final UserFollowService userFollowService;

    @PostMapping("/updateUserFollowingList/{userId}")
    public ResponseEntity<UpdateFollowingResponseDto> updateUserFollowingList(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateFollowingRequestDto request) {
        log.info("Received request to update following list for userId: {}", userId);
        UpdateFollowingResponseDto response = userFollowService.updateUserFollowingList(userId, request);
        log.info("Updated following list successfully for userId: {}", userId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
