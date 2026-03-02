# 🪙 Bitcoin Price Alert System

A simple Java application that monitors the **Bitcoin/USD price every 60 seconds** using the [Tatum Platform API](https://tatum.io) and prints console alerts when the price crosses defined thresholds.

## What it does

- Polls the Tatum API for the live BTC/USD price every 60 seconds
- Prints the current price with a timestamp on every check
- Fires a **LOW alert** if the price drops below **$40,000**
- Fires a **HIGH alert** if the price rises above **$120,000**
- Runs continuously until you press `Ctrl+C`

### Example output

```
╔════════════════════════════════════════╗
║   🪙  Bitcoin Price Alert System        ║
╠════════════════════════════════════════╣
║  Polling every 60 seconds...           ║
║  Alerts: Below $40,000 / Above $120,000║
║  Press Ctrl+C to stop                  ║
╚════════════════════════════════════════╝

[14:32:07] Bitcoin Price: $97,543.21
           Status: Normal (between $40,000 and $120,000)

[14:33:07] Bitcoin Price: $121,002.00

╔══════════════════════════════════════╗
║  🔔 PRICE ALERT: HIGH ⬆             ║
╠══════════════════════════════════════╣
║  Current Price : $121,002.00        ║
║  Reason        : Price surged ABOVE $120,000 ║
║  Time          : 2024-05-10 14:33:07║
╚══════════════════════════════════════╝
```

## Requirements

- **Java 17+**
- **Maven 3.6+**
- A free **Tatum API key** — sign up at [dashboard.tatum.io](https://dashboard.tatum.io)

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/bitcoin-price-alert.git
cd bitcoin-price-alert
```

### 2. Set your Tatum API key

```bash
export TATUM_API_KEY=your_api_key_here
```

### 3. Build

```bash
mvn clean package
```

This creates `target/bitcoin-price-alert.jar`.

### 4. Run

```bash
java -jar target/bitcoin-price-alert.jar
```

Press **Ctrl+C** to stop.

## Customising the thresholds

Open `src/main/java/com/pricealert/PriceChecker.java` and edit the two constants near the top:

```java
private static final double LOW_THRESHOLD  = 40_000.0;  // alert below this
private static final double HIGH_THRESHOLD = 120_000.0; // alert above this
```

Then rebuild with `mvn clean package`.

## Project Structure

```
bitcoin-price-alert/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/pricealert/
                ├── Main.java            # Entry point — starts the timer
                ├── PriceChecker.java    # Threshold logic and alert formatting
                └── TatumApiClient.java  # HTTP call to Tatum API + JSON parsing
```

## Why no external libraries?

The project uses **only the Java standard library** (`java.net.http.HttpClient`, introduced in Java 11). No Gson, no Jackson, no OkHttp. This keeps the project easy to build, understand, and run anywhere Java is installed.

## API Reference

- [Tatum Exchange Rate endpoint](https://apidoc.tatum.io/tag/Exchange-rate#operation/getExchangeRate)
- Endpoint: `GET https://api.tatum.io/v3/tatum/rate/BTC?basePair=USD`

## License

MIT
