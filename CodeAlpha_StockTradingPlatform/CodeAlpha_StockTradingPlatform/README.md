# Stock Trading Platform 📈

A feature-rich stock trading simulator with live price simulation, user accounts, and portfolio management.

## Features
- ✅ User registration & login with persistent accounts
- ✅ Live market with 10 stocks (prices update every 10 seconds via multithreading)
- ✅ Buy and sell stocks with real-time P&L calculation
- ✅ Portfolio dashboard with total net worth
- ✅ Full transaction history with timestamps
- ✅ Stock search by symbol, name, or sector
- ✅ Manual price refresh
- ✅ Data saved between sessions (binary serialization)
- ✅ Starting balance: $100,000

## OOP Classes
- `Stock` — stock data + price simulation
- `User` — account, balance, holdings, transactions
- `Holding` — average price tracking per stock
- `Transaction` — buy/sell record
- `MarketService` — manages market + ScheduledExecutorService
- `AuthService` — user management + persistence

## How to Run
```bash
cd src
javac models/*.java utils/StockConsoleUtils.java services/*.java main/StockMain.java
java -cp . main.StockMain
```

## Author
CodeAlpha Java Internship — Task 2
