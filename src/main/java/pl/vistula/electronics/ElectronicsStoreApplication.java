package pl.vistula.electronics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import pl.vistula.electronics.common.DatabaseUrl;

@SpringBootApplication
@EnableScheduling
public class ElectronicsStoreApplication {

    public static void main(String[] args) {
        DatabaseUrl.applyFromEnvironment();
        SpringApplication.run(ElectronicsStoreApplication.class, args);
    }
}
