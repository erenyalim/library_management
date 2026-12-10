package strategy;

import exception.rule.InvalidOperationException;
import java.util.List;
import model.base.Member;

public class DefaultLoanPolicyResolver implements LoanPolicyResolver {
    private final List<LoanPolicy> policies;

    public DefaultLoanPolicyResolver() {
        this(List.of(new StudentLoanPolicy(), new FacultyLoanPolicy()));
    }

    public DefaultLoanPolicyResolver(List<LoanPolicy> policies) {
        if (policies == null) {
            throw new InvalidOperationException("Loan policies cannot be null.");
        }
        if (policies.stream().anyMatch(policy -> policy == null)) {
            throw new InvalidOperationException("Loan policies cannot contain null.");
        }
        this.policies = List.copyOf(policies);
    }

    @Override
    public LoanPolicy resolve(Member member) {
        if (member == null) {
            throw new InvalidOperationException("Member cannot be null.");
        }

        List<LoanPolicy> matchingPolicies = policies.stream()
                .filter(policy -> policy.supports(member))
                .toList();
        if (matchingPolicies.isEmpty()) {
            throw new InvalidOperationException(
                    "No loan policy supports member type: " + member.getClass().getSimpleName()
            );
        }
        if (matchingPolicies.size() > 1) {
            throw new InvalidOperationException(
                    "Multiple loan policies support member type: " + member.getClass().getSimpleName()
            );
        }
        return matchingPolicies.get(0);
    }
}
