package social.socialnetwork.integration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import social.socialnetwork.model.entity.OfficialDetails;
import social.socialnetwork.model.entity.ResidentialDetails;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.model.entity.UserFollowers;
import social.socialnetwork.model.entity.UserFollowersId;
import social.socialnetwork.model.enums.Gender;
import social.socialnetwork.model.enums.MaritalStatus;
import social.socialnetwork.repository.UserFollowersRepository;
import social.socialnetwork.repository.UsersRepository;

import java.util.List;

@Component
public class DataSeederTest {
    @Autowired private UsersRepository usersRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private UserFollowersRepository userFollowersRepository;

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

                    ResidentialDetails res = new ResidentialDetails();
                    res.setAddress("123 Sector 14");
                    res.setCity("Gurugram");
                    res.setState("Haryana");
                    res.setCountry("India");
                    res.setContactNumber1("+919876543210");
                    res.setContactNumber2("+919812345678");
                    res.setUser(user);
                    user.setResidentialDetails(res);

                    OfficialDetails off = new OfficialDetails();
                    off.setEmployeeCode("EMP-" + System.nanoTime());
                    off.setAddress("Tower B, Cyber Hub");
                    off.setCity("Gurugram");
                    off.setState("Haryana");
                    off.setCountry("India");
                    off.setContactNumber("+911244567890");
                    off.setCompanyEmail("official." + email);
                    off.setCompanyName("ABC");
                    off.setUser(user);
                    user.setOfficialDetails(off);

                    return usersRepository.saveAndFlush(user);
                });
    }

    public UserFollowers seedFollow(Users user, Users following) {
        UserFollowersId id = new UserFollowersId();
        id.setUserId(user.getId());
        id.setFollowingId(following.getId());
        return userFollowersRepository.findById(id)
                .orElseGet(() -> {
                    UserFollowers follow = new UserFollowers();
                    follow.setId(id);
                    follow.setUser(user);
                    follow.setFollowing(following);
                    return userFollowersRepository.saveAndFlush(follow);
                });
    }

    public void seedFollows(Users user, List<Users> followingList) {
        for (Users target : followingList) {
            seedFollow(user, target);
        }
    }
}
