package social.socialnetwork.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import social.socialnetwork.model.dto.OfficialDetailsRequestDto;
import social.socialnetwork.model.dto.ResidentialDetailsRequestDto;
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
    @InjectMocks private UserService userService;
    private UserRequestDto requestDto;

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
        requestDto.setPassword("Vyakhya@123");
        requestDto.setActive(true);
        requestDto.setUserDetails(detailsDto);
    }

    @Test
    void createUser_Success() {
        // Arrange (given)
        when(usersRepository.existsByEmail("vyakhya.namdev@example.com")).thenReturn(false);
        when(officialDetailsRepository.existsByEmployeeCode("EMP001")).thenReturn(false);
        when(officialDetailsRepository.existsByCompanyEmail("vyakhya.official@abc.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("Vyakhya@123")).thenReturn("$2a$10$hashedPassword");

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

        ResidentialDetails savedRes = new ResidentialDetails();
        savedRes.setId(1L);
        savedRes.setUser(savedUser);
        savedRes.setAddress("123 Sector 14");

        OfficialDetails savedOff = new OfficialDetails();
        savedOff.setId(1L);
        savedOff.setUser(savedUser);
        savedOff.setEmployeeCode("EMP001");

        when(usersRepository.saveAndFlush(any(Users.class))).thenReturn(savedUser);
        when(residentialDetailsRepository.saveAndFlush(any(ResidentialDetails.class)))
                .thenReturn(savedRes);
        when(officialDetailsRepository.saveAndFlush(any(OfficialDetails.class))).thenReturn(savedOff);

        // Act (when)
        UserResponseDto response = userService.createUser(requestDto);

        // Assert (then)
        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("vyakhya.namdev@example.com", response.getEmail());
        verify(passwordEncoder, times(1)).encode("Vyakhya@123");
        verify(usersRepository, times(1)).saveAndFlush(any(Users.class));
        verify(residentialDetailsRepository, times(1)).saveAndFlush(any(ResidentialDetails.class));
        verify(officialDetailsRepository, times(1)).saveAndFlush(any(OfficialDetails.class));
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
        when(usersRepository.saveAndFlush(any(Users.class)))
                .thenThrow(new DataIntegrityViolationException("Unique index violation occurred"));
        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> userService.createUser(requestDto));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }
}
