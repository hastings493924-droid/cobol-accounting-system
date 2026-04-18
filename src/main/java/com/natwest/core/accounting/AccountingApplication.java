package com.natwest.core.accounting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot entry point for the NatWest accounting service.
 *
 * <p>This service is the Java 17 / Spring Boot 3.x migration target for the
 * legacy COBOL accounting system preserved under {@code /legacy}
 * ({@code main.cob}, {@code operations.cob}, {@code data.cob}).</p>
 */
@SpringBootApplication
public class AccountingApplication {

    /**
     * Boots the Spring application context.
     *
     * @param args command-line arguments forwarded to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(AccountingApplication.class, args);
    }
}
