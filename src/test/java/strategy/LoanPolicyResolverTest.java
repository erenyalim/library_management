package strategy;

import exception.rule.InvalidOperationException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import model.base.Material;
import model.base.Member;
import model.member.FacultyMember;
import model.member.Student;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoanPolicyResolverTest {

    @Test
    void shouldResolvePolicyForBuiltInMemberTypes() {
        LoanPolicyResolver resolver = new DefaultLoanPolicyResolver();

        assertInstanceOf(
                StudentLoanPolicy.class,
                resolver.resolve(new Student("S-1", "Student", "ST-1"))
        );
        assertInstanceOf(
                FacultyLoanPolicy.class,
                resolver.resolve(new FacultyMember("F-1", "Faculty", "Science"))
        );
    }

    @Test
    void shouldResolveAnAdditionalMemberPolicyWithoutChangingResolverCode() {
        LoanPolicyResolver resolver = new DefaultLoanPolicyResolver(
                List.of(new AdditionalMemberLoanPolicy())
        );

        assertInstanceOf(
                AdditionalMemberLoanPolicy.class,
                resolver.resolve(new AdditionalMember("A-1", "Additional Member"))
        );
    }

    @Test
    void shouldRejectMemberWithoutMatchingPolicy() {
        LoanPolicyResolver resolver = new DefaultLoanPolicyResolver(List.of());

        assertThrows(
                InvalidOperationException.class,
                () -> resolver.resolve(new AdditionalMember("A-1", "Additional Member"))
        );
    }

    @Test
    void shouldRejectAmbiguousPolicyConfiguration() {
        LoanPolicyResolver resolver = new DefaultLoanPolicyResolver(
                List.of(new StudentLoanPolicy(), new StudentLoanPolicy())
        );

        assertThrows(
                InvalidOperationException.class,
                () -> resolver.resolve(new Student("S-1", "Student", "ST-1"))
        );
    }

    @Test
    void shouldRejectNullMember() {
        assertThrows(InvalidOperationException.class, () -> new DefaultLoanPolicyResolver().resolve(null));
    }

    @Test
    void shouldRejectNullPolicyList() {
        assertThrows(InvalidOperationException.class, () -> new DefaultLoanPolicyResolver(null));
    }

    @Test
    void shouldRejectNullEntryInPolicyList() {
        List<LoanPolicy> policies = new ArrayList<>();
        policies.add(null);

        assertThrows(InvalidOperationException.class, () -> new DefaultLoanPolicyResolver(policies));
    }

    private static class AdditionalMember extends Member {
        private AdditionalMember(String id, String fullName) {
            super(id, fullName);
        }
    }

    private static class AdditionalMemberLoanPolicy implements LoanPolicy {
        @Override
        public boolean supports(Member member) {
            return member instanceof AdditionalMember;
        }

        @Override
        public int getMaxActiveLoans() {
            return 1;
        }

        @Override
        public int calculateLoanDays(Member member, Material material) {
            return 1;
        }

        @Override
        public BigDecimal calculatePenalty(Member member, Material material, long overdueDays) {
            return BigDecimal.ZERO;
        }
    }
}
