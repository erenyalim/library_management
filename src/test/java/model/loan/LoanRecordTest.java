package model.loan;

import exception.rule.InvalidOperationException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanRecordTest {
    private static final LocalDate LOAN_DATE = LocalDate.of(2026, 1, 1);
    private static final LocalDate DUE_DATE = LocalDate.of(2026, 1, 15);

    @Test
    void shouldStartAsNotReturned() {
        LoanRecord record = createRecord();

        assertFalse(record.isReturned());
        assertEquals(0L, record.calculateOverdueDays(DUE_DATE));
    }

    @Test
    void shouldCalculateOverdueDaysAfterDueDate() {
        LoanRecord record = createRecord();

        assertEquals(3L, record.calculateOverdueDays(DUE_DATE.plusDays(3)));
    }

    @Test
    void shouldUseReturnDateWhenCalculatingOverdueDaysForReturnedLoan() {
        LoanRecord record = createRecord();
        record.markReturned(DUE_DATE.plusDays(2));

        assertEquals(2L, record.calculateOverdueDays(DUE_DATE.plusDays(10)));
    }

    @Test
    void shouldRejectReturningTheSameLoanTwice() {
        LoanRecord record = createRecord();
        record.markReturned(DUE_DATE);

        assertTrue(record.isReturned());
        assertThrows(InvalidOperationException.class, () -> record.markReturned(DUE_DATE));
    }

    @Test
    void shouldRejectReturnDateBeforeLoanDate() {
        LoanRecord record = createRecord();

        assertThrows(
                InvalidOperationException.class,
                () -> record.markReturned(LOAN_DATE.minusDays(1))
        );
    }

    @Test
    void shouldRejectDueDateBeforeLoanDate() {
        assertThrows(
                InvalidOperationException.class,
                () -> new LoanRecord("L-1", "S-1", "B-1", LOAN_DATE, LOAN_DATE.minusDays(1))
        );
    }

    @Test
    void shouldRejectBlankLoanRecordId() {
        assertThrows(
                InvalidOperationException.class,
                () -> new LoanRecord(" ", "S-1", "B-1", LOAN_DATE, DUE_DATE)
        );
    }

    @Test
    void shouldRejectBlankMemberId() {
        assertThrows(
                InvalidOperationException.class,
                () -> new LoanRecord("L-1", " ", "B-1", LOAN_DATE, DUE_DATE)
        );
    }

    @Test
    void shouldRejectBlankMaterialId() {
        assertThrows(
                InvalidOperationException.class,
                () -> new LoanRecord("L-1", "S-1", " ", LOAN_DATE, DUE_DATE)
        );
    }

    @Test
    void shouldRejectNullLoanOrDueDate() {
        assertThrows(
                InvalidOperationException.class,
                () -> new LoanRecord("L-1", "S-1", "B-1", null, DUE_DATE)
        );
        assertThrows(
                InvalidOperationException.class,
                () -> new LoanRecord("L-1", "S-1", "B-1", LOAN_DATE, null)
        );
    }

    @Test
    void shouldRejectNullReturnDate() {
        LoanRecord record = createRecord();

        assertThrows(InvalidOperationException.class, () -> record.markReturned(null));
        assertFalse(record.isReturned());
    }

    @Test
    void shouldRejectNullReferenceDateForOverdueCalculation() {
        LoanRecord record = createRecord();

        assertThrows(InvalidOperationException.class, () -> record.calculateOverdueDays(null));
    }

    private LoanRecord createRecord() {
        return new LoanRecord("L-1", "S-1", "B-1", LOAN_DATE, DUE_DATE);
    }
}
