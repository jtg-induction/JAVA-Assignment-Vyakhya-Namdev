package social.socialnetwork.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import tools.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import social.socialnetwork.constants.StringConstants;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.repository.UsersRepository;

class PasswordUpdateIntegrationTest extends BaseIntegrationTest {
    private static final String ENDPOINT = "/api/user/update-password";
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UsersRepository usersRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private DataSeederTest testDataSeeder;

    @BeforeEach
    void setUp() {
        testDataSeeder.seedDefaultUser();
    }

    private Map<String, String> buildPayload(
            String email, String oldPassword, String newPassword, String confirmNewPassword) {
        Map<String, String> payload = new HashMap<>();
        payload.put("email", email);
        payload.put(StringConstants.OLD_PASSWORD, oldPassword);
        payload.put(StringConstants.NEW_PASSWORD, newPassword);
        payload.put(StringConstants.CONFIRM_NEW_PASSWORD, confirmNewPassword);
        return payload;
    }

    @Test
    @WithMockUser
    void updatePassword_ValidRequest_ReturnsOkAndUpdatesPasswordInDb() throws Exception {
        Map<String, String> payload =
                buildPayload(
                        "Vyakhya.Namdev@Example.com",
                        "Vyakhya@123",
                        "NewVyakhya@123",
                        "NewVyakhya@123");

        mockMvc.perform(post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(StringConstants.PASSWORD_UPDATED));
        Users updatedUser = usersRepository.findByEmail("vyakhya.namdev@example.com").orElseThrow();
        assertTrue(passwordEncoder.matches("NewVyakhya@123", updatedUser.getPassword()));
    }

    @Test
    @WithMockUser
    void updatePassword_UserNotFound_ReturnsUnauthorized() throws Exception {
        Map<String, String> payload =
                buildPayload(
                        "nonexistent@example.com",
                        "Vyakhya@123",
                        "NewVyakhya@123",
                        "NewVyakhya@123");

        mockMvc.perform(post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void updatePassword_InvalidOldPassword_ReturnsUnauthorized() throws Exception {
        Map<String, String> payload =
                buildPayload(
                        "vyakhya.namdev@example.com",
                        "WrongPass@123",
                        "NewVyakhya@123",
                        "NewVyakhya@123");

        mockMvc.perform(post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void updatePassword_PasswordMismatch_ReturnsBadRequest() throws Exception {
        Map<String, String> payload =
                buildPayload(
                        "vyakhya.namdev@example.com",
                        "Vyakhya@123",
                        "NewVyakhya@123",
                        "Different@123");

        mockMvc.perform(post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updatePassword_SameAsOldPassword_ReturnsBadRequest() throws Exception {
        Map<String, String> payload =
                buildPayload(
                        "vyakhya.namdev@example.com",
                        "Vyakhya@123",
                        "Vyakhya@123",
                        "Vyakhya@123");

        mockMvc.perform(post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updatePassword_InvalidEmailFormat_ReturnsBadRequest() throws Exception {
        Map<String, String> payload =
                buildPayload(
                        "not-an-email",
                        "Vyakhya@123",
                        "NewVyakhya@123",
                        "NewVyakhya@123");

        mockMvc.perform(post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest());
    }
}
