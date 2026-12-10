package exception;

import exception.rule.BusinessRuleException;
import exception.rule.MaterialNotAvailableException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExceptionHierarchyTest {

    @Test
    void libraryExceptionShouldPreserveItsMessage() {
        LibraryException exception = assertThrows(
                LibraryException.class,
                () -> {
                    throw new LibraryException("Library error");
                }
        );

        assertEquals("Library error", exception.getMessage());
    }

    @Test
    void businessRuleExceptionShouldExtendLibraryException() {
        LibraryException exception = assertThrows(
                LibraryException.class,
                () -> {
                    throw new BusinessRuleException("Business rule violated");
                }
        );

        assertInstanceOf(BusinessRuleException.class, exception);
        assertEquals("Business rule violated", exception.getMessage());
    }

    @Test
    void materialAvailabilityExceptionShouldExtendBusinessRuleException() {
        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> {
                    throw new MaterialNotAvailableException("No copies available");
                }
        );

        assertInstanceOf(MaterialNotAvailableException.class, exception);
    }
}
