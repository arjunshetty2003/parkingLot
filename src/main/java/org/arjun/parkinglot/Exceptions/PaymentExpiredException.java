package org.arjun.parkinglot.Exceptions;

public class PaymentExpiredException extends BusinessRuleViolationException {
    public PaymentExpiredException(String message) {
        super(message);
    }
}
