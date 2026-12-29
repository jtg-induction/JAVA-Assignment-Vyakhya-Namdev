package social.socialnetwork.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import social.socialnetwork.model.entity.Users;

class GetUserByIdIntegrationTest extends BaseIntegrationTest {
    @Autowired private DataSeederTest testDataSeeder;
    private Users seededUser;

    @BeforeEach
    void setUp() {
        seededUser = testDataSeeder.seedDefaultUser();
    }

    @Test
    @WithMockUser
    void getUser_ValidId_ReturnsOkWithUserDetails() throws Exception {
        mockMvc.perform(get("/api/users/{id}", seededUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(seededUser.getId()))
                .andExpect(jsonPath("$.email").value("vyakhya.namdev@example.com"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @WithMockUser
    void getUser_UserNotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/users/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void getUser_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/users/{id}", seededUser.getId()))
                .andExpect(status().isUnauthorized());
    }
}
