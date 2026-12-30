package social.socialnetwork.integration;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.repository.UserFollowersRepository;
import tools.jackson.databind.ObjectMapper;

class UserFollowIntegrationTest extends BaseIntegrationTest {
    private static final String ENDPOINT = "/api/updateUserFollowingList/{userId}";
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserFollowersRepository userFollowersRepository;
    @Autowired private DataSeederTest testDataSeeder;
    private Users seededUser;
    private Users targetUser1;
    private Users targetUser2;
    private Users targetUser3;

    @BeforeEach
    void setUp() {
        seededUser = testDataSeeder.seedDefaultUser();
        targetUser1 = testDataSeeder.seedUser("target1@example.com", "Pass@123");
        targetUser2 = testDataSeeder.seedUser("target2@example.com", "Pass@123");
        targetUser3 = testDataSeeder.seedUser("target3@example.com", "Pass@123");
    }

    @Test
    @WithMockUser
    void updateUserFollowingList_AddNewFollows_ReturnsOkAndSavesInDb() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("following_ids", List.of(targetUser1.getId(), targetUser2.getId()));

        mockMvc.perform(post(ENDPOINT, seededUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(seededUser.getId()))
                .andExpect(jsonPath("$.message").value("Following list updated successfully"));
        Set<Long> savedFollowingIds = getFollowingIdsForUser(seededUser.getId());
        assertEquals(Set.of(targetUser1.getId(), targetUser2.getId()), savedFollowingIds);
    }

    @Test
    @WithMockUser
    void updateUserFollowingList_ModifyExistingFollows_RemovesOldAndAddsNew() throws Exception {
        testDataSeeder.seedFollows(seededUser, List.of(targetUser1, targetUser2));
        Map<String, Object> updatePayload = new HashMap<>();
        updatePayload.put("following_ids", List.of(targetUser2.getId(), targetUser3.getId()));

        mockMvc.perform(post(ENDPOINT, seededUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(seededUser.getId()));

        Set<Long> savedFollowingIds = getFollowingIdsForUser(seededUser.getId());
        assertEquals(Set.of(targetUser2.getId(), targetUser3.getId()), savedFollowingIds);
        assertFalse(savedFollowingIds.contains(targetUser1.getId()));
    }

    @Test
    @WithMockUser
    void updateUserFollowingList_EmptyList_UnfollowsEveryone() throws Exception {
        testDataSeeder.seedFollows(seededUser, List.of(targetUser1, targetUser2));
        Map<String, Object> emptyPayload = new HashMap<>();
        emptyPayload.put("following_ids", List.of());

        mockMvc.perform(post(ENDPOINT, seededUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emptyPayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(seededUser.getId()))
                .andExpect(jsonPath("$.message").value("All following users removed successfully"));

        assertTrue(getFollowingIdsForUser(seededUser.getId()).isEmpty());
    }

    @Test
    @WithMockUser
    void updateUserFollowingList_NullList_ReturnsBadRequest() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("following_ids", null);
        mockMvc.perform(post(ENDPOINT, seededUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updateUserFollowingList_UserNotFound_ReturnsNotFound() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("following_ids", List.of(targetUser1.getId()));
        mockMvc.perform(post(ENDPOINT, 99999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isNotFound());
    }

    private Set<Long> getFollowingIdsForUser(Long userId) {
        return userFollowersRepository.findAll().stream()
                .filter(uf -> uf.getId().getUserId().equals(userId))
                .map(uf -> uf.getId().getFollowingId())
                .collect(Collectors.toSet());
    }
}
