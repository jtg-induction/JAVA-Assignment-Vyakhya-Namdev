package social.socialnetwork.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import social.socialnetwork.constants.StringConstants;
import social.socialnetwork.mapper.UserMapper;
import social.socialnetwork.model.dto.*;
import social.socialnetwork.model.entity.OfficialDetails;
import social.socialnetwork.model.entity.ResidentialDetails;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.repository.OfficialDetailsRepository;
import social.socialnetwork.repository.ResidentialDetailsRepository;
import social.socialnetwork.repository.UsersRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UsersRepository usersRepository;
    private final OfficialDetailsRepository officialDetailsRepository;
    private final ResidentialDetailsRepository residentialDetailsRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JwtEncoder jwtEncoder;
    @Value("${jwt.expiration-minutes}")
    private long expirationMinutes;

    @Transactional
    public UserResponseDto createUser(UserRequestDto request){
        String email = request.getEmail().trim().toLowerCase();
        String employeeCode = request.getUserDetails().getOfficialDetails().getEmployeeCode().trim();
        String companyEmail = request.getUserDetails().getOfficialDetails().getCompanyEmail().trim().toLowerCase();

        // Duplicate checks
        if (usersRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, StringConstants.DUPLICATE_EMAIL);
        }
        if (officialDetailsRepository.existsByCompanyEmail(companyEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, StringConstants.COMPANY_DUPLICATE_EMAIL);
        }
        if (officialDetailsRepository.existsByEmployeeCode(employeeCode)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, StringConstants.DUPLICATE_EMPLOYEE_CODE);
        }

        try {
            String encodedPassword = passwordEncoder.encode(request.getPassword());
            Users user = userMapper.toUserEntity(request, encodedPassword);
            user.getResidentialDetails().setUser(user);
            user.getOfficialDetails().setUser(user);
            Users savedUser = usersRepository.saveAndFlush(user);
            return userMapper.toUserResponseDto(savedUser, savedUser.getResidentialDetails(), savedUser.getOfficialDetails());
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, duplicateFeildException(ex));
        }
    }

    public AuthenticateUserResponseDto authenticateUser(AuthenticateUserRequestDto request){
        String email = request.getEmail().trim().toLowerCase();
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, StringConstants.INVALID_CREDENTIALS
                ));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, StringConstants.INVALID_CREDENTIALS
            );
        }

        Instant now = Instant.now();
        Instant expiresAt = now.plus(expirationMinutes, ChronoUnit.MINUTES);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("self")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim(StringConstants.USER_ID, user.getId())
                .claim(StringConstants.ACTIVE, user.getIsActive())
                .build();
        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
        return mapAuthenticationResponse(user, token);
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
}
