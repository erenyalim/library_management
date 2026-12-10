package strategy;

import exception.rule.InvalidOperationException;
import java.math.BigDecimal;
import model.material.Book;
import model.member.FacultyMember;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FacultyLoanPolicyTest {

    @Test
    void shouldAddSevenDaysToMaterialLoanDurationForFaculty() {
        FacultyLoanPolicy policy = new FacultyLoanPolicy();

        assertEquals(
                21,
                policy.calculateLoanDays(
                        new FacultyMember("F-1", "Test Faculty", "Science"),
                        new Book("B-1", "Book", "Author", 1)
                )
        );
    }

    @Test
    void shouldCalculateFacultyPenaltyAtTwoPerOverdueDay() {
        FacultyLoanPolicy policy = new FacultyLoanPolicy();

        assertEquals(
                new BigDecimal("6.00"),
                policy.calculatePenalty(
                        new FacultyMember("F-1", "Test Faculty", "Science"),
                        new Book("B-1", "Book", "Author", 1),
                        3
                )
        );
    }

    @Test
    void shouldReturnZeroFacultyPenaltyWhenNotOverdue() {
        FacultyLoanPolicy policy = new FacultyLoanPolicy();

        assertEquals(
                BigDecimal.ZERO,
                policy.calculatePenalty(
                        new FacultyMember("F-1", "Test Faculty", "Science"),
                        new Book("B-1", "Book", "Author", 1),
                        0
                )
        );
    }

    @Test
    void shouldRejectNullMemberForFacultyLoanDuration() {
        FacultyLoanPolicy policy = new FacultyLoanPolicy();

        assertThrows(
                InvalidOperationException.class,
                () -> policy.calculateLoanDays(null, new Book("B-1", "Book", "Author", 1))
        );
    }

    @Test
    void shouldRejectNegativeFacultyOverdueDays() {
        FacultyLoanPolicy policy = new FacultyLoanPolicy();

        assertThrows(
                InvalidOperationException.class,
                () -> policy.calculatePenalty(
                        new FacultyMember("F-1", "Test Faculty", "Science"),
                        new Book("B-1", "Book", "Author", 1),
                        -1
                )
        );
    }

    @Test
    void shouldRejectNullMemberWhenCalculatingFacultyPenalty() {
        FacultyLoanPolicy policy = new FacultyLoanPolicy();

        assertThrows(
                InvalidOperationException.class,
                () -> policy.calculatePenalty(null, new Book("B-1", "Book", "Author", 1), 1)
        );
    }

    @Test
    void shouldAllowTenActiveLoansForFaculty() {
        assertEquals(10, new FacultyLoanPolicy().getMaxActiveLoans());
    }
}
