package model.material;

import exception.rule.InvalidOperationException;
import model.abstraction.Material;

public class Magazine extends Material {
    private static final int DEFAULT_LOAN_DAYS = 7;
    private final int issueNumber;

    public Magazine(String id, String title, int issueNumber, int totalCopies) {
        super(id, title, totalCopies);
        if (issueNumber <= 0) {
            throw new InvalidOperationException("Magazine issue number must be greater than zero.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public int getLoanDurationDays() {
        return DEFAULT_LOAN_DAYS;
    }

    public int getIssueNumber() {
        return issueNumber;
    }
}