package exception.payment;

import exception.LibraryException;

public class PaymentException extends LibraryException {
    public PaymentException(String message) {
        super(message);
    }
}