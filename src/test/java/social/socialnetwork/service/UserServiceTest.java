package social.socialnetwork.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import social.socialnetwork.mapper.UserMapper;
import social.socialnetwork.model.dto.AuthenticateUserRequestDto;
import social.socialnetwork.model.dto.AuthenticateUserResponseDto;
import social.socialnetwork.model.dto.AuthenticationUserDetailsResponseDto;
import social.socialnetwork.model.dto.OfficialDetailsRequestDto;
import social.socialnetwork.model.dto.PasswordUpdateRequestDto;
import social.socialnetwork.model.dto.PasswordUpdateResponseDto;
import social.socialnetwork.model.dto.ResidentialDetailsRequestDto;
import social.socialnetwork.model.dto.TokenReponseDto;
import social.socialnetwork.model.dto.UserDetailsRequestDto;
import social.socialnetwork.model.dto.UserRequestDto;
import social.socialnetwork.model.dto.UserResponseDto;
import social.socialnetwork.model.entity.OfficialDetails;
import social.socialnetwork.model.entity.ResidentialDetails;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.model.enums.Gender;
import social.socialnetwork.model.enums.MaritalStatus;
import social.socialnetwork.repository.OfficialDetailsRepository;
import social.socialnetwork.repository.ResidentialDetailsRepository;
import social.socialnetwork.repository.UsersRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock private UsersRepository usersRepository;
    @Mock private ResidentialDetailsRepository residentialDetailsRepository;
    @Mock private OfficialDetailsRepository officialDetailsRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserMapper userMapper;
    @Mock private TokenService tokenService;
    @InjectMocks private UserService userService;
    private UserRequestDto requestDto;
    private AuthenticateUserRequestDto authRequestDto;
    private PasswordUpdateRequestDto passwordUpdateRequestDto;
    private Users existingUser;
    private final long expirationMinutes = 60L;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(userService, "expirationMinutes", expirationMinutes);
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
        requestDto.setPassword("Vyakhya@123");
        requestDto.setActive(true);
        requestDto.setUserDetails(detailsDto);

        authRequestDto = new AuthenticateUserRequestDto();
        authRequestDto.setEmail("  Vyakhya.Namdev@Example.com  ");
        authRequestDto.setPassword("Vyakhya@123");

        passwordUpdateRequestDto = new PasswordUpdateRequestDto();
        passwordUpdateRequestDto.setEmail("  Vyakhya.Namdev@Example.com  ");
        passwordUpdateRequestDto.setOldPassword("Vyakhya@123");
        passwordUpdateRequestDto.setNewPassword("NewVyakhya@123");
        passwordUpdateRequestDto.setConfirmNewPassword("NewVyakhya@123");

        existingUser = new Users();
        existingUser.setId(1L);
        existingUser.setEmail("vyakhya.namdev@example.com");
        existingUser.setPassword("$2a$10$hashedPassword");
        existingUser.setIsActive(true);
        existingUser.setFirstName("Vyakhya");
        existingUser.setLastName("Namdev");
        existingUser.setUpdatedAt(Instant.now());
    }

    @Test
    void createUser_Success() {
        // Arrange (given)
        when(usersRepository.existsByEmail("vyakhya.namdev@example.com")).thenReturn(false);
        when(officialDetailsRepository.existsByEmployeeCode("EMP001")).thenReturn(false);
        when(officialDetailsRepository.existsByCompanyEmail("vyakhya.official@abc.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("Vyakhya@123")).thenReturn("$2a$10$hashedPassword");

        ResidentialDetails savedRes = new ResidentialDetails();
        savedRes.setId(1L);
        savedRes.setAddress("123 Sector 14");

        OfficialDetails savedOff = new OfficialDetails();
        savedOff.setId(1L);
        savedOff.setEmployeeCode("EMP001");

        Users savedUser = new Users();
        savedUser.setId(1L);
        savedUser.setEmail("vyakhya.namdev@example.com");
        savedUser.setIsActive(true);
        savedUser.setFirstName("Vyakhya");
        savedUser.setLastName("Namdev");
        savedUser.setAge(24);
        savedUser.setGender(Gender.FEMALE);
        savedUser.setMaritalStatus(MaritalStatus.SINGLE);
        savedUser.setUpdatedAt(Instant.now());
        savedUser.setResidentialDetails(savedRes);
        savedUser.setOfficialDetails(savedOff);
        savedRes.setUser(savedUser);
        savedOff.setUser(savedUser);

        UserResponseDto expectedResponse = mock(UserResponseDto.class);
        when(expectedResponse.getUserId()).thenReturn(1L);
        when(expectedResponse.getEmail()).thenReturn("vyakhya.namdev@example.com");

        when(userMapper.toUserEntity(requestDto, "$2a$10$hashedPassword")).thenReturn(savedUser);
        when(usersRepository.saveAndFlush(any(Users.class))).thenReturn(savedUser);
        when(userMapper.toUserResponseDto(savedUser, savedRes, savedOff))
                .thenReturn(expectedResponse);

        // Act (when)
        UserResponseDto response = userService.createUser(requestDto);

        // Assert (then)
        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("vyakhya.namdev@example.com", response.getEmail());
        verify(passwordEncoder, times(1)).encode("Vyakhya@123");
        verify(usersRepository, times(1)).saveAndFlush(any(Users.class));
        verify(userMapper, times(1)).toUserResponseDto(savedUser, savedRes, savedOff);
    }

    @Test
    void createUser_DuplicateEmail_ThrowsConflict() {
        when(usersRepository.existsByEmail("vyakhya.namdev@example.com")).thenReturn(true);
        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> userService.createUser(requestDto));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(usersRepository, never()).saveAndFlush(any(Users.class));
    }

    @Test
    void createUser_DuplicateCompanyEmail_ThrowsConflict() {
        when(officialDetailsRepository.existsByCompanyEmail("vyakhya.official@abc.com")).thenReturn(true);
        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> userService.createUser(requestDto));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(usersRepository, never()).saveAndFlush(any(Users.class));
    }

    @Test
    void createUser_DuplicateEmployeeCode_ThrowsConflict() {
        when(officialDetailsRepository.existsByEmployeeCode("EMP001")).thenReturn(true);
        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> userService.createUser(requestDto));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(usersRepository, never()).saveAndFlush(any(Users.class));
    }

    // two threads passing existsBy... -checks at the same time
    @Test
    void createUser_ConcurrentDuplicateInsert_ThrowsConflict() {
        when(usersRepository.existsByEmail(any())).thenReturn(false);
        when(officialDetailsRepository.existsByEmployeeCode(any())).thenReturn(false);
        when(officialDetailsRepository.existsByCompanyEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hashed");

        Users userEntity = new Users();
        userEntity.setResidentialDetails(new ResidentialDetails());
        userEntity.setOfficialDetails(new OfficialDetails());

        when(userMapper.toUserEntity(requestDto, "hashed")).thenReturn(userEntity);
        when(usersRepository.saveAndFlush(any(Users.class)))
                .thenThrow(new DataIntegrityViolationException("Unique index violation occurred"));
        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> userService.createUser(requestDto));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void authenticateUser_Success() {
        String normalizedEmail = "vyakhya.namdev@example.com";
        String mockToken = "mock.jwt.token";

        TokenReponseDto tokenDto = new TokenReponseDto();
        tokenDto.setKey(mockToken);
        tokenDto.setExpiryTime(expirationMinutes);

        AuthenticationUserDetailsResponseDto userDetailsDto = new AuthenticationUserDetailsResponseDto();
        userDetailsDto.setUserId(1L);
        userDetailsDto.setActive(true);
        userDetailsDto.setEmail(normalizedEmail);
        userDetailsDto.setFirstName("Vyakhya");
        userDetailsDto.setLastName("Namdev");
        userDetailsDto.setLastModified(existingUser.getUpdatedAt());

        AuthenticateUserResponseDto expectedResponse =
                AuthenticateUserResponseDto.builder()
                        .token(tokenDto)
                        .user(userDetailsDto)
                        .build();

        when(usersRepository.findByEmail(normalizedEmail)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("Vyakhya@123", "$2a$10$hashedPassword")).thenReturn(true);
        when(tokenService.generateJWTToken(existingUser, expirationMinutes)).thenReturn(mockToken);
        when(userMapper.toAuthenticateUserResponseDto(existingUser, mockToken, expirationMinutes))
                .thenReturn(expectedResponse);

        AuthenticateUserResponseDto response = userService.authenticateUser(authRequestDto);
        assertNotNull(response);
        assertNotNull(response.getToken());
        assertEquals(mockToken, response.getToken().getKey());
        assertEquals(expirationMinutes, response.getToken().getExpiryTime());
        assertNotNull(response.getUser());
        assertEquals(1L, response.getUser().getUserId());
        assertEquals(normalizedEmail, response.getUser().getEmail());
        assertEquals("Vyakhya", response.getUser().getFirstName());
        assertEquals("Namdev", response.getUser().getLastName());
        assertTrue(response.getUser().isActive());
        verify(usersRepository, times(1)).findByEmail(normalizedEmail);
        verify(passwordEncoder, times(1)).matches("Vyakhya@123", "$2a$10$hashedPassword");
        verify(tokenService, times(1)).generateJWTToken(existingUser, expirationMinutes);
        verify(userMapper, times(1))
                .toAuthenticateUserResponseDto(existingUser, mockToken, expirationMinutes);
    }

    @Test
    void authenticateUser_UserNotFound_ThrowsUnauthorized() {
        String normalizedEmail = "vyakhya.namdev@example.com";
        when(usersRepository.findByEmail(normalizedEmail)).thenReturn(Optional.empty());

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class,
                        () -> userService.authenticateUser(authRequestDto));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid Credentials Provided!", ex.getReason());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(tokenService, never()).generateJWTToken(any(), anyLong());
        verify(userMapper, never()).toAuthenticateUserResponseDto(any(), anyString(), anyLong());
    }

    @Test
    void authenticateUser_InvalidPassword_ThrowsUnauthorized() {
        String normalizedEmail = "vyakhya.namdev@example.com";
        when(usersRepository.findByEmail(normalizedEmail)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("Vyakhya@123", "$2a$10$hashedPassword")).thenReturn(false);

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class,
                        () -> userService.authenticateUser(authRequestDto));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid Credentials Provided!", ex.getReason());
        verify(tokenService, never()).generateJWTToken(any(), anyLong());
        verify(userMapper, never()).toAuthenticateUserResponseDto(any(), anyString(), anyLong());
    }

    @Test
    void updatePassword_Success() {
        String normalizedEmail = "vyakhya.namdev@example.com";
        when(usersRepository.findByEmail(normalizedEmail)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("Vyakhya@123", "$2a$10$hashedPassword")).thenReturn(true);
        when(passwordEncoder.matches("NewVyakhya@123", "$2a$10$hashedPassword")).thenReturn(false);
        when(passwordEncoder.encode("NewVyakhya@123")).thenReturn("$2a$10$newHashedPassword");

        PasswordUpdateResponseDto response = userService.updatePassword(passwordUpdateRequestDto);

        assertNotNull(response);
        assertEquals("Password updated successfully!", response.getMessage());
        assertEquals("$2a$10$newHashedPassword", existingUser.getPassword());
        verify(usersRepository, times(1)).findByEmail(normalizedEmail);
        verify(passwordEncoder, times(1)).matches("Vyakhya@123", "$2a$10$hashedPassword");
        verify(passwordEncoder, times(1)).matches("NewVyakhya@123", "$2a$10$hashedPassword");
        verify(passwordEncoder, times(1)).encode("NewVyakhya@123");
        verify(usersRepository, times(1)).save(existingUser);
    }

    @Test
    void updatePassword_UserNotFound_ThrowsUnauthorized() {
        String normalizedEmail = "vyakhya.namdev@example.com";
        when(usersRepository.findByEmail(normalizedEmail)).thenReturn(Optional.empty());

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class,
                        () -> userService.updatePassword(passwordUpdateRequestDto));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid Credentials Provided!", ex.getReason());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(passwordEncoder, never()).encode(anyString());
        verify(usersRepository, never()).save(any(Users.class));
    }

    @Test
    void updatePassword_InvalidOldPassword_ThrowsUnauthorized() {
        String normalizedEmail = "vyakhya.namdev@example.com";
        when(usersRepository.findByEmail(normalizedEmail)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("Vyakhya@123", "$2a$10$hashedPassword")).thenReturn(false);

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class,
                        () -> userService.updatePassword(passwordUpdateRequestDto));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid Password Provided!", ex.getReason());
        verify(passwordEncoder, never()).encode(anyString());
        verify(usersRepository, never()).save(any(Users.class));
    }

    @Test
    void updatePassword_PasswordMismatch_ThrowsBadRequest() {
        String normalizedEmail = "vyakhya.namdev@example.com";
        passwordUpdateRequestDto.setConfirmNewPassword("Different@123");
        when(usersRepository.findByEmail(normalizedEmail)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("Vyakhya@123", "$2a$10$hashedPassword")).thenReturn(true);

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class,
                        () -> userService.updatePassword(passwordUpdateRequestDto));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("New password and confirm password do not match!", ex.getReason());
        verify(passwordEncoder, never()).encode(anyString());
        verify(usersRepository, never()).save(any(Users.class));
    }

    @Test
    void updatePassword_SameAsOldPassword_ThrowsBadRequest() {
        String normalizedEmail = "vyakhya.namdev@example.com";
        passwordUpdateRequestDto.setNewPassword("Vyakhya@123");
        passwordUpdateRequestDto.setConfirmNewPassword("Vyakhya@123");
        when(usersRepository.findByEmail(normalizedEmail)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("Vyakhya@123", "$2a$10$hashedPassword")).thenReturn(true);

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class,
                        () -> userService.updatePassword(passwordUpdateRequestDto));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("New password must be different from the old password!", ex.getReason());
        verify(passwordEncoder, never()).encode(anyString());
        verify(usersRepository, never()).save(any(Users.class));
    }
}
