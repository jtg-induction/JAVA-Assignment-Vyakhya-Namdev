package social.socialnetwork.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import social.socialnetwork.model.dto.AuthenticateUserRequestDto;
import social.socialnetwork.model.dto.AuthenticateUserResponseDto;
import social.socialnetwork.model.dto.UserRequestDto;
import social.socialnetwork.model.dto.UserResponseDto;
import social.socialnetwork.model.dto.PasswordUpdateResponseDto;
import social.socialnetwork.model.dto.PasswordUpdateRequestDto;
import social.socialnetwork.service.UserService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/user")
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto request){
        UserResponseDto response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/user/login")
    public ResponseEntity<AuthenticateUserResponseDto> authenticateUser(@Valid @RequestBody AuthenticateUserRequestDto request){
        AuthenticateUserResponseDto response = userService.authenticateUser(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/user/update-password")
    public ResponseEntity<PasswordUpdateResponseDto> updatePassword(@Valid @RequestBody PasswordUpdateRequestDto request){
        PasswordUpdateResponseDto response = userService.updatePassword(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
