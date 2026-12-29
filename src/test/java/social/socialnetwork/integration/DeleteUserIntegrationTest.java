package social.socialnetwork.integration;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.repository.OfficialDetailsRepository;
import social.socialnetwork.repository.ResidentialDetailsRepository;
import social.socialnetwork.repository.UsersRepository;

class DeleteUserIntegrationTest extends BaseIntegrationTest {
    private static final String ENDPOINT = "/api/user/{id}";
    @Autowired private UsersRepository usersRepository;
    @Autowired private ResidentialDetailsRepository residentialDetailsRepository;
    @Autowired private OfficialDetailsRepository officialDetailsRepository;
    @Autowired private DataSeederTest testDataSeeder;
    private Users seededUser;

    @BeforeEach
    void setUp() {
        seededUser = testDataSeeder.seedDefaultUser();
    }

    @Test
    @WithMockUser
    void deleteUser_ValidId_ReturnsOkAndDeletesUserWithDetails() throws Exception {
        Long userId = seededUser.getId();
        Long resId = seededUser.getResidentialDetails().getId();
        Long offId = seededUser.getOfficialDetails().getId();
        mockMvc.perform(delete(ENDPOINT, userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(userId))
                .andExpect(jsonPath("$.email").value("vyakhya.namdev@example.com"))
                .andExpect(jsonPath("$.active").value(true));

        assertTrue(usersRepository.findById(userId).isEmpty());
        assertTrue(residentialDetailsRepository.findById(resId).isEmpty());
        assertTrue(officialDetailsRepository.findById(offId).isEmpty());
    }

    @Test
    @WithMockUser
    void deleteUser_UserNotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(delete(ENDPOINT, 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUser_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(delete(ENDPOINT, seededUser.getId()))
                .andExpect(status().isUnauthorized());
    }
}
