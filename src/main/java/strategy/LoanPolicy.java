package strategy;

import java.math.BigDecimal;
import model.base.Material;
import model.base.Member;

public interface LoanPolicy {
    boolean supports(Member member);
    int getMaxActiveLoans();
    int calculateLoanDays(Member member, Material material);
    BigDecimal calculatePenalty(Member member, Material material, long overdueDays);
}