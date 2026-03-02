package com.pricealert;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Entry point for the Bitcoin Price Alert System.
 *
 * Starts a repeating timer that checks the BTC/USD price every 60 seconds
 * using the Tatum API, and prints an alert if the price breaches the
 * configured thresholds.
 *
 * Prerequisites:
 *   - Java 17+
 *   - TATUM_API_KEY environment variable set (free key at dashboard.tatum.io)
 *
 * Run:
 *   export TATUM_API_KEY=your_key_here (for mac/linux)
 *   $env:TATUM_API_KEY="your_mainnet_key_here" (for windows Powershell)
 *   java -jar target/bitcoin-price-alert.jar
 */
public class Main {

    // How often to poll the price, in milliseconds (60 000 ms = 1 minute)
    private static final long POLL_INTERVAL_MS = 60_000;

    public static void main(String[] args) {

        // Print startup banner
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║   🪙  Bitcoin Price Alert System        ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.printf( "║  Polling every %-24s║%n",
                (POLL_INTERVAL_MS / 1000) + " seconds...");
        System.out.println("║  Alerts: Below $40,000 / Above $120,000║");
        System.out.println("║  Press Ctrl+C to stop                  ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println();

        // Create a background timer thread
        Timer timer = new Timer("price-checker-thread");

        // Schedule the price check:
        //   - delay = 0         → run immediately on startup
        //   - period = 60 000ms → then repeat every 60 seconds
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                PriceChecker.checkPrice();
            }
        }, 0, POLL_INTERVAL_MS);

        // Keep the main thread alive so the timer keeps running.
        // The user stops the app with Ctrl+C.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down Bitcoin Price Alert System. Goodbye!");
            timer.cancel();
        }));
    }
}
