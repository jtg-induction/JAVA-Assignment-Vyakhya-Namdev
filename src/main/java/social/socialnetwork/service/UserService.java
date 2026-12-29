package social.socialnetwork.service;

import jakarta.transaction.Transactional;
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
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.repository.OfficialDetailsRepository;
import social.socialnetwork.repository.ResidentialDetailsRepository;
import social.socialnetwork.repository.UsersRepository;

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
}
