package pl.wsb.narciarnia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Punkt startowy aplikacji.
 *
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
public class NarciarniaApplication {

    public static void main(String[] args) {
        SpringApplication.run(NarciarniaApplication.class, args);
    }
}
