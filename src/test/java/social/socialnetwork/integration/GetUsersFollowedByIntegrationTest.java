package social.socialnetwork.integration;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import social.socialnetwork.model.entity.Users;

class GetUsersFollowedByIntegrationTest extends BaseIntegrationTest {
    private static final String ENDPOINT = "/api/getUsersFollowedBy/{userId}";
    @Autowired private DataSeederTest testDataSeeder;
    private Users seededUser;
    private Users targetUser1;
    private Users targetUser2;

    @BeforeEach
    void setUp() {
        seededUser = testDataSeeder.seedDefaultUser();
        targetUser1 = testDataSeeder.seedUser("target1@example.com", "Pass@123");
        targetUser2 = testDataSeeder.seedUser("target2@example.com", "Pass@123");
    }

    @Test
    @WithMockUser
    void getUsersFollowedBy_WithExistingFollows_ReturnsOkAndFollowingIds() throws Exception {
        testDataSeeder.seedFollows(seededUser, List.of(targetUser1, targetUser2));
        mockMvc.perform(get(ENDPOINT, seededUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(seededUser.getId()))
                .andExpect(jsonPath("$.following_ids", hasSize(2)))
                .andExpect(jsonPath("$.following_ids",
                        containsInAnyOrder(targetUser1.getId().intValue(), targetUser2.getId().intValue())))
                .andExpect(jsonPath("$.follower_ids").doesNotExist());
    }

    @Test
    @WithMockUser
    void getUsersFollowedBy_NoFollows_ReturnsEmptyList() throws Exception {
        mockMvc.perform(get(ENDPOINT, seededUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(seededUser.getId()))
                .andExpect(jsonPath("$.following_ids", hasSize(0)))
                .andExpect(jsonPath("$.follower_ids").doesNotExist());
    }

    @Test
    @WithMockUser
    void getUsersFollowedBy_UserNotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(get(ENDPOINT, 99999L))
                .andExpect(status().isNotFound());
    }
}
