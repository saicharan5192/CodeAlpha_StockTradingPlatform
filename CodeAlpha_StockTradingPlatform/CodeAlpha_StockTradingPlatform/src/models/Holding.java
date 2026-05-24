package models;

import java.io.Serializable;

/**
 * Represents shares held for a specific stock, with average buy price tracking.
 */
public class Holding implements Serializable {
    private static final long serialVersionUID = 1L;

    private String symbol;
    private int quantity;
    private double averageBuyPrice;
    private double totalInvested;

    public Holding(String symbol, int quantity, double buyPrice) {
        this.symbol        = symbol;
        this.quantity      = quantity;
        this.averageBuyPrice = buyPrice;
        this.totalInvested = quantity * buyPrice;
    }

    /** Add more shares (updates average buy price). */
    public void addShares(int qty, double price) {
        totalInvested   += qty * price;
        quantity        += qty;
        averageBuyPrice  = totalInvested / quantity;
    }

    /** Remove shares on sell. Returns false if insufficient. */
    public boolean removeShares(int qty) {
        if (qty > quantity) return false;
        totalInvested   -= qty * averageBuyPrice;
        quantity        -= qty;
        return true;
    }

    public double getProfitLoss(double currentPrice) {
        return (currentPrice - averageBuyPrice) * quantity;
    }

    public double getCurrentValue(double currentPrice) {
        return currentPrice * quantity;
    }

    public String getSymbol()          { return symbol; }
    public int getQuantity()           { return quantity; }
    public double getAverageBuyPrice() { return averageBuyPrice; }
    public double getTotalInvested()   { return totalInvested; }
    public boolean isEmpty()           { return quantity == 0; }
}
