package models;

import java.io.Serializable;
import java.util.Random;

/**
 * Represents a stock with live-simulated price fluctuations.
 */
public class Stock implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Random rand = new Random();

    private String symbol;
    private String companyName;
    private double currentPrice;
    private double previousPrice;
    private double openPrice;
    private String sector;

    public Stock(String symbol, String companyName, double openPrice, String sector) {
        this.symbol      = symbol;
        this.companyName = companyName;
        this.currentPrice  = openPrice;
        this.previousPrice = openPrice;
        this.openPrice     = openPrice;
        this.sector        = sector;
    }

    /** Simulates live market price change (-3% to +3%). */
    public void updatePrice() {
        previousPrice = currentPrice;
        double change = (rand.nextDouble() * 6.0) - 3.0;   // -3% to +3%
        currentPrice = Math.max(0.01, currentPrice * (1 + change / 100));
        currentPrice = Math.round(currentPrice * 100.0) / 100.0;
    }

    public double getChangePercent() {
        return ((currentPrice - openPrice) / openPrice) * 100;
    }

    public double getChangeFromPrev() { return currentPrice - previousPrice; }
    public boolean isUp()             { return currentPrice >= previousPrice; }

    public String getSymbol()      { return symbol; }
    public String getCompanyName() { return companyName; }
    public double getCurrentPrice(){ return currentPrice; }
    public double getPreviousPrice(){ return previousPrice; }
    public double getOpenPrice()   { return openPrice; }
    public String getSector()      { return sector; }
}
