package models;

import java.io.Serializable;
import java.util.*;

/**
 * Represents a trading user with balance, holdings, and transaction history.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username;
    private String password;   // hashed in real app; plain for simplicity here
    private double balance;
    private Map<String, Holding> portfolio;
    private List<Transaction> transactions;

    public User(String username, String password, double startingBalance) {
        this.username     = username;
        this.password     = password;
        this.balance      = startingBalance;
        this.portfolio    = new HashMap<>();
        this.transactions = new ArrayList<>();
    }

    public boolean checkPassword(String pw) { return password.equals(pw); }

    public boolean buy(Stock stock, int quantity) {
        double cost = stock.getCurrentPrice() * quantity;
        if (cost > balance) return false;
        balance -= cost;
        portfolio.merge(
            stock.getSymbol(),
            new Holding(stock.getSymbol(), quantity, stock.getCurrentPrice()),
            (existing, newH) -> { existing.addShares(quantity, stock.getCurrentPrice()); return existing; }
        );
        transactions.add(new Transaction(stock.getSymbol(), Transaction.Type.BUY, quantity, stock.getCurrentPrice()));
        return true;
    }

    public boolean sell(Stock stock, int quantity) {
        Holding h = portfolio.get(stock.getSymbol());
        if (h == null || h.getQuantity() < quantity) return false;
        balance += stock.getCurrentPrice() * quantity;
        h.removeShares(quantity);
        if (h.isEmpty()) portfolio.remove(stock.getSymbol());
        transactions.add(new Transaction(stock.getSymbol(), Transaction.Type.SELL, quantity, stock.getCurrentPrice()));
        return true;
    }

    public double getTotalPortfolioValue(Map<String, Stock> market) {
        return portfolio.values().stream()
            .mapToDouble(h -> {
                Stock s = market.get(h.getSymbol());
                return s != null ? h.getCurrentValue(s.getCurrentPrice()) : 0;
            }).sum();
    }

    public double getTotalProfitLoss(Map<String, Stock> market) {
        return portfolio.values().stream()
            .mapToDouble(h -> {
                Stock s = market.get(h.getSymbol());
                return s != null ? h.getProfitLoss(s.getCurrentPrice()) : 0;
            }).sum();
    }

    public String getUsername()          { return username; }
    public double getBalance()           { return balance; }
    public Map<String, Holding> getPortfolio() { return portfolio; }
    public List<Transaction> getTransactions()  { return transactions; }
}
