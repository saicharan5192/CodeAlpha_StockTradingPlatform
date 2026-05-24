package services;

import models.Stock;
import java.util.*;
import java.util.concurrent.*;

/**
 * Manages the stock market: price feed, search, and market data.
 * Uses a ScheduledExecutorService to simulate live price updates.
 */
public class MarketService {
    private final Map<String, Stock> stocks = new LinkedHashMap<>();
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();
    private volatile boolean liveUpdates = false;

    public MarketService() {
        // Seed market with 10 real-world-inspired stocks
        addStock("AAPL",  "Apple Inc.",           178.50, "Technology");
        addStock("GOOGL", "Alphabet Inc.",         140.25, "Technology");
        addStock("TSLA",  "Tesla Inc.",            240.00, "Automotive");
        addStock("AMZN",  "Amazon.com Inc.",       185.75, "E-Commerce");
        addStock("MSFT",  "Microsoft Corp.",       415.00, "Technology");
        addStock("NFLX",  "Netflix Inc.",          620.00, "Entertainment");
        addStock("NVDA",  "NVIDIA Corporation",    880.00, "Semiconductors");
        addStock("META",  "Meta Platforms Inc.",   510.00, "Social Media");
        addStock("JPM",   "JPMorgan Chase & Co.",  198.00, "Finance");
        addStock("TCS",   "Tata Consultancy Svcs", 40.50,  "IT Services");
    }

    private void addStock(String symbol, String name, double price, String sector) {
        stocks.put(symbol, new Stock(symbol, name, price, sector));
    }

    /** Start live price updates every N seconds. */
    public void startLivePrices(int intervalSeconds) {
        liveUpdates = true;
        scheduler.scheduleAtFixedRate(() -> {
            if (liveUpdates) stocks.values().forEach(Stock::updatePrice);
        }, intervalSeconds, intervalSeconds, TimeUnit.SECONDS);
    }

    public void stopLivePrices() {
        liveUpdates = false;
        scheduler.shutdown();
    }

    /** Update all prices once (manual refresh). */
    public void refreshPrices() {
        stocks.values().forEach(Stock::updatePrice);
    }

    public Optional<Stock> getStock(String symbol) {
        return Optional.ofNullable(stocks.get(symbol.toUpperCase()));
    }

    public List<Stock> searchByKeyword(String keyword) {
        String kw = keyword.toLowerCase();
        return stocks.values().stream()
            .filter(s -> s.getSymbol().toLowerCase().contains(kw)
                      || s.getCompanyName().toLowerCase().contains(kw)
                      || s.getSector().toLowerCase().contains(kw))
            .toList();
    }

    public Map<String, Stock> getAllStocks() { return stocks; }
}
