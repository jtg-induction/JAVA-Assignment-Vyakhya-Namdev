package social.socialnetwork.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import social.socialnetwork.model.dto.*;
import social.socialnetwork.model.entity.Users;
import social.socialnetwork.model.entity.ResidentialDetails;
import social.socialnetwork.model.entity.OfficialDetails;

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
}
