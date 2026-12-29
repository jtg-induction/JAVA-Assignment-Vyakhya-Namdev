package social.socialnetwork.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import social.socialnetwork.model.dto.*;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.model.entity.ResidentialDetails;
import social.socialnetwork.model.entity.OfficialDetails;

import social.socialnetwork.model.dto.UserRequestDto;
import social.socialnetwork.model.dto.ResidentialDetailsRequestDto;
import social.socialnetwork.model.dto.OfficialDetailsRequestDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "password", source = "encodedPassword")
    @Mapping(target = "isActive", source = "request.active")
    @Mapping(target = "firstName", source = "request.userDetails.firstName")
    @Mapping(target = "lastName", source = "request.userDetails.lastName")
    @Mapping(target = "age", source = "request.userDetails.age")
    @Mapping(target = "gender", source = "request.userDetails.gender")
    @Mapping(target = "maritalStatus", source = "request.userDetails.maritalStatus")
    @Mapping(target = "residentialDetails", source = "request.userDetails.residentialDetails")
    @Mapping(target = "officialDetails", source = "request.userDetails.officialDetails")
    Users toUserEntity(UserRequestDto request, String encodedPassword);

    @Mapping(target = "contactNumber", source = "companyContactNumber")
    OfficialDetails toOfficialEntity(OfficialDetailsRequestDto request);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "active", source = "user.isActive")
    @Mapping(target = "lastModified", source = "user.updatedAt")
    @Mapping(target = "userDetails", expression = "java(toUserDetailsResponseDto(user, res, off))")
    UserResponseDto toUserResponseDto(Users user, ResidentialDetails res, OfficialDetails off);

    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "age", source = "user.age")
    @Mapping(target = "gender", source = "user.gender")
    @Mapping(target = "maritalStatus", source = "user.maritalStatus")
    @Mapping(target = "residentialDetails", source = "res")
    @Mapping(target = "officialDetails", source = "off")
    UserDetailsResponseDto toUserDetailsResponseDto(Users user, ResidentialDetails res, OfficialDetails off);

    @Mapping(target = "contactNo1", source = "contactNumber1")
    @Mapping(target = "contactNo2", source = "contactNumber2")
    ResidentialDetailsResponseDto toResidentialResponseDto(ResidentialDetails res);

    @Mapping(target = "companyContactNo", source = "contactNumber")
    @Mapping(target = "companyContactEmail", source = "companyEmail")
    OfficialDetailsResponseDto toOfficialResponseDto(OfficialDetails off);

    @Mapping(target = "token", expression = "java(toTokenResponseDto(token, expirationMinutes))")
    @Mapping(target = "user", source = "user")
    AuthenticateUserResponseDto toAuthenticateUserResponseDto(Users user, String token, long expirationMinutes);

    @Mapping(target = "key", source = "token")
    @Mapping(target = "expiryTime", source = "expirationMinutes")
    TokenReponseDto toTokenResponseDto(String token, long expirationMinutes);

    @Mapping(target = "userId", source = "id")
    @Mapping(target = "active", source = "isActive")
    @Mapping(target = "lastModified", source = "updatedAt")
    AuthenticationUserDetailsResponseDto toAuthenticationUserDetailsResponseDto(Users user);

    @Mapping(target = "userId", source = "id")
    ActiveUserResponseDto toActiveUserResponse(Users user);

    List<ActiveUserResponseDto> toActiveUserResponseList(List<Users> users);
}
