package social.socialnetwork.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import social.socialnetwork.model.dto.AuthenticateUserRequestDto;
import social.socialnetwork.model.dto.AuthenticateUserResponseDto;
import social.socialnetwork.model.dto.AuthenticationUserDetailsResponseDto;
import social.socialnetwork.model.dto.OfficialDetailsRequestDto;
import social.socialnetwork.model.dto.PasswordUpdateRequestDto;
import social.socialnetwork.model.dto.PasswordUpdateResponseDto;
import social.socialnetwork.model.dto.ResidentialDetailsRequestDto;
import social.socialnetwork.model.dto.ActiveUserResponseDto;
import social.socialnetwork.model.dto.TokenReponseDto;
import social.socialnetwork.model.dto.UserDetailsRequestDto;
import social.socialnetwork.model.dto.UserRequestDto;
import social.socialnetwork.model.dto.UserResponseDto;
import social.socialnetwork.model.enums.Gender;
import social.socialnetwork.model.enums.MaritalStatus;
import social.socialnetwork.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {
    @Mock private UserService userService;
    @InjectMocks private UserController userController;
    private UserRequestDto requestDto;
    private UserResponseDto responseDto;
    private AuthenticateUserRequestDto authRequestDto;
    private AuthenticateUserResponseDto authResponseDto;
    private PasswordUpdateRequestDto passwordUpdateRequestDto;
    private PasswordUpdateResponseDto passwordUpdateResponseDto;

    @BeforeEach
    void setUp() {
        ResidentialDetailsRequestDto resDto = new ResidentialDetailsRequestDto();
        resDto.setAddress("123 Sector 14");
        resDto.setCity("Gurugram");
        resDto.setState("Haryana");
        resDto.setCountry("India");
        resDto.setContactNumber1("+919876543210");
        resDto.setContactNumber2("+919812345678");

        OfficialDetailsRequestDto offDto = new OfficialDetailsRequestDto();
        offDto.setEmployeeCode("EMP001");
        offDto.setAddress("Tower B, Cyber Hub");
        offDto.setCity("Gurugram");
        offDto.setState("Haryana");
        offDto.setCountry("India");
        offDto.setCompanyContactNumber("+911244567890");
        offDto.setCompanyEmail("vyakhya.official@abc.com");
        offDto.setCompanyName("ABC");

        UserDetailsRequestDto detailsDto = new UserDetailsRequestDto();
        detailsDto.setFirstName("Vyakhya");
        detailsDto.setLastName("Namdev");
        detailsDto.setAge(24);
        detailsDto.setGender(Gender.FEMALE);
        detailsDto.setMaritalStatus(MaritalStatus.SINGLE);
        detailsDto.setResidentialDetails(resDto);
        detailsDto.setOfficialDetails(offDto);

        requestDto = new UserRequestDto();
        requestDto.setEmail("vyakhya.namdev@example.com");
        requestDto.setPassword("Password@123");
        requestDto.setActive(true);
        requestDto.setUserDetails(detailsDto);

        responseDto =
                UserResponseDto.builder()
                        .userId(1L)
                        .email("vyakhya.namdev@example.com")
                        .active(true)
                        .build();

        authRequestDto = new AuthenticateUserRequestDto();
        authRequestDto.setEmail("vyakhya.namdev@example.com");
        authRequestDto.setPassword("Password@123");
        TokenReponseDto tokenDto = new TokenReponseDto();
        tokenDto.setKey("mock.jwt.token");
        tokenDto.setExpiryTime(60L);
        AuthenticationUserDetailsResponseDto userDetailsDto = new AuthenticationUserDetailsResponseDto();
        userDetailsDto.setUserId(1L);
        userDetailsDto.setActive(true);
        userDetailsDto.setEmail("vyakhya.namdev@example.com");
        userDetailsDto.setFirstName("Vyakhya");
        userDetailsDto.setLastName("Namdev");
        userDetailsDto.setLastModified(Instant.now());
        authResponseDto =
                AuthenticateUserResponseDto.builder()
                        .token(tokenDto)
                        .user(userDetailsDto)
                        .build();
    }

    @Test
    void createUser_ValidRequest_ReturnsCreatedResponse() {
        when(userService.createUser(any(UserRequestDto.class))).thenReturn(responseDto);
        ResponseEntity<UserResponseDto> response = userController.createUser(requestDto);
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getUserId());
        assertEquals("vyakhya.namdev@example.com", response.getBody().getEmail());
        verify(userService, times(1)).createUser(requestDto);
    }

    @Test
    void createUser_DuplicateEmail_ThrowsConflictException() {
        when(userService.createUser(any(UserRequestDto.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "User email already exists!"));
        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> userController.createUser(requestDto));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals("User email already exists!", ex.getReason());
        verify(userService, times(1)).createUser(requestDto);
    }

    @Test
    void createUser_DuplicateCompanyEmail_ThrowsConflictException() {
        when(userService.createUser(any(UserRequestDto.class)))
                .thenThrow(new ResponseStatusException(
                                HttpStatus.CONFLICT, "Company email already exists!"));

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> userController.createUser(requestDto));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals("Company email already exists!", ex.getReason());
        verify(userService, times(1)).createUser(requestDto);
    }

    @Test
    void createUser_DuplicateEmployeeCode_ThrowsConflictException() {
        when(userService.createUser(any(UserRequestDto.class)))
                .thenThrow(new ResponseStatusException(
                                HttpStatus.CONFLICT, "Employee Code already exists!"));

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> userController.createUser(requestDto));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals("Employee Code already exists!", ex.getReason());
        verify(userService, times(1)).createUser(requestDto);
    }

    @Test
    void authenticateUser_ValidCredentials_ReturnsOkResponse() {
        when(userService.authenticateUser(any(AuthenticateUserRequestDto.class)))
                .thenReturn(authResponseDto);
        ResponseEntity<AuthenticateUserResponseDto> response =
                userController.authenticateUser(authRequestDto);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getToken());
        assertEquals("mock.jwt.token", response.getBody().getToken().getKey());
        assertEquals(60L, response.getBody().getToken().getExpiryTime());
        assertNotNull(response.getBody().getUser());
        assertEquals(1L, response.getBody().getUser().getUserId());
        assertEquals("vyakhya.namdev@example.com", response.getBody().getUser().getEmail());
        assertEquals("Vyakhya", response.getBody().getUser().getFirstName());
        assertEquals("Namdev", response.getBody().getUser().getLastName());
        assertTrue(response.getBody().getUser().isActive());
        verify(userService, times(1)).authenticateUser(authRequestDto);
    }

    @Test
    void authenticateUser_InvalidCredentials_ThrowsUnauthorizedException() {
        when(userService.authenticateUser(any(AuthenticateUserRequestDto.class)))
                .thenThrow(new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED, "Invalid Credentials Provided!"));

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class,
                        () -> userController.authenticateUser(authRequestDto));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid Credentials Provided!", ex.getReason());
        verify(userService, times(1)).authenticateUser(authRequestDto);
    }

    @Test
    void updatePassword_ValidRequest_ReturnsOkResponse() {
        PasswordUpdateRequestDto request = new PasswordUpdateRequestDto();
        request.setEmail("user@example.com");
        request.setOldPassword("OldPass@123");
        request.setNewPassword("NewPass@123");
        request.setConfirmNewPassword("NewPass@123");

        PasswordUpdateResponseDto responseDto = new PasswordUpdateResponseDto();
        responseDto.setMessage("Password updated successfully!");

        when(userService.updatePassword(any(PasswordUpdateRequestDto.class)))
                .thenReturn(responseDto);

        ResponseEntity<PasswordUpdateResponseDto> response =
                userController.updatePassword(request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Password updated successfully!", response.getBody().getMessage());
        verify(userService, times(1)).updatePassword(request);
    }

    @Test
    void updatePassword_InvalidCredentials_ThrowsUnauthorizedException() {
        PasswordUpdateRequestDto request = new PasswordUpdateRequestDto();
        request.setEmail("user@example.com");
        request.setOldPassword("OldPass@123");
        request.setNewPassword("NewPass@123");
        request.setConfirmNewPassword("NewPass@123");

        when(userService.updatePassword(any(PasswordUpdateRequestDto.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid Credentials Provided!"));

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class,
                        () -> userController.updatePassword(request));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid Credentials Provided!", ex.getReason());
        verify(userService, times(1)).updatePassword(request);
    }

    @Test
    void updatePassword_InvalidOldPassword_ThrowsUnauthorizedException() {
        PasswordUpdateRequestDto request = new PasswordUpdateRequestDto();
        request.setEmail("user@example.com");
        request.setOldPassword("WrongPass@123");
        request.setNewPassword("NewPass@123");
        request.setConfirmNewPassword("NewPass@123");

        when(userService.updatePassword(any(PasswordUpdateRequestDto.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid Password Provided!"));

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class,
                        () -> userController.updatePassword(request));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid Password Provided!", ex.getReason());
        verify(userService, times(1)).updatePassword(request);
    }

    @Test
    void updatePassword_PasswordMismatch_ThrowsBadRequestException() {
        PasswordUpdateRequestDto request = new PasswordUpdateRequestDto();
        request.setEmail("user@example.com");
        request.setOldPassword("OldPass@123");
        request.setNewPassword("NewPass@123");
        request.setConfirmNewPassword("DifferentPass@123");

        when(userService.updatePassword(any(PasswordUpdateRequestDto.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "New password and confirm password do not match!"));

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class,
                        () -> userController.updatePassword(request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("New password and confirm password do not match!", ex.getReason());
        verify(userService, times(1)).updatePassword(request);
    }

    @Test
    void updatePassword_SameAsOldPassword_ThrowsBadRequestException() {
        PasswordUpdateRequestDto request = new PasswordUpdateRequestDto();
        request.setEmail("user@example.com");
        request.setOldPassword("OldPass@123");
        request.setNewPassword("OldPass@123");
        request.setConfirmNewPassword("OldPass@123");

        when(userService.updatePassword(any(PasswordUpdateRequestDto.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "New password must be different from the old password!"));

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class,
                        () -> userController.updatePassword(request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("New password must be different from the old password!", ex.getReason());
        verify(userService, times(1)).updatePassword(request);
    }

    @Test
    void updateUser_ValidRequest_ReturnsOkResponse() {
        when(userService.updateUser(eq(1L), any(UserRequestDto.class))).thenReturn(responseDto);

        ResponseEntity<UserResponseDto> response = userController.updateUser(1L, requestDto);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getUserId());
        assertEquals("vyakhya.namdev@example.com", response.getBody().getEmail());
        assertTrue(response.getBody().getActive());
        verify(userService, times(1)).updateUser(1L, requestDto);
    }

    @Test
    void updateUser_UserNotFound_ThrowsIllegalArgumentException() {
        when(userService.updateUser(eq(99L), any(UserRequestDto.class)))
                .thenThrow(new IllegalArgumentException("User not found with id: 99"));

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> userController.updateUser(99L, requestDto));

        assertEquals("User not found with id: 99", ex.getMessage());
        verify(userService, times(1)).updateUser(99L, requestDto);
    }

    @Test
    void updateUser_DuplicateEmail_ThrowsIllegalArgumentException() {
        when(userService.updateUser(eq(1L), any(UserRequestDto.class)))
                .thenThrow(new IllegalArgumentException("Email is already in use!"));

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> userController.updateUser(1L, requestDto));

        assertEquals("Email is already in use!", ex.getMessage());
        verify(userService, times(1)).updateUser(1L, requestDto);
    }

    @Test
    void deleteUser_ValidId_ReturnsOkResponse() {
        when(userService.deleteUser(1L)).thenReturn(responseDto);
        ResponseEntity<UserResponseDto> response = userController.deleteUser(1L);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getUserId());
        assertEquals("vyakhya.namdev@example.com", response.getBody().getEmail());
        verify(userService, times(1)).deleteUser(1L);
    }

    @Test
    void deleteUser_UserNotFound_ThrowsNotFoundException() {
        when(userService.deleteUser(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: 99"));

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> userController.deleteUser(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("User not found with id: 99", ex.getReason());
        verify(userService, times(1)).deleteUser(99L);
    }

    @Test
    void getUser_ValidId_ReturnsOkResponse() {
        when(userService.getUser(1L)).thenReturn(responseDto);
        ResponseEntity<UserResponseDto> response = userController.getUser(1L);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getUserId());
        assertEquals("vyakhya.namdev@example.com", response.getBody().getEmail());
        verify(userService, times(1)).getUser(1L);
    }

    @Test
    void getUser_UserNotFound_ThrowsNotFoundException() {
        when(userService.getUser(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: 99"));

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> userController.getUser(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("User not found with id: 99", ex.getReason());
        verify(userService, times(1)).getUser(99L);
    }

    @Test
    void getAllUsers_ReturnsListOfActiveUsers() {
        List<ActiveUserResponseDto> activeUsers = List.of(
                ActiveUserResponseDto.builder().userId(1L).email("user1@example.com").build(),
                ActiveUserResponseDto.builder().userId(2L).email("user2@example.com").build()
        );
        when(userService.getAllUsers()).thenReturn(activeUsers);
        ResponseEntity<List<ActiveUserResponseDto>> response = userController.getAllUsers();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(1L, response.getBody().get(0).getUserId());
        assertEquals("user1@example.com", response.getBody().get(0).getEmail());
        verify(userService, times(1)).getAllUsers();
    }
}
