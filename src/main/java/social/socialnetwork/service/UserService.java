package social.socialnetwork.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import social.socialnetwork.constants.StringConstants;
import social.socialnetwork.model.dto.*;
import social.socialnetwork.model.entity.OfficialDetails;
import social.socialnetwork.model.entity.ResidentialDetails;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.repository.OfficialDetailsRepository;
import social.socialnetwork.repository.ResidentialDetailsRepository;
import social.socialnetwork.repository.UsersRepository;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UsersRepository usersRepository;
    private final OfficialDetailsRepository officialDetailsRepository;
    private final ResidentialDetailsRepository residentialDetailsRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDto createUser(UserRequestDto request){
        String email = request.getEmail().trim().toLowerCase();
        String employeeCode = request.getUserDetails().getOfficialDetails().getEmployeeCode();
        String companyEmail = request.getUserDetails().getOfficialDetails().getCompanyEmail();

        try {
            // duplicates checks
            if (usersRepository.existsByEmail(email)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, StringConstants.DUPLICATE_EMAIL);
            }
            if (officialDetailsRepository.existsByCompanyEmail(companyEmail)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, StringConstants.COMPANY_DUPLICATE_EMAIL);
            }
            if (officialDetailsRepository.existsByEmployeeCode(employeeCode)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, StringConstants.DUPLICATE_EMPLOYEE_CODE);
            }

            // Save User Details
            Users user = new Users();
            String hashedPassword = passwordEncoder.encode(request.getPassword());
            user.setEmail(email);
            user.setPassword(hashedPassword);
            user.setIsActive(request.getActive());
            user.setFirstName(request.getUserDetails().getFirstName());
            user.setLastName(request.getUserDetails().getLastName());
            user.setAge(request.getUserDetails().getAge());
            user.setGender(request.getUserDetails().getGender());
            user.setMaritalStatus(request.getUserDetails().getMaritalStatus());
            Users savedUser = usersRepository.saveAndFlush(user);

            // Save Residential Details
            ResidentialDetailsRequestDto residentialReq =
                    request.getUserDetails().getResidentialDetails();
            ResidentialDetails residential = new ResidentialDetails();
            residential.setUser(savedUser);
            residential.setAddress(residentialReq.getAddress());
            residential.setCity(residentialReq.getCity());
            residential.setState(residentialReq.getState());
            residential.setCountry(residentialReq.getCountry());
            residential.setContactNumber1(residentialReq.getContactNumber1());
            residential.setContactNumber2(residentialReq.getContactNumber2());
            ResidentialDetails savedResidentialDetails = residentialDetailsRepository.saveAndFlush(residential);

            // Save Official Details
            OfficialDetailsRequestDto officialReq =
                    request.getUserDetails().getOfficialDetails();
            OfficialDetails official = new OfficialDetails();
            official.setUser(savedUser);
            official.setAddress(officialReq.getAddress());
            official.setCity(officialReq.getCity());
            official.setEmployeeCode(officialReq.getEmployeeCode());
            official.setCountry(officialReq.getCountry());
            official.setState(officialReq.getState());
            official.setContactNumber(officialReq.getCompanyContactNumber());
            official.setCompanyEmail(companyEmail);
            official.setCompanyName(officialReq.getCompanyName());
            OfficialDetails savedOfficialDetails = officialDetailsRepository.saveAndFlush(official);

            return mapCreateUserResponse(savedUser, savedResidentialDetails, savedOfficialDetails);
        }catch(DataIntegrityViolationException ex){
            throw new ResponseStatusException(HttpStatus.CONFLICT, duplicateFeildException(ex));
        }
    }

    private String duplicateFeildException(DataIntegrityViolationException ex){
        String message = ex.getMostSpecificCause().getMessage();

        if (message != null) {
            message = message.toLowerCase();
            if (message.contains(StringConstants.COMPANY_CONTACT_EMAIL)) {
                return StringConstants.COMPANY_DUPLICATE_EMAIL;
            }
            if (message.contains(StringConstants.EMPLOYEE_CODE)) {
                return StringConstants.DUPLICATE_EMPLOYEE_CODE;
            }
            if (message.contains(StringConstants.EMAIL)) {
                return StringConstants.DUPLICATE_EMAIL;
            }
        }
        return StringConstants.DUPLICATE_ENTRY_FOUND;
    }

    private UserResponseDto mapCreateUserResponse(Users user, ResidentialDetails res, OfficialDetails off) {
        return UserResponseDto.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .active(user.getIsActive())
                .lastModified(user.getUpdatedAt())
                .userDetails(
                        UserDetailsResponseDto.builder()
                                .firstName(user.getFirstName())
                                .lastName(user.getLastName())
                                .age(user.getAge())
                                .gender(user.getGender())
                                .maritalStatus(user.getMaritalStatus())
                                .residentialDetails(
                                        ResidentialDetailsResponseDto.builder()
                                                .address(res.getAddress())
                                                .city(res.getCity())
                                                .state(res.getState())
                                                .country(res.getCountry())
                                                .contactNo1(res.getContactNumber1())
                                                .contactNo2(res.getContactNumber2())
                                                .build())
                                .officialDetails(
                                        OfficialDetailsResponseDto.builder()
                                                .employeeCode(off.getEmployeeCode())
                                                .address(off.getAddress())
                                                .city(off.getCity())
                                                .state(off.getState())
                                                .country(off.getCountry())
                                                .companyContactNo(off.getContactNumber())
                                                .companyContactEmail(off.getCompanyEmail())
                                                .companyName(off.getCompanyName())
                                                .build())
                                .build())
                .build();
    }
}
