package social.socialnetwork.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.Builder;
import social.socialnetwork.constants.StringConstants;

@Data
@Builder
public class OfficialDetailsResponseDto {
    @JsonProperty(StringConstants.EMPLOYEE_CODE)
    private String employeeCode;

    private String address;
    private String city;
    private String state;
    private String country;

    @JsonProperty(StringConstants.COMPANY_CONTACT_NO)
    private String companyContactNo;

    @JsonProperty(StringConstants.COMPANY_CONTACT_EMAIL)
    private String companyContactEmail;

    @JsonProperty(StringConstants.COMPANY_NAME)
    private String companyName;
}
