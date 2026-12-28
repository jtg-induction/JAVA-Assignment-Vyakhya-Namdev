package social.socialnetwork.model.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResidentialDetailsResponseDto {
    private String address;
    private String city;
    private String state;
    private String country;

    private String contactNo1;

    private String contactNo2;
}
