package social.socialnetwork.service;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import social.socialnetwork.mapper.UserMapper;
import social.socialnetwork.model.dto.*;
import social.socialnetwork.model.entity.OfficialDetails;
import social.socialnetwork.model.entity.ResidentialDetails;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.repository.OfficialDetailsRepository;
import social.socialnetwork.repository.ResidentialDetailsRepository;
import social.socialnetwork.repository.UsersRepository;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UsersRepository usersRepository;
    private final OfficialDetailsRepository officialDetailsRepository;
    private final ResidentialDetailsRepository residentialDetailsRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final TokenService tokenService;
    @Value("${jwt.expiration-minutes}")
    private long expirationMinutes;

    @Transactional
    public UserResponseDto createUser(UserRequestDto request){
        String email = request.getEmail().trim().toLowerCase();
        String employeeCode = request.getUserDetails().getOfficialDetails().getEmployeeCode().trim();
        String companyEmail = request.getUserDetails().getOfficialDetails().getCompanyEmail().trim().toLowerCase();

        // Duplicate checks
        if (usersRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User email already exists!");
        }
        if (officialDetailsRepository.existsByCompanyEmail(companyEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Company email already exists!");
        }
        if (officialDetailsRepository.existsByEmployeeCode(employeeCode)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee code already exists!");
        }

        try {
            String encodedPassword = passwordEncoder.encode(request.getPassword());
            Users user = userMapper.toUserEntity(request, encodedPassword);
            user.getResidentialDetails().setUser(user);
            user.getOfficialDetails().setUser(user);
            Users savedUser = usersRepository.saveAndFlush(user);

            log.info("User created successfully");
            return userMapper.toUserResponseDto(savedUser, savedUser.getResidentialDetails(), savedUser.getOfficialDetails());
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, duplicateFeildException(ex));
        }
    }

    public AuthenticateUserResponseDto authenticateUser(AuthenticateUserRequestDto request){
        String email = request.getEmail().trim().toLowerCase();
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid Credentials Provided!"
                ));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid Credentials Provided!"
            );
        }

        String token = tokenService.generateJWTToken(user, expirationMinutes);
        return userMapper.toAuthenticateUserResponseDto(user, token, expirationMinutes);
    }

    @Transactional
    public PasswordUpdateResponseDto updatePassword(PasswordUpdateRequestDto request) {
        String email = request.getEmail().trim().toLowerCase();
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid Credentials Provided!"
                ));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid Password Provided!"
            );
        }

        String newPassword = request.getNewPassword();
        String confirmNewPassword = request.getConfirmNewPassword();
        if (!newPassword.equals(confirmNewPassword)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "New password and confirm password do not match!"
            );
        }

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "New password must be different from the old password!"
            );
        }

        String hashedNewPassword = passwordEncoder.encode(newPassword);
        user.setPassword(hashedNewPassword);
        usersRepository.save(user);

        log.info("User password updated successfully");
        PasswordUpdateResponseDto response = new PasswordUpdateResponseDto();
        response.setMessage("Password updated successfully!");
        return response;
    }

    private String duplicateFeildException(DataIntegrityViolationException ex){
        String message = ex.getMostSpecificCause().getMessage();

        if (message != null) {
            message = message.toLowerCase();
            if (message.contains("company_contact_email")) {
                return "Company email already exists!";
            }
            if (message.contains("employee_code")) {
                return "Employee code already exists!";
            }
            if (message.contains("email")) {
                return "User email already exists!";
            }
        }
        return "Duplicate entry found!";
    }

    @Transactional
    public UserResponseDto updateUser(Long userId, UserRequestDto request) {
        log.info("Starting user update for userId: {}", userId);
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User update failed, user not found with id: {}", userId);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "User not found with id: " + userId);
                });

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (usersRepository.existsByEmail(request.getEmail())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Email is already in use!");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getActive() != null) {
            user.setIsActive(request.getActive());
        }

        // Updating UserDetails
        if (request.getUserDetails() != null) {
            updateUserDetails(user, request.getUserDetails());
        }

        Users savedUser = usersRepository.save(user);
        log.info("Successfully updated user for userId: {}", savedUser.getId());
        return userMapper.toUserResponseDto(
                savedUser, savedUser.getResidentialDetails(), savedUser.getOfficialDetails());
    }

    private void updateUserDetails(Users user, UserDetailsRequestDto request) {
        log.debug("Updating user details for userId: {}", user.getId());
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getAge() != null) user.setAge(request.getAge());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getMaritalStatus() != null) user.setMaritalStatus(request.getMaritalStatus());
        if (request.getResidentialDetails() != null) {
            updateResidentialDetails(user, request.getResidentialDetails());
        }
        if (request.getOfficialDetails() != null) {
            updateOfficialDetails(user, request.getOfficialDetails());
        }
    }

    private void updateResidentialDetails(Users user, ResidentialDetailsRequestDto request) {
        log.debug("Updating residential details for userId: {}", user.getId());
        ResidentialDetails res = user.getResidentialDetails();

        if (request.getAddress() != null) res.setAddress(request.getAddress());
        if (request.getCity() != null) res.setCity(request.getCity());
        if (request.getState() != null) res.setState(request.getState());
        if (request.getCountry() != null) res.setCountry(request.getCountry());
        if (request.getContactNumber1() != null) res.setContactNumber1(request.getContactNumber1());
        if (request.getContactNumber2() != null) res.setContactNumber2(request.getContactNumber2());
    }

    private void updateOfficialDetails(Users user, OfficialDetailsRequestDto request) {
        log.debug("Updating official details for userId: {}", user.getId());
        OfficialDetails off = user.getOfficialDetails();

        if (request.getEmployeeCode() != null) off.setEmployeeCode(request.getEmployeeCode());
        if (request.getAddress() != null) off.setAddress(request.getAddress());
        if (request.getCity() != null) off.setCity(request.getCity());
        if (request.getState() != null) off.setState(request.getState());
        if (request.getCountry() != null) off.setCountry(request.getCountry());
        if (request.getCompanyContactNumber() != null) off.setContactNumber(request.getCompanyContactNumber());
        if (request.getCompanyEmail() != null) off.setCompanyEmail(request.getCompanyEmail());
        if (request.getCompanyName() != null) off.setCompanyName(request.getCompanyName());
    }

    @Transactional
    public UserResponseDto deleteUser(Long userId) {
        log.info("Started user deletion for userId: {}", userId);
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User deletion failed, user not found with id: {}", userId);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "User not found with id: " + userId);
                });

        // Mapping to response DTO before deleting
        UserResponseDto response = userMapper.toUserResponseDto(
                user, user.getResidentialDetails(), user.getOfficialDetails());

        usersRepository.delete(user);
        log.info("Successfully deleted user and associated details for userId: {}", userId);
        return response;
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUser(Long userId){
        log.info("Started fetching user details with id: {}", userId);
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> {
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "User not found with id: " + userId);
                });
        log.info("Successsfully user details fetched with user id: {}", userId);
        return userMapper.toUserResponseDto(
                user, user.getResidentialDetails(), user.getOfficialDetails()
        );
    }

    @Transactional(readOnly = true)
    public List<ActiveUserResponseDto> getAllUsers() {
        log.info("Fetching all active users from database");
        List<Users> users = usersRepository.findAllByIsActiveTrue();
        List<ActiveUserResponseDto> activeUsers = userMapper.toActiveUserResponseList(users);
        log.info("Found {} active users", activeUsers.size());
        return activeUsers;
    }
}
