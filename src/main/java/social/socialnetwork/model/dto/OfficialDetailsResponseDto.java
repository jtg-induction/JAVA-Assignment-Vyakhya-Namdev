package social.socialnetwork.model.dto;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class OfficialDetailsResponseDto {
    private String employeeCode;

    private String address;
    private String city;
    private String state;
    private String country;

    private String companyContactNo;

    private String companyContactEmail;

    private String companyName;
}
