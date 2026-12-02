package @PACKAGE@.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Map;

/** Starts the server as a Spring Boot application. */
@SpringBootApplication(proxyBeanMethods = false)
public class ServerLauncher {

    /**
     * Starts Spring Boot and lets the TenIO starter open the configured listeners.
     *
     * @param args Spring Boot command-line properties
     */
    public static void main(String[] args) {
        var application = new SpringApplication(ServerLauncher.class);
        application.setDefaultProperties(Map.of("tenio.enabled", true, "tenio.config", "config/server.xml"));
        application.run(args);
    }
}
