package org.creditcalculator.exception;

public class PaymentTypeException extends IllegalArgumentException
{
    private PaymentTypeException(String message) {
        super(message);
    }

    public static PaymentTypeException wrongPaymentType(int paymentType) {
        return new PaymentTypeException("Wrong payment type:  " + paymentType);
    }
}
