package service;

import exception.record.RecordException;
import exception.payment.PaymentException;
import exception.rule.InvalidOperationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import model.Library;
import model.base.Material;
import model.base.Member;
import model.loan.LoanRecord;
import model.material.Book;
import model.member.Student;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryServiceTest {
    private static final LocalDate LOAN_DATE = LocalDate.of(2026, 1, 1);

    @Test
    void shouldAddAndFindMaterial() {
        LibraryService library = new LibraryService();
        Material material = book();

        library.addMaterial(material);

        assertEquals(material, library.findMaterial("B-1"));
        assertTrue(library.getAllMaterials().containsKey("B-1"));
    }

    @Test
    void shouldRejectAddingDuplicateMaterial() {
        LibraryService library = new LibraryService();
        library.addMaterial(book());

        assertThrows(InvalidOperationException.class, () -> library.addMaterial(book()));
    }

    @Test
    void shouldRejectNullMaterial() {
        LibraryService library = new LibraryService();

        assertThrows(InvalidOperationException.class, () -> library.addMaterial(null));
    }

    @Test
    void shouldRegisterAndFindMember() {
        LibraryService library = new LibraryService();
        Member member = student();

        library.registerMember(member);

        assertEquals(member, library.findMember("S-1"));
        assertTrue(library.getAllMembers().containsKey("S-1"));
    }

    @Test
    void shouldRejectRegisteringDuplicateMember() {
        LibraryService library = new LibraryService();
        library.registerMember(student());

        assertThrows(InvalidOperationException.class, () -> library.registerMember(student()));
    }

    @Test
    void shouldRejectNullMemberRegistration() {
        LibraryService library = new LibraryService();

        assertThrows(InvalidOperationException.class, () -> library.registerMember(null));
    }

    @Test
    void shouldBorrowMaterialAndStoreLoanRecord() {
        LibraryService library = libraryWithMaterialAndMember();

        LoanRecord record = library.borrowMaterial("L-1", "S-1", "B-1", LOAN_DATE);

        assertEquals(record, library.findLoanRecord("L-1"));
        assertTrue(library.getAllLoanRecords().containsKey("L-1"));
    }

    @Test
    void shouldRejectBorrowingForUnknownMember() {
        LibraryService library = libraryWithMaterialAndMember();

        assertThrows(
                RecordException.class,
                () -> library.borrowMaterial("L-1", "missing", "B-1", LOAN_DATE)
        );
        assertEquals(0, library.findMember("S-1").getActiveLoanCount());
        assertEquals(2, library.findMaterial("B-1").getAvailableCopies());
        assertTrue(library.getAllLoanRecords().isEmpty());
    }

    @Test
    void shouldRejectBorrowingForUnknownMaterial() {
        LibraryService library = libraryWithMaterialAndMember();

        assertThrows(
                RecordException.class,
                () -> library.borrowMaterial("L-1", "S-1", "missing", LOAN_DATE)
        );
        assertEquals(0, library.findMember("S-1").getActiveLoanCount());
        assertEquals(2, library.findMaterial("B-1").getAvailableCopies());
        assertTrue(library.getAllLoanRecords().isEmpty());
    }

    @Test
    void shouldRejectBlankLoanId() {
        LibraryService library = libraryWithMaterialAndMember();

        assertThrows(
                InvalidOperationException.class,
                () -> library.borrowMaterial(" ", "S-1", "B-1", LOAN_DATE)
        );
    }

    @Test
    void shouldRejectNullLoanId() {
        LibraryService library = libraryWithMaterialAndMember();

        assertThrows(
                InvalidOperationException.class,
                () -> library.borrowMaterial(null, "S-1", "B-1", LOAN_DATE)
        );
        assertTrue(library.getAllLoanRecords().isEmpty());
    }

    @Test
    void shouldRejectDuplicateLoanId() {
        LibraryService library = libraryWithMaterialAndMember();
        library.borrowMaterial("L-1", "S-1", "B-1", LOAN_DATE);

        assertThrows(
                InvalidOperationException.class,
                () -> library.borrowMaterial("L-1", "S-1", "B-1", LOAN_DATE)
        );
        assertEquals(1, library.findMember("S-1").getActiveLoanCount());
        assertEquals(1, library.findMaterial("B-1").getAvailableCopies());
        assertEquals(1, library.getAllLoanRecords().size());
    }

    @Test
    void shouldNotChangeStateWhenBorrowDateIsNull() {
        LibraryService library = libraryWithMaterialAndMember();

        assertThrows(
                InvalidOperationException.class,
                () -> library.borrowMaterial("L-1", "S-1", "B-1", null)
        );
        assertEquals(0, library.findMember("S-1").getActiveLoanCount());
        assertEquals(2, library.findMaterial("B-1").getAvailableCopies());
        assertTrue(library.getAllLoanRecords().isEmpty());
    }

    @Test
    void shouldReturnMaterialAndAllowPenaltyPayment() {
        LibraryService library = libraryWithMaterialAndMember();
        library.borrowMaterial("L-1", "S-1", "B-1", LOAN_DATE);

        BigDecimal fee = library.returnMaterial("L-1", LOAN_DATE.plusDays(15));
        library.payPenalty("S-1", fee);

        assertEquals(new BigDecimal("5.00"), fee);
        assertEquals(0, library.findMember("S-1").getUnpaidPenalty().compareTo(BigDecimal.ZERO));
    }

    @Test
    void shouldRejectReturningUnknownLoanRecord() {
        LibraryService library = new LibraryService();

        assertThrows(
                RecordException.class,
                () -> library.returnMaterial("missing", LOAN_DATE)
        );
    }

    @Test
    void shouldNotChangeLoanStateWhenReturnDateIsBeforeLoanDate() {
        LibraryService library = libraryWithMaterialAndMember();
        LoanRecord record = library.borrowMaterial("L-1", "S-1", "B-1", LOAN_DATE);

        assertThrows(
                InvalidOperationException.class,
                () -> library.returnMaterial("L-1", LOAN_DATE.minusDays(1))
        );
        assertFalse(record.isReturned());
        assertEquals(1, library.findMember("S-1").getActiveLoanCount());
        assertEquals(1, library.findMaterial("B-1").getAvailableCopies());
        assertEquals(BigDecimal.ZERO, library.findMember("S-1").getUnpaidPenalty());
    }

    @Test
    void shouldNotChangeLoanStateWhenReturnDateIsNull() {
        LibraryService library = libraryWithMaterialAndMember();
        LoanRecord record = library.borrowMaterial("L-1", "S-1", "B-1", LOAN_DATE);

        assertThrows(
                InvalidOperationException.class,
                () -> library.returnMaterial("L-1", null)
        );
        assertFalse(record.isReturned());
        assertEquals(1, library.findMember("S-1").getActiveLoanCount());
        assertEquals(1, library.findMaterial("B-1").getAvailableCopies());
    }

    @Test
    void shouldCalculateLateFeeForExistingLoan() {
        LibraryService library = libraryWithMaterialAndMember();
        library.borrowMaterial("L-1", "S-1", "B-1", LOAN_DATE);

        assertEquals(
                new BigDecimal("5.00"),
                library.calculateLateFee("L-1", LOAN_DATE.plusDays(15))
        );
    }

    @Test
    void shouldRejectCalculatingLateFeeForUnknownLoanRecord() {
        LibraryService library = new LibraryService();

        assertThrows(
                RecordException.class,
                () -> library.calculateLateFee("missing", LOAN_DATE)
        );
    }

    @Test
    void shouldRejectLateFeeCalculationWithoutReferenceDate() {
        LibraryService library = libraryWithMaterialAndMember();
        library.borrowMaterial("L-1", "S-1", "B-1", LOAN_DATE);

        assertThrows(
                InvalidOperationException.class,
                () -> library.calculateLateFee("L-1", null)
        );
    }

    @Test
    void shouldRejectPayingPenaltyForUnknownMember() {
        LibraryService library = new LibraryService();

        assertThrows(
                RecordException.class,
                () -> library.payPenalty("missing", BigDecimal.ONE)
        );
    }

    @Test
    void shouldRejectInvalidPenaltyPaymentForRegisteredMember() {
        LibraryService library = libraryWithMaterialAndMember();

        assertThrows(
                PaymentException.class,
                () -> library.payPenalty("S-1", BigDecimal.ZERO)
        );
        assertEquals(BigDecimal.ZERO, library.findMember("S-1").getUnpaidPenalty());
    }

    @Test
    void shouldPreserveOutstandingPenaltyWhenPaymentExceedsBalance() {
        LibraryService library = libraryWithMaterialAndMember();
        library.borrowMaterial("L-1", "S-1", "B-1", LOAN_DATE);
        library.returnMaterial("L-1", LOAN_DATE.plusDays(15));

        assertThrows(
                PaymentException.class,
                () -> library.payPenalty("S-1", new BigDecimal("6.00"))
        );
        assertEquals(new BigDecimal("5.00"), library.findMember("S-1").getUnpaidPenalty());
    }

    @Test
    void shouldRejectFindingUnknownMaterial() {
        LibraryService library = new LibraryService();

        assertThrows(RecordException.class, () -> library.findMaterial("missing"));
    }

    @Test
    void shouldRejectFindingUnknownMember() {
        LibraryService library = new LibraryService();

        assertThrows(RecordException.class, () -> library.findMember("missing"));
    }

    @Test
    void shouldRejectFindingUnknownLoanRecord() {
        LibraryService library = new LibraryService();

        assertThrows(RecordException.class, () -> library.findLoanRecord("missing"));
    }

    @Test
    void shouldExposeUnmodifiableMaterialCollection() {
        LibraryService library = libraryWithMaterialAndMember();
        Map<String, Material> materials = library.getAllMaterials();

        assertThrows(UnsupportedOperationException.class, () -> materials.clear());
    }

    @Test
    void shouldExposeUnmodifiableMemberAndLoanCollections() {
        LibraryService library = libraryWithMaterialAndMember();
        library.borrowMaterial("L-1", "S-1", "B-1", LOAN_DATE);

        assertThrows(UnsupportedOperationException.class, () -> library.getAllMembers().clear());
        assertThrows(UnsupportedOperationException.class, () -> library.getAllLoanRecords().clear());
    }

    @Test
    void shouldRejectNullLoanService() {
        assertThrows(InvalidOperationException.class, () -> new LibraryService(null));
    }

    @Test
    void shouldRejectNullLibrary() {
        assertThrows(
                InvalidOperationException.class,
                () -> new LibraryService(null, new LoanService())
        );
    }

    @Test
    void shouldUseAnInjectedLibraryForStorage() {
        Library library = new Library();
        LibraryService service = new LibraryService(library, new LoanService());
        Book material = book();

        service.addMaterial(material);

        assertEquals(material, library.findMaterial("B-1"));
    }

    private LibraryService libraryWithMaterialAndMember() {
        LibraryService library = new LibraryService();
        library.addMaterial(book());
        library.registerMember(student());
        return library;
    }

    private Book book() {
        return new Book("B-1", "Test Book", "Test Author", 2);
    }

    private Student student() {
        return new Student("S-1", "Test Student", "ST-1");
    }
}
