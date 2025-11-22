package de.opalium.trade.sell;

/**
 * Simple DTO to represent sell operation outcomes.
 */
public class SellTransactionResult {
    private final int amount;
    private final double price;
    private final boolean success;
    private final boolean hasWorth;

    private SellTransactionResult(int amount, double price, boolean success, boolean hasWorth) {
        this.amount = amount;
        this.price = price;
        this.success = success;
        this.hasWorth = hasWorth;
    }

    public static SellTransactionResult sold(int amount, double price) {
        return new SellTransactionResult(amount, price, true, true);
    }

    public static SellTransactionResult noWorth() {
        return new SellTransactionResult(0, 0D, false, false);
    }

    public int getAmount() {
        return amount;
    }

    public double getPrice() {
        return price;
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean hasWorth() {
        return hasWorth;
    }
}
