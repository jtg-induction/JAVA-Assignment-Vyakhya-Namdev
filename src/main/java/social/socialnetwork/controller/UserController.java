package social.socialnetwork.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import social.socialnetwork.model.dto.AuthenticateUserRequestDto;
import social.socialnetwork.model.dto.AuthenticateUserResponseDto;
import social.socialnetwork.model.dto.UserRequestDto;
import social.socialnetwork.model.dto.UserResponseDto;
import social.socialnetwork.model.dto.PasswordUpdateResponseDto;
import social.socialnetwork.model.dto.PasswordUpdateRequestDto;
import social.socialnetwork.model.dto.ActiveUserResponseDto;
import social.socialnetwork.service.UserService;
import social.socialnetwork.validation.groups.OnCreate;
import social.socialnetwork.validation.groups.OnUpdate;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/user")
    public ResponseEntity<UserResponseDto> createUser(@Validated(OnCreate.class) @RequestBody UserRequestDto request){
        log.info("Received request to create a new user");
        UserResponseDto response = userService.createUser(request);
        log.info("User created successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/user/login")
    public ResponseEntity<AuthenticateUserResponseDto> authenticateUser(@Valid @RequestBody AuthenticateUserRequestDto request){
        log.info("Received request to Authenticate user");
        AuthenticateUserResponseDto response = userService.authenticateUser(request);
        log.info("User authenticated successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/user/update-password")
    public ResponseEntity<PasswordUpdateResponseDto> updatePassword(@Valid @RequestBody PasswordUpdateRequestDto request){
        log.info("Received request to update user password");
        PasswordUpdateResponseDto response = userService.updatePassword(request);
        log.info("User password updated successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/user/{id}")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id, @Validated(OnUpdate.class) @RequestBody UserRequestDto request){
        log.info("Received request to update user details for userId: {}", id);
        UserResponseDto response = userService.updateUser(id, request);
        log.info("Updated user details successfully for userId: {}", id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/user/{id}")
    public ResponseEntity<UserResponseDto> deleteUser(@PathVariable Long id) {
        log.info("Received request to delete user with userId: {}", id);
        UserResponseDto response = userService.deleteUser(id);
        log.info("Deleted user successfully for userId: {}", id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable Long id){
        log.info("Received request to get user details with userId: {}", id);
        UserResponseDto response = userService.getUser(id);
        log.info("Recieved User Details with userId: {}", id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/users")
    public ResponseEntity<List<ActiveUserResponseDto>> getAllUsers() {
        log.info("Received request to fetch all active users");
        List<ActiveUserResponseDto> response = userService.getAllUsers();
        log.info("Fetched {} active users successfully", response.size());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
