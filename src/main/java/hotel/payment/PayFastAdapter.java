package hotel.payment;

import com.thirdparty.PayFastClient;
import hotel.model.*;
public final class PayFastAdapter implements PaymentGateway {
    private final PayFastClient client;
    private final String key;
    public PayFastAdapter(PayFastClient client, String key) { this.client = client; this.key = key; }
    private void check(int code) {
        if (code != 0) throw new HotelException("PayFast declined: " + (code == 451 ? "over transaction limit" : "invalid amount"));
    }
    public String charge(String reference, Money amount) {
        check(client.makeTxn(key, amount.amount().movePointRight(2).longValueExact(), "USD"));
        return reference;
    }
    public void refund(String transaction, Money amount) {
        check(client.reverseTxn(key, amount.amount().movePointRight(2).longValueExact()));
    }
}

