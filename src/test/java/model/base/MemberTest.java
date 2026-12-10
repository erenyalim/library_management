package model.base;

import exception.rule.InvalidOperationException;
import java.math.BigDecimal;
import model.member.Student;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MemberTest {

    @Test
    void shouldIncrementAndDecrementActiveLoanCount() {
        Member member = new Student("S-1", "Test Student", "ST-1");

        member.incrementActiveLoans();
        assertEquals(1, member.getActiveLoanCount());

        member.decrementActiveLoans();
        assertEquals(0, member.getActiveLoanCount());
    }

    @Test
    void shouldRejectDecrementingWhenThereAreNoActiveLoans() {
        Member member = new Student("S-1", "Test Student", "ST-1");

        assertThrows(InvalidOperationException.class, member::decrementActiveLoans);
    }

    @Test
    void shouldAddAndPayPenalty() {
        Member member = new Student("S-1", "Test Student", "ST-1");
        member.addPenalty(new BigDecimal("10.00"));

        member.payPenalty(new BigDecimal("4.00"));

        assertEquals(new BigDecimal("6.00"), member.getUnpaidPenalty());
    }

    @Test
    void shouldRejectPenaltyPaymentAboveOutstandingAmount() {
        Member member = new Student("S-1", "Test Student", "ST-1");
        member.addPenalty(new BigDecimal("5.00"));

        assertThrows(
                InvalidOperationException.class,
                () -> member.payPenalty(new BigDecimal("6.00"))
        );
        assertEquals(new BigDecimal("5.00"), member.getUnpaidPenalty());
    }

    @Test
    void shouldRejectNegativePenalty() {
        Member member = new Student("S-1", "Test Student", "ST-1");

        assertThrows(
                InvalidOperationException.class,
                () -> member.addPenalty(new BigDecimal("-1.00"))
        );
    }

    @Test
    void shouldRejectNullPenaltyAndPreserveBalance() {
        Member member = new Student("S-1", "Test Student", "ST-1");

        assertThrows(InvalidOperationException.class, () -> member.addPenalty(null));
        assertEquals(BigDecimal.ZERO, member.getUnpaidPenalty());
    }

    @Test
    void shouldRejectNonPositivePenaltyPaymentAndPreserveBalance() {
        Member member = new Student("S-1", "Test Student", "ST-1");
        member.addPenalty(new BigDecimal("5.00"));

        assertThrows(InvalidOperationException.class, () -> member.payPenalty(BigDecimal.ZERO));
        assertEquals(new BigDecimal("5.00"), member.getUnpaidPenalty());
    }
}
