package social.socialnetwork.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.repository.UsersRepository;

class GetAllUsersIntegrationTest extends BaseIntegrationTest {
    @Autowired private UsersRepository usersRepository;
    @Autowired private DataSeederTest testDataSeeder;
    private Users seededUser;

    @BeforeEach
    void setUp() {
        seededUser = testDataSeeder.seedDefaultUser();
    }

    @Test
    @WithMockUser
    void getAllUsers_ReturnsOnlyActiveUsers() throws Exception {
        Users secondActiveUser = testDataSeeder.seedUser("active.user@example.com", "Active@123");
        Users inactiveUser = testDataSeeder.seedUser("inactive.user@example.com", "Inactive@123");
        inactiveUser.setIsActive(false);
        usersRepository.saveAndFlush(inactiveUser);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.user_id == " + seededUser.getId() + " && @.email == 'vyakhya.namdev@example.com')]").exists())
                .andExpect(jsonPath("$[?(@.user_id == " + secondActiveUser.getId() + " && @.email == 'active.user@example.com')]").exists())
                .andExpect(jsonPath("$[?(@.email == 'inactive.user@example.com')]").doesNotExist());
    }

    @Test
    void getAllUsers_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }
}
