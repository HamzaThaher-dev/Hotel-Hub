package hotel.model;

public enum Membership {
    REGULAR("1"), SILVER("0.95"), GOLD("0.90");
    private final String factor;
    Membership(String factor) { this.factor = factor; }
    public String factor() { return factor; }
}

