package social.socialnetwork.model.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "official_details")
@Getter
@Setter
@NoArgsConstructor
public class OfficialDetail {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false, unique = true)
  private User user;

  @Column(name = "employee_code", nullable = false, unique = true)
  private String employeeCode;

  @Column(name = "address", nullable = false)
  private String address;

  @Column(name = "city", length = 100, nullable = false)
  private String city;

  @Column(name = "state", length = 100, nullable = false)
  private String state;

  @Column(name = "country", nullable = false)
  private String country;

  @Column(name = "contact_number", nullable = false)
  private String contactNumber;

  @Column(name = "company_email", nullable = false, unique = true)
  private String email;

  @Column(name = "company_name", nullable = false)
  private String companyName;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;
}
