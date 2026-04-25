package com.natwest.core.data;

import java.math.BigDecimal;

/**
 * In-memory account balance store.
 *
 * <p>This service is the Java equivalent of the legacy COBOL
 * {@code DataProgram} ({@code data.cob}). It holds a single account
 * balance in memory and exposes read/write operations that mirror the
 * original {@code READ} and {@code WRITE} op-codes passed via the
 * COBOL LINKAGE SECTION.</p>
 *
 * <h3>COBOL Parity Notes</h3>
 * <ul>
 *   <li>The default opening balance is {@code 1000.00}, matching the
 *       {@code STORAGE-BALANCE PIC 9(6)V99 VALUE 1000.00} declaration
 *       in {@code data.cob}.</li>
 *   <li>All monetary values use {@link BigDecimal} to avoid
 *       floating-point rounding errors — a strict NatWest requirement
 *       for financial arithmetic.</li>
 * </ul>
 */
public class AccountDataService {

    /** Default opening balance, matching the COBOL initial value. */
    private static final BigDecimal DEFAULT_OPENING_BALANCE =
            new BigDecimal("1000.00");

    /** Current account balance held in memory. */
    private BigDecimal balance;

    /**
     * Constructs a new {@code AccountDataService} with the default
     * opening balance of {@code 1000.00}.
     */
    public AccountDataService() {
        this.balance = DEFAULT_OPENING_BALANCE;
    }

    /**
     * Constructs a new {@code AccountDataService} with the specified
     * opening balance.
     *
     * @param openingBalance the initial account balance; must not be {@code null}
     * @throws IllegalArgumentException if {@code openingBalance} is {@code null}
     */
    public AccountDataService(BigDecimal openingBalance) {
        if (openingBalance == null) {
            throw new IllegalArgumentException("Opening balance must not be null");
        }
        this.balance = openingBalance;
    }

    /**
     * Returns the current account balance.
     *
     * <p>Equivalent to the COBOL {@code READ} operation:
     * {@code MOVE STORAGE-BALANCE TO BALANCE}.</p>
     *
     * @return the current balance as a {@link BigDecimal}; never {@code null}
     */
    public BigDecimal readBalance() {
        return balance;
    }

    /**
     * Overwrites the current account balance with the supplied value.
     *
     * <p>Equivalent to the COBOL {@code WRITE} operation:
     * {@code MOVE BALANCE TO STORAGE-BALANCE}.</p>
     *
     * <p>No validation is performed at this layer — the caller
     * (e.g.&nbsp;the operations/service tier) is responsible for
     * enforcing business rules such as overdraft protection.</p>
     *
     * @param amount the new balance to store; must not be {@code null}
     * @throws IllegalArgumentException if {@code amount} is {@code null}
     */
    public void writeBalance(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount must not be null");
        }
        this.balance = amount;
    }
}
