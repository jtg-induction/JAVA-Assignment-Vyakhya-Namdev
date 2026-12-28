package social.socialnetwork.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import social.socialnetwork.model.entity.OfficialDetails;

public interface OfficialDetailsRepository extends JpaRepository<OfficialDetails, Long> {
    boolean existsByEmployeeCode(String employeeCode);
    boolean existsByCompanyEmail(String companyEmail);
}
