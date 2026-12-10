package model;

import exception.record.RecordException;
import exception.rule.InvalidOperationException;
import java.time.LocalDate;
import model.loan.LoanRecord;
import model.material.Book;
import model.member.Student;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryTest {

    @Test
    void shouldStoreAndFindMaterialsMembersAndLoans() {
        Library library = new Library();
        Book book = new Book("B-1", "Book", "Author", 1);
        Student student = new Student("S-1", "Student", "ST-1");
        LoanRecord record = new LoanRecord(
                "L-1",
                "S-1",
                "B-1",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 15)
        );

        library.addMaterial(book);
        library.registerMember(student);
        library.addLoanRecord(record);

        assertEquals(book, library.findMaterial("B-1"));
        assertEquals(student, library.findMember("S-1"));
        assertEquals(record, library.findLoanRecord("L-1"));
        assertTrue(library.hasLoanRecord("L-1"));
        assertFalse(library.hasLoanRecord("L-2"));
    }

    @Test
    void shouldRejectDuplicateMaterial() {
        Library library = new Library();
        library.addMaterial(new Book("B-1", "Book", "Author", 1));

        assertThrows(
                InvalidOperationException.class,
                () -> library.addMaterial(new Book("B-1", "Another Book", "Author", 1))
        );
    }

    @Test
    void shouldRejectDuplicateMember() {
        Library library = new Library();
        library.registerMember(new Student("S-1", "Student", "ST-1"));

        assertThrows(
                InvalidOperationException.class,
                () -> library.registerMember(new Student("S-1", "Another Student", "ST-2"))
        );
    }

    @Test
    void shouldRejectDuplicateLoanRecord() {
        Library library = new Library();
        LoanRecord record = createLoanRecord("L-1");
        library.addLoanRecord(record);

        assertThrows(InvalidOperationException.class, () -> library.addLoanRecord(record));
    }

    @Test
    void shouldRejectNullMaterial() {
        assertThrows(InvalidOperationException.class, () -> new Library().addMaterial(null));
    }

    @Test
    void shouldRejectNullMember() {
        assertThrows(InvalidOperationException.class, () -> new Library().registerMember(null));
    }

    @Test
    void shouldRejectNullLoanRecord() {
        assertThrows(InvalidOperationException.class, () -> new Library().addLoanRecord(null));
    }

    @Test
    void shouldUseRecordExceptionWhenMaterialDoesNotExist() {
        assertThrows(RecordException.class, () -> new Library().findMaterial("missing"));
    }

    @Test
    void shouldUseRecordExceptionWhenMemberDoesNotExist() {
        assertThrows(RecordException.class, () -> new Library().findMember("missing"));
    }

    @Test
    void shouldUseRecordExceptionWhenLoanDoesNotExist() {
        assertThrows(RecordException.class, () -> new Library().findLoanRecord("missing"));
    }

    private LoanRecord createLoanRecord(String loanId) {
        return new LoanRecord(
                loanId,
                "S-1",
                "B-1",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 15)
        );
    }
}
