package strategy;

import model.base.Member;

public interface LoanPolicyResolver {
    LoanPolicy resolve(Member member);
}
