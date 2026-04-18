package com.natwest.core.accounting;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Sanity test verifying that the Spring application context loads.
 */
@SpringBootTest
class AccountingApplicationTests {

    /**
     * Ensures the Spring context is wired correctly with the current bean graph.
     */
    @Test
    void contextLoads() {
        // Intentionally empty: @SpringBootTest will fail this test if the
        // application context cannot be bootstrapped.
    }
}
