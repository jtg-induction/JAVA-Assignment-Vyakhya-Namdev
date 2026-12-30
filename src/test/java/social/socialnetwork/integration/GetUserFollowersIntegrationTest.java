package social.socialnetwork.integration;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import social.socialnetwork.model.entity.Users;

class GetUserFollowersIntegrationTest extends BaseIntegrationTest {
    private static final String ENDPOINT = "/api/getUserFollowers/{userId}";
    @Autowired private DataSeederTest testDataSeeder;
    private Users targetUser;
    private Users follower1;
    private Users follower2;

    @BeforeEach
    void setUp() {
        targetUser = testDataSeeder.seedDefaultUser();
        follower1 = testDataSeeder.seedUser("follower1@example.com", "Pass@123");
        follower2 = testDataSeeder.seedUser("follower2@example.com", "Pass@123");
    }

    @Test
    @WithMockUser
    void getUserFollowers_WithExistingFollowers_ReturnsOkAndFollowerIds() throws Exception {
        testDataSeeder.seedFollow(follower1, targetUser);
        testDataSeeder.seedFollow(follower2, targetUser);
        mockMvc.perform(get(ENDPOINT, targetUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(targetUser.getId()))
                .andExpect(jsonPath("$.follower_ids", hasSize(2)))
                .andExpect(jsonPath("$.follower_ids",
                        containsInAnyOrder(follower1.getId().intValue(), follower2.getId().intValue())))
                .andExpect(jsonPath("$.following_ids").doesNotExist());
    }

    @Test
    @WithMockUser
    void getUserFollowers_NoFollowers_ReturnsEmptyList() throws Exception {
        mockMvc.perform(get(ENDPOINT, targetUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(targetUser.getId()))
                .andExpect(jsonPath("$.follower_ids", hasSize(0)))
                .andExpect(jsonPath("$.following_ids").doesNotExist());
    }

    @Test
    @WithMockUser
    void getUserFollowers_UserNotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(get(ENDPOINT, 99999L))
                .andExpect(status().isNotFound());
    }
}
