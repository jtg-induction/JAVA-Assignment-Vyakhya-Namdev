package social.socialnetwork.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import social.socialnetwork.model.dto.AuthenticateUserRequestDto;
import social.socialnetwork.repository.UsersRepository;
import tools.jackson.databind.ObjectMapper;

class UserAuthIntegrationTest extends BaseIntegrationTest {
    @Autowired private ObjectMapper objectMapper;
    @Autowired private DataSeederTest dataSeederTest;
    private final String rawPassword = "Password@123";
    private final String userEmail = "vyakhya.namdev@example.com";

    @BeforeEach
    void setUp() {
        dataSeederTest.seedUser(userEmail, rawPassword);
    }

    @Test
    void authenticateUser_ValidCredentials_ReturnsOkWithTokenAndUserDetails() throws Exception {
        AuthenticateUserRequestDto requestDto = new AuthenticateUserRequestDto();
        requestDto.setEmail("Vyakhya.Namdev@Example.com");
        requestDto.setPassword(rawPassword);

        mockMvc.perform(
                        post("/api/user/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token.key").isNotEmpty())
                .andExpect(jsonPath("$.token." + "expiry_time").isNumber())
                .andExpect(jsonPath("$.user." + "user_id").isNumber())
                .andExpect(jsonPath("$.user.active").value(true))
                .andExpect(jsonPath("$.user.email").value(userEmail))
                .andExpect(jsonPath("$.user." + "first_name").value("Vyakhya"))
                .andExpect(jsonPath("$.user." + "last_name").value("Namdev"))
                .andExpect(jsonPath("$.user." + "last_modified").exists());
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

        mockMvc.perform(post("/api/user/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest());
    }
}
