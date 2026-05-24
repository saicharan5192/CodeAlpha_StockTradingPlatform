package models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Records a single buy or sell transaction.
 */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public enum Type { BUY, SELL }

    private String symbol;
    private Type type;
    private int quantity;
    private double pricePerShare;
    private double totalAmount;
    private LocalDateTime timestamp;

    public Transaction(String symbol, Type type, int quantity, double pricePerShare) {
        this.symbol        = symbol;
        this.type          = type;
        this.quantity      = quantity;
        this.pricePerShare = pricePerShare;
        this.totalAmount   = quantity * pricePerShare;
        this.timestamp     = LocalDateTime.now();
    }

    public String getSymbol()       { return symbol; }
    public Type getType()           { return type; }
    public int getQuantity()        { return quantity; }
    public double getPricePerShare(){ return pricePerShare; }
    public double getTotalAmount()  { return totalAmount; }
    public String getTimestamp()    { return timestamp.format(FMT); }
}
