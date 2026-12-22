package social.socialnetwork.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import social.socialnetwork.model.dto.UserRequestDto;
import social.socialnetwork.model.dto.UserResponseDto;
import social.socialnetwork.repository.OfficialDetailsRepository;
import social.socialnetwork.repository.ResidentialDetailsRepository;
import social.socialnetwork.repository.UsersRepository;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UsersRepository usersRepository;
    private final OfficialDetailsRepository officialDetailsRepository;
    private final ResidentialDetailsRepository residentialDetailsRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDto createUser(UserRequestDto request){

    }
}
