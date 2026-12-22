package social.socialnetwork.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.repository.OfficialDetailsRepository;
import social.socialnetwork.repository.ResidentialDetailsRepository;
import social.socialnetwork.repository.UsersRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CreateUserTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private UsersRepository usersRepository;
    @Autowired private ResidentialDetailsRepository residentialDetailsRepository;
    @Autowired private OfficialDetailsRepository officialDetailsRepository;

    private String buildRequestJson(String email, String employeeCode, String companyEmail) {
        return """
            {
              "email": "%s",
              "password": "Password@123",
              "active": true,
              "user_details": {
                "first_name": "Vyakhya",
                "last_name": "Namdev",
                "age": 24,
                "gender": "FEMALE",
                "martial_status": "SINGLE",
                "residential_details": {
                  "address": "123 Sector 14, DLF Colony",
                  "city": "Gurugram",
                  "state": "Haryana",
                  "country": "India",
                  "contact_no_1": "+919876543210",
                  "contact_no_2": "+919812345678"
                },
                "official_details": {
                  "employee_code": "%s",
                  "address": "Tower B, Cyber Hub",
                  "city": "Gurugram",
                  "state": "Haryana",
                  "country": "India",
                  "company_contact_no": "+911244567890",
                  "company_contact_email": "%s",
                  "company_name": "ABC"
                }
              }
            }
            """.formatted(email, employeeCode, companyEmail);
    }

    @Test
    void createUser_Success() throws Exception {
        String email = "vyakhya.user@example.com";
        String empCode = "EMP_INT_001";
        String companyEmail = "vyakhya.user@abc.com";

        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestJson(email, empCode, companyEmail)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user_id").isNumber())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.user_details.first_name").value("Vyakhya"))
                .andExpect(jsonPath("$.user_details.official_details.employee_code").value(empCode));

        // Verify that data was persisted across all 3 tables
        assertTrue(usersRepository.existsByEmail(email));
        assertTrue(officialDetailsRepository.existsByEmployeeCode(empCode));
        assertTrue(officialDetailsRepository.existsByCompanyEmail(companyEmail));
        assertEquals(1, residentialDetailsRepository.count());

        // Verify password was hashed
        Users savedUser = usersRepository.findAll().stream()
                .filter(user -> user.getEmail().equals(email))
                .findFirst()
                .orElseThrow();
        assertTrue(savedUser.getPassword().startsWith("$2a$"));
    }

    @Test
    void createUser_DuplicateEmail_Returns409() throws Exception {
        String first = buildRequestJson("dup@example.com", "EMP_INT_002", "first@abc.com");
        String second = buildRequestJson("dup@example.com", "EMP_INT_003", "second@abc.com");
        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(first))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(second))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void createUser_DuplicateEmployeeCode_Returns409() throws Exception {
        String first = buildRequestJson("user1@example.com", "EMP_DUP_01", "user1@abc.com");
        String second = buildRequestJson("user2@example.com", "EMP_DUP_01", "user2@abc.com");
        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(first))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(second))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void createUser_DuplicateCompanyEmail_Returns409() throws Exception {
        String first = buildRequestJson("companyuser1@example.com", "EMP_C_01", "same.company@abc.com");
        String second = buildRequestJson("companyuser2@example.com", "EMP_C_02", "same.company@abc.com");
        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(first))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(second))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void createUser_InvalidPayload_Returns400() throws Exception {
        String invalidJson = buildRequestJson("not-an-email", "EMP_BAD_01", "bad@abc.com");

        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}
