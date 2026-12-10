package service;

import exception.payment.PaymentException;
import exception.record.MaterialNotAvailableException;
import exception.rule.InvalidOperationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import model.member.FacultyMember;
import model.loan.LoanRecord;
import model.member.Student;
import model.base.Material;
import model.base.Member;
import strategy.FacultyLoanPolicy;
import strategy.LoanPolicy;
import strategy.StudentLoanPolicy;

public class LoanService {

    public LoanPolicy resolvePolicyForMember(Member member) {
        if (member == null) {
            throw new InvalidOperationException("Member cannot be null.");
        }
        if (member instanceof Student) {
            return new StudentLoanPolicy();
        }
        if (member instanceof FacultyMember) {
            return new FacultyLoanPolicy();
        }
        throw new InvalidOperationException("Unsupported member type: " + member.getClass().getSimpleName());
    }

    public LoanRecord borrowMaterial(
            String loanId,
            Member member,
            Material material,
            LocalDate loanDate
    ) {
        LoanPolicy policy = resolvePolicyForMember(member);
        return borrowMaterial(loanId, member, material, policy, loanDate);
    }

    public LoanRecord borrowMaterial(
            String loanId,
            Member member,
            Material material,
            LoanPolicy policy,
            LocalDate loanDate
    ) {
        validateBorrowInputs(loanId, member, material, policy, loanDate);
        validatePolicyMatchesMember(member, policy);

        if (member.getUnpaidPenalty().compareTo(BigDecimal.ZERO) > 0) {
            throw new InvalidOperationException("Member has unpaid penalty: " + member.getId());
        }
        if (member.getActiveLoanCount() >= policy.getMaxActiveLoans()) {
            throw new InvalidOperationException("Member reached maximum active loan limit: " + member.getId());
        }
        if (!material.isAvailable()) {
            throw new MaterialNotAvailableException("Material is not available for loan: " + material.getId());
        }

        int loanDays = policy.calculateLoanDays(member, material);
        if (loanDays <= 0) {
            throw new InvalidOperationException("Calculated loan days must be greater than zero.");
        }
        LocalDate dueDate = loanDate.plusDays(loanDays);
        LoanRecord record = new LoanRecord(loanId, member.getId(), material.getId(), loanDate, dueDate);

        material.borrowCopy();
        member.incrementActiveLoans();
        return record;
    }

    public BigDecimal calculateLateFee(
            LoanRecord loanRecord,
            Member member,
            Material material,
            LocalDate referenceDate
    ) {
        LoanPolicy policy = resolvePolicyForMember(member);
        return calculateLateFee(loanRecord, member, material, policy, referenceDate);
    }

    public BigDecimal calculateLateFee(
            LoanRecord loanRecord,
            Member member,
            Material material,
            LoanPolicy policy,
            LocalDate referenceDate
    ) {
        if (loanRecord == null || member == null || material == null || policy == null || referenceDate == null) {
            throw new InvalidOperationException("Late fee calculation arguments cannot be null.");
        }
        validatePolicyMatchesMember(member, policy);
        validateRecordMatchesEntities(loanRecord, member, material);

        long overdueDays = loanRecord.calculateOverdueDays(referenceDate);
        BigDecimal penalty = policy.calculatePenalty(member, material, overdueDays);
        if (penalty == null || penalty.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidOperationException("Calculated penalty cannot be null or negative.");
        }
        return penalty;
    }

    public BigDecimal returnMaterial(
            LoanRecord loanRecord,
            Member member,
            Material material,
            LocalDate returnDate
    ) {
        LoanPolicy policy = resolvePolicyForMember(member);
        return returnMaterial(loanRecord, member, material, policy, returnDate);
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
        validatePolicyMatchesMember(member, policy);
        validateRecordMatchesEntities(loanRecord, member, material);

        if (loanRecord.isReturned()) {
            throw new InvalidOperationException("Loan record is already returned: " + loanRecord.getId());
        }
        if (returnDate.isBefore(loanRecord.getLoanDate())) {
            throw new InvalidOperationException("Return date cannot be before loan date.");
        }
        if (material.getAvailableCopies() >= material.getTotalCopies()) {
            throw new InvalidOperationException("All copies are already returned for material: " + material.getId());
        }
        if (member.getActiveLoanCount() <= 0) {
            throw new InvalidOperationException("Active loan count cannot be negative for member: " + member.getId());
        }

        long overdueDays = loanRecord.calculateOverdueDays(returnDate);
        BigDecimal penalty = policy.calculatePenalty(member, material, overdueDays);
        if (penalty == null || penalty.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidOperationException("Calculated penalty cannot be null or negative.");
        }

        loanRecord.markReturned(returnDate);
        material.returnCopy();
        member.decrementActiveLoans();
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

    private void validatePolicyMatchesMember(Member member, LoanPolicy policy) {
        if (member instanceof Student && !(policy instanceof StudentLoanPolicy)) {
            throw new InvalidOperationException("Student member requires StudentLoanPolicy.");
        }
        if (member instanceof FacultyMember && !(policy instanceof FacultyLoanPolicy)) {
            throw new InvalidOperationException("FacultyMember requires FacultyLoanPolicy.");
        }
    }

    private void validateRecordMatchesEntities(LoanRecord loanRecord, Member member, Material material) {
        if (!loanRecord.getMemberId().equals(member.getId())) {
            throw new InvalidOperationException("Loan record does not belong to member: " + member.getId());
        }
        if (!loanRecord.getMaterialId().equals(material.getId())) {
            throw new InvalidOperationException("Loan record does not match material: " + material.getId());
        }
    }
}