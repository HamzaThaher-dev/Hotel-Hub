package hotel.payment;

import hotel.model.Money;
public record Receipt(PaymentGateway provider, String transaction) {
    public void refund(Money amount) { provider.refund(transaction, amount); }
}

