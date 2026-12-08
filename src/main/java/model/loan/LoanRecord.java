package model.loan;

import exception.rule.InvalidOperationException;
import java.time.LocalDate;

public class LoanRecord {
    private final String id;
    private final String memberId;
    private final String materialId;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public LoanRecord(String id, String memberId, String materialId, LocalDate loanDate, LocalDate dueDate) {
        if (id == null || id.isBlank()) {
            throw new InvalidOperationException("Loan record ID cannot be null or blank.");
        }
        if (memberId == null || memberId.isBlank()) {
            throw new InvalidOperationException("Member ID cannot be null or blank.");
        }
        if (materialId == null || materialId.isBlank()) {
            throw new InvalidOperationException("Material ID cannot be null or blank.");
        }
        if (loanDate == null || dueDate == null) {
            throw new InvalidOperationException("Loan date and due date cannot be null.");
        }
        if (dueDate.isBefore(loanDate)) {
            throw new InvalidOperationException("Due date cannot be before loan date.");
        }
        this.id = id.trim();
        this.memberId = memberId.trim();
        this.materialId = materialId.trim();
        this.loanDate = loanDate;
        this.dueDate = dueDate;
    }

    public void markReturned(LocalDate returnDate) {
        if (returnDate == null) {
            throw new InvalidOperationException("Return date cannot be null.");
        }
        if (this.returnDate != null) {
            throw new InvalidOperationException("Loan record is already returned: " + id);
        }
        if (returnDate.isBefore(loanDate)) {
            throw new InvalidOperationException("Return date cannot be before loan date.");
        }
        this.returnDate = returnDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public long calculateOverdueDays(LocalDate referenceDate) {
        if (referenceDate == null) {
            throw new InvalidOperationException("Reference date cannot be null.");
        }
        LocalDate effectiveDate = (returnDate != null) ? returnDate : referenceDate;
        if (!effectiveDate.isAfter(dueDate)) {
            return 0L;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(dueDate, effectiveDate);
    }

    public String getId() {
        return id;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMaterialId() {
        return materialId;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }
}