package exception.rule;

import exception.LibraryException;

public class BusinessRuleException extends LibraryException {
    public BusinessRuleException(String message) {
        super(message);
    }
}