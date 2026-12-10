package strategy;

import exception.rule.InvalidOperationException;
import java.math.BigDecimal;
import model.base.Material;
import model.base.Member;
import model.member.Student;

public class StudentLoanPolicy implements LoanPolicy {
    private static final int MAX_ACTIVE_LOANS = 3;
    private static final BigDecimal DAILY_PENALTY = new BigDecimal("5.00");

    @Override
    public boolean supports(Member member) {
        return member instanceof Student;
    }

    @Override
    public int getMaxActiveLoans() {
        return MAX_ACTIVE_LOANS;
    }

    @Override
    public int calculateLoanDays(Member member, Material material) {
        if (member == null || material == null) {
            throw new InvalidOperationException("Member and material cannot be null.");
        }
        return material.getLoanDurationDays();
    }

    @Override
    public BigDecimal calculatePenalty(Member member, Material material, long overdueDays) {
        if (member == null || material == null) {
            throw new InvalidOperationException("Member and material cannot be null.");
        }
        if (overdueDays < 0) {
            throw new InvalidOperationException("Overdue days cannot be negative.");
        }
        if (overdueDays == 0) {
            return BigDecimal.ZERO;
        }
        return DAILY_PENALTY.multiply(BigDecimal.valueOf(overdueDays));
    }
}