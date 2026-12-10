package model.material;

import exception.rule.InvalidOperationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MaterialTypeTest {

    @Test
    void bookShouldHaveFourteenDayLoanDuration() {
        assertEquals(14, new Book("B-1", "Book", "Author", 1).getLoanDurationDays());
    }

    @Test
    void dvdShouldHaveFiveDayLoanDuration() {
        assertEquals(5, new Dvd("D-1", "DVD", 90, 1).getLoanDurationDays());
    }

    @Test
    void magazineShouldHaveSevenDayLoanDuration() {
        assertEquals(7, new Magazine("M-1", "Magazine", 1, 1).getLoanDurationDays());
    }

    @Test
    void bookShouldRejectBlankAuthor() {
        assertThrows(InvalidOperationException.class, () -> new Book("B-1", "Book", " ", 1));
    }

    @Test
    void dvdShouldRejectNonPositiveDuration() {
        assertThrows(InvalidOperationException.class, () -> new Dvd("D-1", "DVD", 0, 1));
    }

    @Test
    void magazineShouldRejectNonPositiveIssueNumber() {
        assertThrows(InvalidOperationException.class, () -> new Magazine("M-1", "Magazine", 0, 1));
    }
}
