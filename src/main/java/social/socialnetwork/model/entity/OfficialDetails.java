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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class OfficialDetails {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(referencedColumnName = "id", nullable = false, unique = true)
  private Users user;

  @Column(nullable = false, unique = true)
  private String employeeCode;

  @Column(nullable = false)
  private String address;

  @Column(length = 100, nullable = false)
  private String city;

  @Column(length = 100, nullable = false)
  private String state;

  @Column(nullable = false)
  private String country;

  @Column(nullable = false)
  private String contactNumber;

  @Column(nullable = false, unique = true)
  private String companyEmail;

  @Column(nullable = false)
  private String companyName;

  @UpdateTimestamp
  @Column(nullable = false)
  private Instant updatedAt;
}
