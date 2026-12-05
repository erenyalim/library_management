package exception.rule;

public class InvalidOperationException extends BusinessRuleException {
    public InvalidOperationException(String message) {
        super(message);
    }
}