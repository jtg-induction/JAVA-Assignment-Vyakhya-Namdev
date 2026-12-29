package social.socialnetwork.integration;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.repository.UsersRepository;

class UpdateUserIntegrationTest extends BaseIntegrationTest {
    private static final String ENDPOINT = "/api/user/{id}";
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UsersRepository usersRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private DataSeederTest testDataSeeder;
    private Users seededUser;

    @BeforeEach
    void setUp() {
        seededUser = testDataSeeder.seedDefaultUser();
    }

    @Test
    @WithMockUser
    void updateUser_PartialUpdate_ReturnsOkAndUpdatesOnlyProvidedFields() throws Exception {
        Map<String, Object> residentialDetails = new HashMap<>();
        residentialDetails.put("city", "Pune");
        residentialDetails.put("state", "Maharashtra");

        Map<String, Object> userDetails = new HashMap<>();
        userDetails.put("age", 28);
        userDetails.put("residential_details", residentialDetails);
        Map<String, Object> payload = new HashMap<>();
        payload.put("user_details", userDetails);

        mockMvc.perform(put(ENDPOINT, seededUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(seededUser.getId()))
                .andExpect(jsonPath("$.email").value("vyakhya.namdev@example.com"));

        Users updatedUser = usersRepository.findById(seededUser.getId()).orElseThrow();
        assertEquals(28, updatedUser.getAge());
        assertEquals("Pune", updatedUser.getResidentialDetails().getCity());
        assertEquals("Maharashtra", updatedUser.getResidentialDetails().getState());
        assertEquals("Vyakhya", updatedUser.getFirstName());
        assertEquals("123 Sector 14", updatedUser.getResidentialDetails().getAddress());
        assertEquals("ABC", updatedUser.getOfficialDetails().getCompanyName());
        assertTrue(updatedUser.getIsActive());
    }

    @Test
    @WithMockUser
    void updateUser_FullUpdate_ReturnsOkAndUpdatesAllFieldsInDb() throws Exception {
        Map<String, Object> residentialDetails = new HashMap<>();
        residentialDetails.put("address", "12A Koramangala");
        residentialDetails.put("city", "Bengaluru");
        residentialDetails.put("state", "Karnataka");
        residentialDetails.put("country", "India");
        residentialDetails.put("contact_number1", "+919999999991");
        residentialDetails.put("contact_number2", "+919999999992");

        Map<String, Object> officialDetails = new HashMap<>();
        officialDetails.put("employee_code", "EMP999");
        officialDetails.put("address", "Manyata Tech Park");
        officialDetails.put("city", "Bengaluru");
        officialDetails.put("state", "Karnataka");
        officialDetails.put("country", "India");
        officialDetails.put("company_contact_number", "+918041234567");
        officialDetails.put("company_email", "vyakhya.new@xyztech.com");
        officialDetails.put("company_name", "XYZ Tech");

        Map<String, Object> userDetails = new HashMap<>();
        userDetails.put("first_name", "Vyakhya Updated");
        userDetails.put("last_name", "Sharma");
        userDetails.put("age", 26);
        userDetails.put("gender", "FEMALE");
        userDetails.put("marital_status", "MARRIED");
        userDetails.put("residential_details", residentialDetails);
        userDetails.put("official_details", officialDetails);

        Map<String, Object> payload = new HashMap<>();
        payload.put("email", "vyakhya.updated@example.com");
        payload.put("password", "NewPassword@123");
        payload.put("active", false);
        payload.put("user_details", userDetails);

        mockMvc.perform(put(ENDPOINT, seededUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(seededUser.getId()))
                .andExpect(jsonPath("$.email").value("vyakhya.updated@example.com"))
                .andExpect(jsonPath("$.active").value(false));

        Users updatedUser = usersRepository.findById(seededUser.getId()).orElseThrow();
        assertEquals("vyakhya.updated@example.com", updatedUser.getEmail());
        assertTrue(passwordEncoder.matches("NewPassword@123", updatedUser.getPassword()));
        assertFalse(updatedUser.getIsActive());
        assertEquals("Vyakhya Updated", updatedUser.getFirstName());
        assertEquals("Sharma", updatedUser.getLastName());
        assertEquals(26, updatedUser.getAge());
        assertEquals("Bengaluru", updatedUser.getResidentialDetails().getCity());
        assertEquals("EMP999", updatedUser.getOfficialDetails().getEmployeeCode());
        assertEquals("XYZ Tech", updatedUser.getOfficialDetails().getCompanyName());
    }

    @Test
    @WithMockUser
    void updateUser_InvalidEmailFormat_ReturnsBadRequest() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("email", "not-an-email");

        mockMvc.perform(put(ENDPOINT, seededUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updateUser_InvalidContactNumber_ReturnsBadRequest() throws Exception {
        Map<String, Object> residentialDetails = new HashMap<>();
        residentialDetails.put("contact_number1", "12345");

        Map<String, Object> userDetails = new HashMap<>();
        userDetails.put("residential_details", residentialDetails);
        Map<String, Object> payload = new HashMap<>();
        payload.put("user_details", userDetails);

        mockMvc.perform(put(ENDPOINT, seededUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updateUser_DuplicateEmail_ReturnsConflict() throws Exception {
        testDataSeeder.seedUser("vyakhya.user@example.com", "Other@123");
        Map<String, Object> payload = new HashMap<>();
        payload.put("email", "vyakhya.user@example.com");

        mockMvc.perform(put(ENDPOINT, seededUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser
    void updateUser_UserNotFound_ReturnsNotFound() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("email", "vyakhya.email@example.com");

        mockMvc.perform(put(ENDPOINT, 99999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isNotFound());
    }
}
