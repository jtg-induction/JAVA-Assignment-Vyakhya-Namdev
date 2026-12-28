package social.socialnetwork;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import social.socialnetwork.config.TestcontainerConfig;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainerConfig.class)
class SocialnetworkApplicationTests {

  @Test
  void contextLoads() {}
}
