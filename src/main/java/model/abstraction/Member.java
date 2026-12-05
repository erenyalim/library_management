package model.abstraction;

import exception.rule.InvalidOperationException;
import java.math.BigDecimal;

public abstract class Member {
    private final String id;
    private final String fullName;
    private int activeLoanCount;
    private BigDecimal unpaidPenalty;

    protected Member(String id, String fullName) {
        if (id == null || id.isBlank()) {
            throw new InvalidOperationException("Member ID cannot be null or blank.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new InvalidOperationException("Member full name cannot be null or blank.");
        }
        this.id = id.trim();
        this.fullName = fullName.trim();
        this.activeLoanCount = 0;
        this.unpaidPenalty = BigDecimal.ZERO;
    }

    public void incrementActiveLoans() {
        activeLoanCount++;
    }

    public void decrementActiveLoans() {
        if (activeLoanCount <= 0) {
            throw new InvalidOperationException("Active loan count cannot be negative for member: " + id);
        }
        activeLoanCount--;
    }

    public void addPenalty(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidOperationException("Penalty amount cannot be negative.");
        }
        unpaidPenalty = unpaidPenalty.add(amount);
    }

    public void payPenalty(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOperationException("Payment amount must be greater than zero.");
        }
        if (amount.compareTo(unpaidPenalty) > 0) {
            throw new InvalidOperationException("Payment amount cannot exceed unpaid penalty.");
        }
        unpaidPenalty = unpaidPenalty.subtract(amount);
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public int getActiveLoanCount() {
        return activeLoanCount;
    }

    public BigDecimal getUnpaidPenalty() {
        return unpaidPenalty;
    }
}