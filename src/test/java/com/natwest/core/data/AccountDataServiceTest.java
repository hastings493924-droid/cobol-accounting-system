package com.natwest.core.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link AccountDataService}.
 */
class AccountDataServiceTest {

    private AccountDataService service;

    @BeforeEach
    void setUp() {
        service = new AccountDataService();
    }

    @Test
    @DisplayName("readBalance returns the COBOL default 1000.00 on a fresh service")
    void readBalanceReturnsDefaultBalance() {
        assertEquals(new BigDecimal("1000.00"), service.readBalance());
        assertEquals(AccountDataService.DEFAULT_BALANCE, service.readBalance());
    }

    @Test
    @DisplayName("writeBalance persists the supplied amount for subsequent reads")
    void writeBalancePersistsValue() {
        service.writeBalance(new BigDecimal("2500.50"));
        assertEquals(new BigDecimal("2500.50"), service.readBalance());
    }

    @Test
    @DisplayName("writeBalance normalises to scale 2 using HALF_UP rounding")
    void writeBalanceNormalisesScale() {
        service.writeBalance(new BigDecimal("10"));
        assertEquals(new BigDecimal("10.00"), service.readBalance());
        assertEquals(2, service.readBalance().scale());

        service.writeBalance(new BigDecimal("99.999"));
        assertEquals(new BigDecimal("100.00"), service.readBalance());

        service.writeBalance(new BigDecimal("1.234"));
        assertEquals(new BigDecimal("1.23"), service.readBalance());
    }

    @Test
    @DisplayName("writeBalance accepts zero as a valid balance")
    void writeBalanceAcceptsZero() {
        service.writeBalance(BigDecimal.ZERO);
        assertEquals(new BigDecimal("0.00"), service.readBalance());
    }

    @Test
    @DisplayName("writeBalance accepts the PIC 9(6)V99 maximum 999999.99")
    void writeBalanceAcceptsMaximumBoundary() {
        service.writeBalance(new BigDecimal("999999.99"));
        assertEquals(new BigDecimal("999999.99"), service.readBalance());
    }

    @Test
    @DisplayName("writeBalance rejects null input")
    void writeBalanceRejectsNull() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.writeBalance(null));
        assertTrue(ex.getMessage().toLowerCase().contains("null"));
    }

    @Test
    @DisplayName("writeBalance rejects negative amounts")
    void writeBalanceRejectsNegative() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.writeBalance(new BigDecimal("-0.01")));
        assertTrue(ex.getMessage().toLowerCase().contains("negative"));

        // Balance must be unchanged after a rejected write.
        assertEquals(AccountDataService.DEFAULT_BALANCE, service.readBalance());
    }

    @Test
    @DisplayName("writeBalance rejects amounts exceeding PIC 9(6)V99 range")
    void writeBalanceRejectsOverflow() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.writeBalance(new BigDecimal("1000000.00")));
        assertTrue(ex.getMessage().contains("PIC 9(6)V99"));

        assertEquals(AccountDataService.DEFAULT_BALANCE, service.readBalance());
    }

    @Test
    @DisplayName("rounding to scale 2 can push a value into overflow territory")
    void writeBalanceRejectsValueThatRoundsIntoOverflow() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.writeBalance(new BigDecimal("999999.999")));
    }

    @Test
    @DisplayName("Multiple writes behave as a last-write-wins ledger")
    void writeBalanceLastWriteWins() {
        service.writeBalance(new BigDecimal("500.00"));
        service.writeBalance(new BigDecimal("750.25"));
        service.writeBalance(new BigDecimal("123.45"));
        assertEquals(new BigDecimal("123.45"), service.readBalance());
    }

    @Test
    @DisplayName("Each new service instance starts from the COBOL default balance")
    void newInstancesAreIndependent() {
        AccountDataService other = new AccountDataService();
        service.writeBalance(new BigDecimal("42.00"));

        assertNotSame(service, other);
        assertEquals(new BigDecimal("42.00"), service.readBalance());
        assertEquals(AccountDataService.DEFAULT_BALANCE, other.readBalance());
    }

    @Test
    @DisplayName("Published constants match the legacy COBOL field definition")
    void constantsMatchCobolDefinition() {
        assertEquals(new BigDecimal("1000.00"), AccountDataService.DEFAULT_BALANCE);
        assertEquals(new BigDecimal("999999.99"), AccountDataService.MAX_BALANCE);
        assertEquals(2, AccountDataService.MONETARY_SCALE);
    }
}
