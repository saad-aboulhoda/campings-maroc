package ma.aboulhoda.campings.reservationservice.system.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Kept apart from the application class so that test slices (@DataJpaTest, @WebMvcTest) do not pick it up.
 */
@Configuration
@EnableScheduling
@EnableFeignClients(basePackages = "ma.aboulhoda.campings.common.client")
@EnableJpaRepositories(basePackages = {"ma.aboulhoda.campings.reservationservice", "ma.aboulhoda.campings.common.outbox"})
@EntityScan(basePackages = {"ma.aboulhoda.campings.reservationservice", "ma.aboulhoda.campings.common.outbox"})
public class ApplicationConfig {
}
