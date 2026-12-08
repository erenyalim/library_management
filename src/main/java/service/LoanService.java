package service;

import exception.payment.PaymentException;
import exception.record.MaterialNotAvailableException;
import exception.rule.InvalidOperationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import model.loan.LoanRecord;
import model.base.Material;
import model.base.Member;
import strategy.LoanPolicy;

public class LoanService {

    public LoanRecord borrowMaterial(
            String loanId,
            Member member,
            Material material,
            LoanPolicy policy,
            LocalDate loanDate
    ) {
        validateBorrowInputs(loanId, member, material, policy, loanDate);

        if (member.getUnpaidPenalty().compareTo(BigDecimal.ZERO) > 0) {
            throw new InvalidOperationException(
                    "Member has unpaid penalty: " + member.getId()
            );
        }

        if (member.getActiveLoanCount() >= policy.getMaxActiveLoans()) {
            throw new InvalidOperationException(
                    "Member reached maximum active loan limit: " + member.getId()
            );
        }

        if (!material.isAvailable()) {
            throw new MaterialNotAvailableException(
                    "Material is not available for loan: " + material.getId()
            );
        }

        material.borrowCopy();
        member.incrementActiveLoans();

        int loanDays = policy.calculateLoanDays(member, material);
        LocalDate dueDate = loanDate.plusDays(loanDays);

        return new LoanRecord(loanId, member.getId(), material.getId(), loanDate, dueDate);
    }

    public BigDecimal returnMaterial(
            LoanRecord loanRecord,
            Member member,
            Material material,
            LoanPolicy policy,
            LocalDate returnDate
    ) {
        if (loanRecord == null || member == null || material == null || policy == null || returnDate == null) {
            throw new InvalidOperationException("Return operation arguments cannot be null.");
        }
        if (!loanRecord.getMemberId().equals(member.getId())) {
            throw new InvalidOperationException("Loan record does not belong to member: " + member.getId());
        }
        if (!loanRecord.getMaterialId().equals(material.getId())) {
            throw new InvalidOperationException("Loan record does not match material: " + material.getId());
        }

        loanRecord.markReturned(returnDate);
        material.returnCopy();
        member.decrementActiveLoans();

        long overdueDays = loanRecord.calculateOverdueDays(returnDate);
        BigDecimal penalty = policy.calculatePenalty(member, material, overdueDays);
        if (penalty.compareTo(BigDecimal.ZERO) > 0) {
            member.addPenalty(penalty);
        }
        return penalty;
    }

    public void payPenalty(Member member, BigDecimal amount) {
        if (member == null) {
            throw new InvalidOperationException("Member cannot be null.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PaymentException("Payment amount must be greater than zero.");
        }
        if (member.getUnpaidPenalty().compareTo(BigDecimal.ZERO) <= 0) {
            throw new PaymentException("Member has no unpaid penalty: " + member.getId());
        }
        if (amount.compareTo(member.getUnpaidPenalty()) > 0) {
            throw new PaymentException("Payment amount cannot exceed unpaid penalty.");
        }

        member.payPenalty(amount);
    }

    private void validateBorrowInputs(
            String loanId,
            Member member,
            Material material,
            LoanPolicy policy,
            LocalDate loanDate
    ) {
        if (loanId == null || loanId.isBlank()) {
            throw new InvalidOperationException("Loan ID cannot be null or blank.");
        }
        if (Objects.isNull(member) || Objects.isNull(material) || Objects.isNull(policy) || Objects.isNull(loanDate)) {
            throw new InvalidOperationException("Borrow operation arguments cannot be null.");
        }
    }
}