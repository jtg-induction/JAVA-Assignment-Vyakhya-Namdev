package social.socialnetwork.integration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.model.enums.Gender;
import social.socialnetwork.model.enums.MaritalStatus;
import social.socialnetwork.repository.UsersRepository;

@Component
public class DataSeederTest {
    @Autowired private UsersRepository usersRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    public Users seedDefaultUser() {
        return seedUser("vyakhya.namdev@example.com", "Vyakhya@123");
    }

    public Users seedUser(String email, String rawPassword) {
        return usersRepository.findByEmail(email)
                .orElseGet(() -> {
                    Users user = new Users();
                    user.setEmail(email);
                    user.setPassword(passwordEncoder.encode(rawPassword));
                    user.setIsActive(true);
                    user.setFirstName("Vyakhya");
                    user.setLastName("Namdev");
                    user.setAge(24);
                    user.setGender(Gender.FEMALE);
                    user.setMaritalStatus(MaritalStatus.SINGLE);
                    return usersRepository.saveAndFlush(user);
                });
    }
}
