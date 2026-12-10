package service;

import exception.payment.PaymentException;
import exception.rule.InvalidOperationException;
import exception.rule.MaterialNotAvailableException;
import java.math.BigDecimal;
import java.time.LocalDate;
import model.base.Material;
import model.base.Member;
import model.loan.LoanRecord;
import model.material.Book;
import model.member.FacultyMember;
import model.member.Student;
import org.junit.jupiter.api.Test;
import strategy.FacultyLoanPolicy;
import strategy.LoanPolicy;
import strategy.StudentLoanPolicy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoanServiceTest {
    private static final LocalDate LOAN_DATE = LocalDate.of(2026, 1, 1);
    private final LoanService service = new LoanService();

    @Test
    void shouldResolveStudentPolicy() {
        assertInstanceOf(
                StudentLoanPolicy.class,
                service.resolvePolicyForMember(new Student("S-1", "Test Student", "ST-1"))
        );
    }

    @Test
    void shouldResolveFacultyPolicy() {
        assertInstanceOf(
                FacultyLoanPolicy.class,
                service.resolvePolicyForMember(new FacultyMember("F-1", "Test Faculty", "Science"))
        );
    }

    @Test
    void shouldRejectNullMemberWhenResolvingPolicy() {
        assertThrows(InvalidOperationException.class, () -> service.resolvePolicyForMember(null));
    }

    @Test
    void shouldRejectUnsupportedMemberTypeWhenResolvingPolicy() {
        Member unsupportedMember = new Member("M-1", "Other Member") { };

        assertThrows(
                InvalidOperationException.class,
                () -> service.resolvePolicyForMember(unsupportedMember)
        );
    }

    @Test
    void shouldUseAnInjectedPolicyResolver() {
        LoanService service = new LoanService(
                member -> new StudentLoanPolicy()
        );

        assertInstanceOf(
                StudentLoanPolicy.class,
                service.resolvePolicyForMember(student())
        );
    }

    @Test
    void shouldRejectNullPolicyResolver() {
        assertThrows(InvalidOperationException.class, () -> new LoanService(null));
    }

    @Test
    void shouldBorrowMaterialAndUpdateMemberAndInventory() {
        Student member = student();
        Book material = book(2);

        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);

        assertEquals(LOAN_DATE.plusDays(14), record.getDueDate());
        assertEquals(1, member.getActiveLoanCount());
        assertEquals(1, material.getAvailableCopies());
    }

    @Test
    void shouldRejectBorrowingWhenMemberReachedLoanLimit() {
        Student member = student();
        Book material = book(5);
        for (int i = 0; i < 3; i++) {
            service.borrowMaterial("L-" + i, member, material, LOAN_DATE);
        }

        assertThrows(
                InvalidOperationException.class,
                () -> service.borrowMaterial("L-4", member, material, LOAN_DATE)
        );
        assertEquals(3, member.getActiveLoanCount());
    }

    @Test
    void shouldRejectBorrowingWhenMaterialIsUnavailable() {
        Student member = student();
        Book material = book(1);
        service.borrowMaterial("L-1", member, material, LOAN_DATE);

        assertThrows(
                MaterialNotAvailableException.class,
                () -> service.borrowMaterial("L-2", member, material, LOAN_DATE)
        );
        assertEquals(1, member.getActiveLoanCount());
        assertEquals(0, material.getAvailableCopies());
    }

    @Test
    void shouldRejectBorrowingWhenMemberHasUnpaidPenalty() {
        Student member = student();
        Book material = book(1);
        member.addPenalty(new BigDecimal("1.00"));

        assertThrows(
                InvalidOperationException.class,
                () -> service.borrowMaterial("L-1", member, material, LOAN_DATE)
        );
        assertEquals(0, member.getActiveLoanCount());
        assertEquals(1, material.getAvailableCopies());
        assertEquals(new BigDecimal("1.00"), member.getUnpaidPenalty());
    }

    @Test
    void shouldRejectBlankLoanId() {
        assertThrows(
                InvalidOperationException.class,
                () -> service.borrowMaterial(" ", student(), book(1), LOAN_DATE)
        );
    }

    @Test
    void shouldRejectNullMaterialWhenBorrowing() {
        assertThrows(
                InvalidOperationException.class,
                () -> service.borrowMaterial("L-1", student(), null, LOAN_DATE)
        );
    }

    @Test
    void shouldRejectPolicyThatDoesNotMatchMemberType() {
        Student member = student();
        Book material = book(1);

        assertThrows(
                InvalidOperationException.class,
                () -> service.borrowMaterial(
                        "L-1",
                        member,
                        material,
                        new FacultyLoanPolicy(),
                        LOAN_DATE
                )
        );
        assertEquals(0, member.getActiveLoanCount());
        assertEquals(1, material.getAvailableCopies());
    }

    @Test
    void shouldRejectNullPolicyInExplicitBorrowOverload() {
        assertThrows(
                InvalidOperationException.class,
                () -> service.borrowMaterial("L-1", student(), book(1), null, LOAN_DATE)
        );
    }

    @Test
    void shouldRejectNullLoanDateInBorrowOverload() {
        assertThrows(
                InvalidOperationException.class,
                () -> service.borrowMaterial("L-1", student(), book(1), null)
        );
    }

    @Test
    void shouldBorrowMaterialWithExplicitMatchingPolicy() {
        Student member = student();
        Book material = book(1);

        LoanRecord record = service.borrowMaterial(
                "L-1",
                member,
                material,
                new StudentLoanPolicy(),
                LOAN_DATE
        );

        assertEquals(LOAN_DATE.plusDays(14), record.getDueDate());
    }

    @Test
    void shouldRejectPolicyThatCalculatesNonPositiveLoanDuration() {
        LoanPolicy invalidPolicy = new StudentLoanPolicy() {
            @Override
            public int calculateLoanDays(Member member, Material material) {
                return 0;
            }
        };

        assertThrows(
                InvalidOperationException.class,
                () -> service.borrowMaterial("L-1", student(), book(1), invalidPolicy, LOAN_DATE)
        );
    }

    @Test
    void shouldCalculateLateFeeForOverdueLoan() {
        Student member = student();
        Book material = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);

        BigDecimal fee = service.calculateLateFee(
                record,
                member,
                material,
                LOAN_DATE.plusDays(16)
        );

        assertEquals(new BigDecimal("10.00"), fee);
    }

    @Test
    void shouldRejectLateFeeCalculationForMismatchedMember() {
        Student member = student();
        Book material = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);

        assertThrows(
                InvalidOperationException.class,
                () -> service.calculateLateFee(
                        record,
                        new Student("S-2", "Another Student", "ST-2"),
                        material,
                        LOAN_DATE.plusDays(16)
                )
        );
    }

    @Test
    void shouldRejectLateFeeCalculationWithNullArguments() {
        assertThrows(
                InvalidOperationException.class,
                () -> service.calculateLateFee(
                        null,
                        student(),
                        book(1),
                        LOAN_DATE
                )
        );
    }

    @Test
    void shouldCalculateLateFeeWithExplicitMatchingPolicy() {
        Student member = student();
        Book material = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);

        BigDecimal fee = service.calculateLateFee(
                record,
                member,
                material,
                new StudentLoanPolicy(),
                LOAN_DATE.plusDays(15)
        );

        assertEquals(new BigDecimal("5.00"), fee);
    }

    @Test
    void shouldRejectMismatchedPolicyInExplicitLateFeeOverload() {
        Student member = student();
        Book material = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);

        assertThrows(
                InvalidOperationException.class,
                () -> service.calculateLateFee(
                        record,
                        member,
                        material,
                        new FacultyLoanPolicy(),
                        LOAN_DATE.plusDays(15)
                )
        );
    }

    @Test
    void shouldRejectMismatchedMaterialWhenCalculatingLateFee() {
        Student member = student();
        Book borrowedMaterial = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, borrowedMaterial, LOAN_DATE);
        Book otherMaterial = new Book("B-2", "Other Book", "Other Author", 1);

        assertThrows(
                InvalidOperationException.class,
                () -> service.calculateLateFee(
                        record,
                        member,
                        otherMaterial,
                        new StudentLoanPolicy(),
                        LOAN_DATE.plusDays(15)
                )
        );
    }

    @Test
    void shouldReturnMaterialAndApplyLatePenalty() {
        Student member = student();
        Book material = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);

        BigDecimal fee = service.returnMaterial(
                record,
                member,
                material,
                LOAN_DATE.plusDays(16)
        );

        assertEquals(new BigDecimal("10.00"), fee);
        assertEquals(new BigDecimal("10.00"), member.getUnpaidPenalty());
        assertEquals(0, member.getActiveLoanCount());
        assertEquals(1, material.getAvailableCopies());
        assertEquals(LOAN_DATE.plusDays(16), record.getReturnDate());
    }

    @Test
    void shouldRejectReturningAnAlreadyReturnedLoan() {
        Student member = student();
        Book material = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);
        service.returnMaterial(record, member, material, LOAN_DATE.plusDays(1));

        assertThrows(
                InvalidOperationException.class,
                () -> service.returnMaterial(record, member, material, LOAN_DATE.plusDays(2))
        );
    }

    @Test
    void shouldRejectReturnDateBeforeLoanDate() {
        Student member = student();
        Book material = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);

        assertThrows(
                InvalidOperationException.class,
                () -> service.returnMaterial(record, member, material, LOAN_DATE.minusDays(1))
        );
        assertEquals(1, member.getActiveLoanCount());
    }

    @Test
    void shouldRejectReturnWithNullDate() {
        Student member = student();
        Book material = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);

        assertThrows(
                InvalidOperationException.class,
                () -> service.returnMaterial(record, member, material, null)
        );
        assertEquals(1, member.getActiveLoanCount());
    }

    @Test
    void shouldReturnMaterialWithExplicitMatchingPolicy() {
        Student member = student();
        Book material = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);

        BigDecimal fee = service.returnMaterial(
                record,
                member,
                material,
                new StudentLoanPolicy(),
                LOAN_DATE.plusDays(1)
        );

        assertEquals(BigDecimal.ZERO, fee);
        assertEquals(0, member.getActiveLoanCount());
        assertEquals(1, material.getAvailableCopies());
    }

    @Test
    void shouldRejectMismatchedPolicyInExplicitReturnOverloadWithoutChangingState() {
        Student member = student();
        Book material = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);

        assertThrows(
                InvalidOperationException.class,
                () -> service.returnMaterial(
                        record,
                        member,
                        material,
                        new FacultyLoanPolicy(),
                        LOAN_DATE.plusDays(1)
                )
        );
        assertEquals(1, member.getActiveLoanCount());
        assertEquals(0, material.getAvailableCopies());
        assertFalse(record.isReturned());
    }

    @Test
    void shouldRejectMismatchedMaterialWhenReturningWithoutChangingState() {
        Student member = student();
        Book borrowedMaterial = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, borrowedMaterial, LOAN_DATE);
        Book otherMaterial = new Book("B-2", "Other Book", "Other Author", 1);

        assertThrows(
                InvalidOperationException.class,
                () -> service.returnMaterial(
                        record,
                        member,
                        otherMaterial,
                        new StudentLoanPolicy(),
                        LOAN_DATE.plusDays(1)
                )
        );
        assertEquals(1, member.getActiveLoanCount());
        assertEquals(0, borrowedMaterial.getAvailableCopies());
        assertEquals(1, otherMaterial.getAvailableCopies());
        assertFalse(record.isReturned());
    }

    @Test
    void shouldPreserveLoanStateWhenPenaltyPolicyReturnsNull() {
        Student member = student();
        Book material = book(1);
        LoanRecord record = service.borrowMaterial("L-1", member, material, LOAN_DATE);
        LoanPolicy invalidPolicy = new StudentLoanPolicy() {
            @Override
            public BigDecimal calculatePenalty(Member ignoredMember, Material ignoredMaterial, long overdueDays) {
                return null;
            }
        };

        assertThrows(
                InvalidOperationException.class,
                () -> service.returnMaterial(
                        record,
                        member,
                        material,
                        invalidPolicy,
                        LOAN_DATE.plusDays(15)
                )
        );
        assertEquals(1, member.getActiveLoanCount());
        assertEquals(0, material.getAvailableCopies());
        assertEquals(BigDecimal.ZERO, member.getUnpaidPenalty());
        assertFalse(record.isReturned());
    }

    @Test
    void shouldAcceptPartialPenaltyPayment() {
        Student member = student();
        member.addPenalty(new BigDecimal("10.00"));

        service.payPenalty(member, new BigDecimal("4.00"));

        assertEquals(new BigDecimal("6.00"), member.getUnpaidPenalty());
    }

    @Test
    void shouldRejectPenaltyPaymentWhenAmountIsNotPositive() {
        assertThrows(
                PaymentException.class,
                () -> service.payPenalty(student(), BigDecimal.ZERO)
        );
    }

    @Test
    void shouldRejectPenaltyPaymentWhenMemberHasNoPenalty() {
        assertThrows(
                PaymentException.class,
                () -> service.payPenalty(student(), BigDecimal.ONE)
        );
    }

    @Test
    void shouldRejectPenaltyPaymentAboveOutstandingAmount() {
        Student member = student();
        member.addPenalty(new BigDecimal("5.00"));

        assertThrows(
                PaymentException.class,
                () -> service.payPenalty(member, new BigDecimal("6.00"))
        );
        assertEquals(new BigDecimal("5.00"), member.getUnpaidPenalty());
    }

    @Test
    void shouldRejectNullMemberForPenaltyPayment() {
        assertThrows(
                InvalidOperationException.class,
                () -> service.payPenalty(null, BigDecimal.ONE)
        );
    }

    @Test
    void shouldRejectNullPenaltyPaymentAmount() {
        Student member = student();
        member.addPenalty(new BigDecimal("5.00"));

        assertThrows(
                PaymentException.class,
                () -> service.payPenalty(member, null)
        );
    }

    private Student student() {
        return new Student("S-1", "Test Student", "ST-1");
    }

    private Book book(int copies) {
        return new Book("B-1", "Test Book", "Test Author", copies);
    }
}
