package social.socialnetwork.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import social.socialnetwork.model.dto.OfficialDetailsRequestDto;
import social.socialnetwork.model.dto.ResidentialDetailsRequestDto;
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
}
