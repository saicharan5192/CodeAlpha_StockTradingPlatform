package main;

import models.*;
import services.*;
import utils.StockConsoleUtils;

import java.util.*;

/**
 * Main entry — Stock Trading Platform
 * CodeAlpha Java Internship — Task 2
 */
public class StockMain {
    private static final MarketService market = new MarketService();
    private static final AuthService   auth   = new AuthService();
    private static User currentUser = null;

    public static void main(String[] args) {
        showBanner();
        market.startLivePrices(10);   // prices update every 10 seconds

        Scanner sc = new Scanner(System.in);
        authLoop(sc);
        tradingLoop(sc);
        market.stopLivePrices();
    }

    // ── Authentication ──────────────────────────────────────────────────────
    static void authLoop(Scanner sc) {
        while (currentUser == null) {
            StockConsoleUtils.printHeader("LOGIN / REGISTER");
            System.out.println("  1. Login");
            System.out.println("  2. Register (get $100,000 starting balance)");
            System.out.println("  0. Exit");
            StockConsoleUtils.printLine();
            String choice = prompt(sc, "Choose");

            switch (choice) {
                case "1" -> {
                    String u = prompt(sc, "Username");
                    String p = prompt(sc, "Password");
                    Optional<User> opt = auth.login(u, p);
                    if (opt.isPresent()) {
                        currentUser = opt.get();
                        StockConsoleUtils.success("Welcome back, " + currentUser.getUsername() + "!");
                    } else {
                        StockConsoleUtils.error("Invalid credentials.");
                    }
                }
                case "2" -> {
                    String u = prompt(sc, "Choose username");
                    String p = prompt(sc, "Choose password");
                    if (auth.register(u, p)) {
                        currentUser = auth.login(u, p).orElse(null);
                        StockConsoleUtils.success("Account created! Balance: $100,000.00");
                    } else {
                        StockConsoleUtils.error("Username taken or invalid.");
                    }
                }
                case "0" -> { market.stopLivePrices(); System.exit(0); }
                default  -> StockConsoleUtils.error("Invalid option.");
            }
        }
    }

    // ── Main Trading Loop ───────────────────────────────────────────────────
    static void tradingLoop(Scanner sc) {
        boolean running = true;
        while (running) {
            showTradingMenu();
            String choice = prompt(sc, "Choose");
            switch (choice) {
                case "1" -> viewMarket();
                case "2" -> searchStock(sc);
                case "3" -> buyStock(sc);
                case "4" -> sellStock(sc);
                case "5" -> viewPortfolio();
                case "6" -> viewTransactionHistory();
                case "7" -> market.refreshPrices();
                case "0" -> {
                    auth.saveUsers();
                    StockConsoleUtils.printHeader("Session Saved. Goodbye!");
                    running = false;
                }
                default -> StockConsoleUtils.error("Invalid option.");
            }
        }
    }

    // ── Features ─────────────────────────────────────────────────────────────
    static void viewMarket() {
        StockConsoleUtils.printHeader("LIVE MARKET DATA");
        System.out.printf("  %-6s %-26s %-10s %-10s %-8s%n",
                "Symbol", "Company", "Price($)", "Change%", "Sector");
        StockConsoleUtils.printLine();
        for (Stock s : market.getAllStocks().values()) {
            double chg = s.getChangePercent();
            String arrow = chg >= 0 ? StockConsoleUtils.GREEN + "▲" : StockConsoleUtils.RED + "▼";
            System.out.printf("  %-6s %-26s %-10.2f %s%-8.2f%s %-12s%n",
                    s.getSymbol(), s.getCompanyName(), s.getCurrentPrice(),
                    arrow, Math.abs(chg), StockConsoleUtils.RESET, s.getSector());
        }
        System.out.printf("%n  " + StockConsoleUtils.YELLOW + "Your Balance: $%.2f%n" + StockConsoleUtils.RESET,
                currentUser.getBalance());
    }

    static void searchStock(Scanner sc) {
        StockConsoleUtils.printHeader("SEARCH STOCK");
        String kw = prompt(sc, "Enter symbol, company, or sector");
        List<Stock> results = market.searchByKeyword(kw);
        if (results.isEmpty()) { StockConsoleUtils.error("No stocks found."); return; }
        System.out.printf("  Found %d result(s):%n", results.size());
        for (Stock s : results) {
            System.out.printf("  [%s] %s — $%.2f (%s)%n",
                    s.getSymbol(), s.getCompanyName(), s.getCurrentPrice(), s.getSector());
        }
    }

    static void buyStock(Scanner sc) {
        StockConsoleUtils.printHeader("BUY STOCK");
        String symbol = prompt(sc, "Enter stock symbol").toUpperCase();
        Optional<Stock> opt = market.getStock(symbol);
        if (opt.isEmpty()) { StockConsoleUtils.error("Stock not found."); return; }

        Stock s = opt.get();
        System.out.printf("  %s — %s | Current Price: $%.2f%n",
                s.getSymbol(), s.getCompanyName(), s.getCurrentPrice());
        System.out.printf("  Your Balance: $%.2f%n", currentUser.getBalance());

        try {
            int qty = Integer.parseInt(prompt(sc, "Number of shares to buy"));
            if (qty <= 0) { StockConsoleUtils.error("Quantity must be positive."); return; }
            double cost = s.getCurrentPrice() * qty;
            System.out.printf("  Total Cost: $%.2f%n", cost);
            if (currentUser.buy(s, qty)) {
                StockConsoleUtils.success(String.format("Bought %d shares of %s at $%.2f each.", qty, symbol, s.getCurrentPrice()));
                System.out.printf("  Remaining Balance: $%.2f%n", currentUser.getBalance());
                auth.saveUsers();
            } else {
                StockConsoleUtils.error("Insufficient funds. You need $" + String.format("%.2f", cost));
            }
        } catch (NumberFormatException e) {
            StockConsoleUtils.error("Invalid quantity.");
        }
    }

    static void sellStock(Scanner sc) {
        StockConsoleUtils.printHeader("SELL STOCK");
        if (currentUser.getPortfolio().isEmpty()) {
            StockConsoleUtils.info("Your portfolio is empty."); return;
        }
        String symbol = prompt(sc, "Enter stock symbol to sell").toUpperCase();
        Optional<Stock> opt = market.getStock(symbol);
        if (opt.isEmpty()) { StockConsoleUtils.error("Stock not found."); return; }

        Stock s = opt.get();
        Holding h = currentUser.getPortfolio().get(symbol);
        if (h == null) { StockConsoleUtils.error("You don't hold this stock."); return; }

        System.out.printf("  Holdings: %d shares | Avg Buy: $%.2f | Current: $%.2f%n",
                h.getQuantity(), h.getAverageBuyPrice(), s.getCurrentPrice());
        try {
            int qty = Integer.parseInt(prompt(sc, "Shares to sell (max " + h.getQuantity() + ")"));
            if (qty <= 0) { StockConsoleUtils.error("Quantity must be positive."); return; }
            if (currentUser.sell(s, qty)) {
                double pl = (s.getCurrentPrice() - h.getAverageBuyPrice()) * qty;
                String plStr = pl >= 0 ? StockConsoleUtils.GREEN + "+$" + String.format("%.2f", pl) + StockConsoleUtils.RESET
                                       : StockConsoleUtils.RED   + "-$" + String.format("%.2f", Math.abs(pl)) + StockConsoleUtils.RESET;
                StockConsoleUtils.success("Sold " + qty + " shares of " + symbol + " | P&L: " + plStr);
                auth.saveUsers();
            } else {
                StockConsoleUtils.error("Sell failed. Check quantity.");
            }
        } catch (NumberFormatException e) {
            StockConsoleUtils.error("Invalid quantity.");
        }
    }

    static void viewPortfolio() {
        StockConsoleUtils.printHeader("MY PORTFOLIO — " + currentUser.getUsername().toUpperCase());
        Map<String, Holding> port = currentUser.getPortfolio();
        if (port.isEmpty()) {
            StockConsoleUtils.info("No holdings yet. Start buying!"); return;
        }

        System.out.printf("  %-6s %-8s %-12s %-12s %-12s %-10s%n",
                "Symbol", "Qty", "Avg Buy($)", "Current($)", "Value($)", "P&L($)");
        StockConsoleUtils.printLine();

        double totalValue = 0, totalPL = 0;
        for (Holding h : port.values()) {
            Optional<Stock> opt = market.getStock(h.getSymbol());
            if (opt.isEmpty()) continue;
            Stock s   = opt.get();
            double pl = h.getProfitLoss(s.getCurrentPrice());
            double val= h.getCurrentValue(s.getCurrentPrice());
            totalValue += val;
            totalPL    += pl;
            String plStr = pl >= 0
                ? StockConsoleUtils.GREEN + String.format("+%.2f", pl) + StockConsoleUtils.RESET
                : StockConsoleUtils.RED   + String.format("%.2f", pl)  + StockConsoleUtils.RESET;
            System.out.printf("  %-6s %-8d %-12.2f %-12.2f %-12.2f %s%n",
                    h.getSymbol(), h.getQuantity(), h.getAverageBuyPrice(),
                    s.getCurrentPrice(), val, plStr);
        }

        StockConsoleUtils.printLine();
        System.out.printf("  Total Portfolio Value : $%.2f%n", totalValue);
        System.out.printf("  Cash Balance          : $%.2f%n", currentUser.getBalance());
        System.out.printf("  Total Net Worth       : $%.2f%n", totalValue + currentUser.getBalance());
        String plLabel = totalPL >= 0 ? StockConsoleUtils.GREEN + "+" : StockConsoleUtils.RED;
        System.out.printf("  Total P&L             : %s$%.2f%s%n", plLabel, Math.abs(totalPL), StockConsoleUtils.RESET);
    }

    static void viewTransactionHistory() {
        StockConsoleUtils.printHeader("TRANSACTION HISTORY");
        List<Transaction> tx = currentUser.getTransactions();
        if (tx.isEmpty()) { StockConsoleUtils.info("No transactions yet."); return; }

        System.out.printf("  %-12s %-6s %-8s %-12s %-14s %-20s%n",
                "Type", "Symbol", "Qty", "Price($)", "Total($)", "Timestamp");
        StockConsoleUtils.printLine();
        for (Transaction t : tx) {
            String type = t.getType() == Transaction.Type.BUY
                ? StockConsoleUtils.GREEN + "BUY " + StockConsoleUtils.RESET
                : StockConsoleUtils.RED   + "SELL" + StockConsoleUtils.RESET;
            System.out.printf("  %s       %-6s %-8d %-12.2f %-14.2f %-20s%n",
                    type, t.getSymbol(), t.getQuantity(),
                    t.getPricePerShare(), t.getTotalAmount(), t.getTimestamp());
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    static void showBanner() {
        System.out.println(StockConsoleUtils.CYAN + StockConsoleUtils.BOLD);
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║       STOCK TRADING PLATFORM v1.0              ║");
        System.out.println("  ║       CodeAlpha Java Internship — Task 2       ║");
        System.out.println("  ║       Prices update every 10 seconds           ║");
        System.out.println("  ╚══════════════════════════════════════════════════╝");
        System.out.println(StockConsoleUtils.RESET);
    }

    static void showTradingMenu() {
        StockConsoleUtils.printHeader("TRADING DASHBOARD");
        System.out.printf("  " + StockConsoleUtils.YELLOW + "User: %s | Balance: $%.2f%n" + StockConsoleUtils.RESET,
                currentUser.getUsername(), currentUser.getBalance());
        StockConsoleUtils.printLine();
        System.out.println("  1. View Live Market");
        System.out.println("  2. Search Stock");
        System.out.println("  3. Buy Stock");
        System.out.println("  4. Sell Stock");
        System.out.println("  5. My Portfolio");
        System.out.println("  6. Transaction History");
        System.out.println("  7. Refresh Prices");
        System.out.println("  0. Save & Logout");
        StockConsoleUtils.printLine();
    }

    static String prompt(Scanner sc, String label) {
        System.out.print(StockConsoleUtils.BLUE + "  " + label + ": " + StockConsoleUtils.RESET);
        return sc.nextLine().trim();
    }
}
