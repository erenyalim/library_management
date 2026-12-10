package strategy;

import exception.rule.InvalidOperationException;
import java.math.BigDecimal;
import model.material.Book;
import model.member.Student;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudentLoanPolicyTest {

    @Test
    void shouldUseMaterialLoanDurationForStudent() {
        StudentLoanPolicy policy = new StudentLoanPolicy();

        assertEquals(
                14,
                policy.calculateLoanDays(
                        new Student("S-1", "Test Student", "ST-1"),
                        new Book("B-1", "Book", "Author", 1)
                )
        );
    }

    @Test
    void shouldCalculateStudentPenaltyAtFivePerOverdueDay() {
        StudentLoanPolicy policy = new StudentLoanPolicy();

        assertEquals(
                new BigDecimal("15.00"),
                policy.calculatePenalty(
                        new Student("S-1", "Test Student", "ST-1"),
                        new Book("B-1", "Book", "Author", 1),
                        3
                )
        );
    }

    @Test
    void shouldReturnZeroStudentPenaltyWhenNotOverdue() {
        StudentLoanPolicy policy = new StudentLoanPolicy();

        assertEquals(
                BigDecimal.ZERO,
                policy.calculatePenalty(
                        new Student("S-1", "Test Student", "ST-1"),
                        new Book("B-1", "Book", "Author", 1),
                        0
                )
        );
    }

    @Test
    void shouldRejectNegativeStudentOverdueDays() {
        StudentLoanPolicy policy = new StudentLoanPolicy();

        assertThrows(
                InvalidOperationException.class,
                () -> policy.calculatePenalty(
                        new Student("S-1", "Test Student", "ST-1"),
                        new Book("B-1", "Book", "Author", 1),
                        -1
                )
        );
    }

    @Test
    void shouldRejectNullMaterialForStudentLoanDuration() {
        StudentLoanPolicy policy = new StudentLoanPolicy();

        assertThrows(
                InvalidOperationException.class,
                () -> policy.calculateLoanDays(
                        new Student("S-1", "Test Student", "ST-1"),
                        null
                )
        );
    }

    @Test
    void shouldRejectNullMemberWhenCalculatingStudentPenalty() {
        StudentLoanPolicy policy = new StudentLoanPolicy();

        assertThrows(
                InvalidOperationException.class,
                () -> policy.calculatePenalty(null, new Book("B-1", "Book", "Author", 1), 1)
        );
    }

    @Test
    void shouldAllowThreeActiveLoansForStudent() {
        assertEquals(3, new StudentLoanPolicy().getMaxActiveLoans());
    }
}
