package com.natwest.core.data;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link AccountDataService}.
 *
 * <p>These tests validate functional parity with the legacy COBOL
 * {@code DataProgram} ({@code data.cob}), covering:</p>
 * <ul>
 *   <li>Default and custom construction</li>
 *   <li>READ operation ({@link AccountDataService#readBalance()})</li>
 *   <li>WRITE operation ({@link AccountDataService#writeBalance(BigDecimal)})</li>
 *   <li>Null-safety guards</li>
 *   <li>The read-modify-write cycle used by the operations layer</li>
 * </ul>
 */
class AccountDataServiceTest {

    // ------------------------------------------------------------------ //
    //  Construction
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("Construction")
    class ConstructionTests {

        @Test
        @DisplayName("Default constructor sets opening balance to 1000.00")
        void defaultConstructorSetsOpeningBalance() {
            AccountDataService service = new AccountDataService();
            assertEquals(new BigDecimal("1000.00"), service.readBalance());
        }

        @Test
        @DisplayName("Parameterised constructor sets custom opening balance")
        void parameterisedConstructorSetsCustomBalance() {
            AccountDataService service = new AccountDataService(new BigDecimal("5000.00"));
            assertEquals(new BigDecimal("5000.00"), service.readBalance());
        }

        @Test
        @DisplayName("Parameterised constructor with zero balance")
        void parameterisedConstructorZeroBalance() {
            AccountDataService service = new AccountDataService(BigDecimal.ZERO);
            assertEquals(BigDecimal.ZERO, service.readBalance());
        }

        @Test
        @DisplayName("Parameterised constructor rejects null")
        void parameterisedConstructorRejectsNull() {
            assertThrows(IllegalArgumentException.class,
                    () -> new AccountDataService(null));
        }
    }

    // ------------------------------------------------------------------ //
    //  readBalance (COBOL READ equivalent)
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("readBalance()")
    class ReadBalanceTests {

        @Test
        @DisplayName("Returns the current balance without modifying it")
        void readDoesNotMutateBalance() {
            AccountDataService service = new AccountDataService();
            BigDecimal first = service.readBalance();
            BigDecimal second = service.readBalance();
            assertEquals(first, second);
        }

        @Test
        @DisplayName("Never returns null")
        void readNeverReturnsNull() {
            AccountDataService service = new AccountDataService();
            assertNotNull(service.readBalance());
        }
    }

    // ------------------------------------------------------------------ //
    //  writeBalance (COBOL WRITE equivalent)
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("writeBalance()")
    class WriteBalanceTests {

        @Test
        @DisplayName("Overwrites balance with the supplied value")
        void writeUpdatesBalance() {
            AccountDataService service = new AccountDataService();
            service.writeBalance(new BigDecimal("2500.50"));
            assertEquals(new BigDecimal("2500.50"), service.readBalance());
        }

        @Test
        @DisplayName("Allows writing zero balance")
        void writeZeroBalance() {
            AccountDataService service = new AccountDataService();
            service.writeBalance(BigDecimal.ZERO);
            assertEquals(BigDecimal.ZERO, service.readBalance());
        }

        @Test
        @DisplayName("Allows writing a large balance within PIC 9(6)V99 range")
        void writeLargeBalance() {
            AccountDataService service = new AccountDataService();
            BigDecimal maxCobol = new BigDecimal("999999.99");
            service.writeBalance(maxCobol);
            assertEquals(maxCobol, service.readBalance());
        }

        @Test
        @DisplayName("Rejects null amount")
        void writeRejectsNull() {
            AccountDataService service = new AccountDataService();
            assertThrows(IllegalArgumentException.class,
                    () -> service.writeBalance(null));
        }

        @Test
        @DisplayName("Multiple writes — last write wins")
        void multipleWritesLastWins() {
            AccountDataService service = new AccountDataService();
            service.writeBalance(new BigDecimal("100.00"));
            service.writeBalance(new BigDecimal("200.00"));
            service.writeBalance(new BigDecimal("300.00"));
            assertEquals(new BigDecimal("300.00"), service.readBalance());
        }
    }

    // ------------------------------------------------------------------ //
    //  Read-Modify-Write cycle (mirrors operations.cob pattern)
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("Read-Modify-Write cycle")
    class ReadModifyWriteTests {

        @Test
        @DisplayName("Credit: read balance, add amount, write back")
        void creditCycle() {
            AccountDataService service = new AccountDataService();
            BigDecimal current = service.readBalance();
            BigDecimal credited = current.add(new BigDecimal("250.00"));
            service.writeBalance(credited);
            assertEquals(new BigDecimal("1250.00"), service.readBalance());
        }

        @Test
        @DisplayName("Debit: read balance, subtract amount, write back")
        void debitCycle() {
            AccountDataService service = new AccountDataService();
            BigDecimal current = service.readBalance();
            BigDecimal debited = current.subtract(new BigDecimal("300.00"));
            service.writeBalance(debited);
            assertEquals(new BigDecimal("700.00"), service.readBalance());
        }

        @Test
        @DisplayName("Sequential credit then debit matches expected result")
        void sequentialCreditThenDebit() {
            AccountDataService service = new AccountDataService();

            // Credit 500
            BigDecimal afterCredit = service.readBalance().add(new BigDecimal("500.00"));
            service.writeBalance(afterCredit);

            // Debit 200
            BigDecimal afterDebit = service.readBalance().subtract(new BigDecimal("200.00"));
            service.writeBalance(afterDebit);

            assertEquals(new BigDecimal("1300.00"), service.readBalance());
        }
    }
}
