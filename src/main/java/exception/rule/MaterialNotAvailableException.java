package exception.rule;

public class MaterialNotAvailableException extends BusinessRuleException {
    public MaterialNotAvailableException(String message) {
        super(message);
    }
}