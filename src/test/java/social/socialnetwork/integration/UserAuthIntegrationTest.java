package social.socialnetwork.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import social.socialnetwork.constants.StringConstants;
import social.socialnetwork.model.dto.AuthenticateUserRequestDto;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.model.enums.Gender;
import social.socialnetwork.model.enums.MaritalStatus;
import social.socialnetwork.repository.UsersRepository;
import tools.jackson.databind.ObjectMapper;

class UserAuthIntegrationTest extends BaseIntegrationTest {
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UsersRepository usersRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    private final String rawPassword = "Password@123";
    private final String userEmail = "vyakhya.namdev@example.com";

    @BeforeEach
    void setUp() {
        Users user = new Users();
        user.setEmail(userEmail);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setIsActive(true);
        user.setFirstName("Vyakhya");
        user.setLastName("Namdev");
        user.setAge(24);
        user.setGender(Gender.FEMALE);
        user.setMaritalStatus(MaritalStatus.SINGLE);
        usersRepository.saveAndFlush(user);
    }

    @Test
    void authenticateUser_ValidCredentials_ReturnsOkWithTokenAndUserDetails() throws Exception {
        AuthenticateUserRequestDto requestDto = new AuthenticateUserRequestDto();
        requestDto.setEmail("Vyakhya.Namdev@Example.com");
        requestDto.setPassword(rawPassword);

        mockMvc.perform(
                        post("/api/user/auth")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token.key").isNotEmpty())
                .andExpect(jsonPath("$.token." + StringConstants.EXPIRY_TIME).isNumber())
                .andExpect(jsonPath("$.user." + StringConstants.USER_ID).isNumber())
                .andExpect(jsonPath("$.user.active").value(true))
                .andExpect(jsonPath("$.user.email").value(userEmail))
                .andExpect(jsonPath("$.user." + StringConstants.FIRST_NAME).value("Vyakhya"))
                .andExpect(jsonPath("$.user." + StringConstants.LAST_NAME).value("Namdev"))
                .andExpect(jsonPath("$.user." + StringConstants.LAST_MODIFIED).exists());
    }

    @Test
    void authenticateUser_UserNotFound_ReturnsUnauthorized() throws Exception {
        AuthenticateUserRequestDto requestDto = new AuthenticateUserRequestDto();
        requestDto.setEmail("nonexistent@example.com");
        requestDto.setPassword(rawPassword);

        mockMvc.perform(post("/user/auth")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticateUser_InvalidPassword_ReturnsUnauthorized() throws Exception {
        AuthenticateUserRequestDto requestDto = new AuthenticateUserRequestDto();
        requestDto.setEmail(userEmail);
        requestDto.setPassword("WrongPassword@123");

        mockMvc.perform(post("/user/auth")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticateUser_InvalidRequestBody_ReturnsBadRequest() throws Exception {
        AuthenticateUserRequestDto requestDto = new AuthenticateUserRequestDto();
        requestDto.setEmail("");
        requestDto.setPassword("");

        mockMvc.perform(post("/api/user/auth")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest());
    }
}
