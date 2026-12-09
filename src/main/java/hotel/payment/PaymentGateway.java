package hotel.payment;

import hotel.model.Money;
public interface PaymentGateway {
    String charge(String reference, Money amount);
    void refund(String transaction, Money amount);
}

