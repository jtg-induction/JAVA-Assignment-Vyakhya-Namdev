package social.socialnetwork.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "residential_details")
@Getter
@Setter
@NoArgsConstructor
public class ResidentialDetail {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", referencedColumnName = "id", unique = true, nullable = false)
  private User user;

  @Column(name = "address", nullable = false)
  private String address;

  @Column(name = "city", length = 100, nullable = false)
  private String city;

  @Column(name = "state", length = 100, nullable = false)
  private String state;

  @Column(name = "country", nullable = false)
  private String country;

  @Column(name = "contact_number_1", nullable = false)
  private String contactNumber1;

  @Column(name = "contact_number_2")
  private String contactNumber2;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;
}
