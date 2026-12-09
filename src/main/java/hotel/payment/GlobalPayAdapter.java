package hotel.payment;

import com.thirdparty.GlobalPayGateway;
import hotel.model.*;
public final class GlobalPayAdapter implements PaymentGateway {
    private final GlobalPayGateway client;
    private final String token;
    public GlobalPayAdapter(GlobalPayGateway client, String token) { this.client = client; this.token = token; }
    public String charge(String reference, Money amount) {
        try { return client.charge(token, amount.amount(), "USD", reference); }
        catch (GlobalPayGateway.GlobalPayException e) { throw new HotelException("GlobalPay declined: " + e.getMessage()); }
    }
    public void refund(String transaction, Money amount) {
        try { client.refund(token, transaction, amount.amount()); }
        catch (GlobalPayGateway.GlobalPayException e) { throw new HotelException("GlobalPay refund failed: " + e.getMessage()); }
    }
}

