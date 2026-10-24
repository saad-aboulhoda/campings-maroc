package ma.aboulhoda.campings.messagingservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Starts the whole service on the dev profile (H2 + Flyway) without Eureka or Kafka consumers,
 * which catches wiring and migration mistakes.
 */
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "common.system.listener.enabled=false",
        "spring.cloud.function.definition="
})
class MessagingServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
