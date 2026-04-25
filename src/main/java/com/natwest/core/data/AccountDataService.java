package com.natwest.core.data;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

/**
 * In-memory account balance persistence service.
 *
 * <p>This class is the Java Spring Boot replacement for the legacy
 * {@code DataProgram} defined in {@code data.cob}. The original COBOL
 * program used a {@code PIC 9(6)V99} field named {@code STORAGE-BALANCE}
 * with an initial value of {@code 1000.00} and exposed a single
 * {@code PROCEDURE DIVISION} that dispatched on an operation code of
 * {@code 'READ'} or {@code 'WRITE'}.
 *
 * <p>The Java implementation preserves the same semantics but uses
 * {@link BigDecimal} for all monetary values to guarantee exact decimal
 * arithmetic and match the fixed-point precision of the COBOL field
 * (six integer digits, two fractional digits, non-negative).
 */
@Service
public class AccountDataService {

    /**
     * Default opening balance, matching the {@code VALUE 1000.00} clause
     * of {@code STORAGE-BALANCE} in the legacy {@code data.cob}.
     */
    public static final BigDecimal DEFAULT_BALANCE =
            new BigDecimal("1000.00");

    /**
     * Monetary scale used for all balances. Corresponds to the {@code V99}
     * fractional portion of the COBOL {@code PIC 9(6)V99} field.
     */
    public static final int MONETARY_SCALE = 2;

    /**
     * Maximum representable balance, matching the six integer digits of
     * the COBOL {@code PIC 9(6)V99} field ({@code 999999.99}).
     */
    public static final BigDecimal MAX_BALANCE =
            new BigDecimal("999999.99");

    private BigDecimal storageBalance;

    /**
     * Creates a new service initialised to {@link #DEFAULT_BALANCE}.
     */
    public AccountDataService() {
        this.storageBalance = DEFAULT_BALANCE;
    }

    /**
     * Returns the current stored balance.
     *
     * <p>Equivalent to invoking the legacy {@code DataProgram} with an
     * operation code of {@code 'READ'}.
     *
     * @return the current balance, always scaled to
     *         {@value #MONETARY_SCALE} decimal places
     */
    public BigDecimal readBalance() {
        return storageBalance;
    }

    /**
     * Overwrites the stored balance with the supplied amount.
     *
     * <p>Equivalent to invoking the legacy {@code DataProgram} with an
     * operation code of {@code 'WRITE'}. The amount is normalised to
     * {@value #MONETARY_SCALE} decimal places using
     * {@link RoundingMode#HALF_UP} to mirror COBOL's fixed-point
     * truncation/rounding behaviour.
     *
     * @param amount the new balance to persist; must be non-null,
     *               non-negative and no greater than {@link #MAX_BALANCE}
     * @throws IllegalArgumentException if {@code amount} is {@code null},
     *                                  negative, or exceeds the
     *                                  representable range of the
     *                                  underlying {@code PIC 9(6)V99}
     *                                  field
     */
    public void writeBalance(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("amount must not be null");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                    "amount must not be negative: " + amount);
        }

        BigDecimal normalised =
                amount.setScale(MONETARY_SCALE, RoundingMode.HALF_UP);

        if (normalised.compareTo(MAX_BALANCE) > 0) {
            throw new IllegalArgumentException(
                    "amount exceeds PIC 9(6)V99 range: " + amount);
        }

        this.storageBalance = normalised;
    }
}
