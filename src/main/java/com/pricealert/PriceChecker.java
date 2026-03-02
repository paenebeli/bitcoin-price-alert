package com.pricealert;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Fetches the current Bitcoin price and compares it against alert thresholds.
 *
 * If the price drops below LOW_THRESHOLD or rises above HIGH_THRESHOLD,
 * a clear alert message is printed to the console.
 *
 * Thresholds are intentionally defined as constants here — easy to change.
 */
public class PriceChecker {

    // ---------- Alert thresholds — edit these to suit your needs ----------
    private static final double LOW_THRESHOLD  = 40_000.0;  // Alert if BTC falls below this
    private static final double HIGH_THRESHOLD = 120_000.0; // Alert if BTC rises above this
    // ----------------------------------------------------------------------

    // Reusable date/time formatter — e.g. "14:32:07"
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    // Full timestamp formatter — e.g. "2024-05-10 14:32:07"
    private static final DateTimeFormatter FULL_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Fetches the latest Bitcoin price and prints it.
     * Triggers an alert if the price is outside the defined thresholds.
     *
     * Called repeatedly by the Timer in Main.
     */
    public static void checkPrice() {
        try {
            // Ask TatumApiClient for the latest price
            double currentPrice = TatumApiClient.getBitcoinPrice();

            // Always print the current price with a timestamp
            System.out.printf("[%s] Bitcoin Price: $%,.2f%n",
                    LocalDateTime.now().format(TIME_FMT),
                    currentPrice);

            // Check thresholds and fire an alert if breached
            if (currentPrice < LOW_THRESHOLD) {
                printAlert("LOW ⬇", currentPrice,
                        "Price dropped BELOW $" + String.format("%,.0f", LOW_THRESHOLD));

            } else if (currentPrice > HIGH_THRESHOLD) {
                printAlert("HIGH ⬆", currentPrice,
                        "Price surged ABOVE $" + String.format("%,.0f", HIGH_THRESHOLD));

            } else {
                // Price is within the normal range — no alert needed
                System.out.printf("       Status: Normal (between $%,.0f and $%,.0f)%n",
                        LOW_THRESHOLD, HIGH_THRESHOLD);
            }

        } catch (Exception e) {
            // Print errors clearly without crashing the timer loop
            System.err.println("[ERROR] " + e.getMessage());
        }
    }

    /**
     * Prints a formatted alert banner to the console.
     *
     * @param alertType short label, e.g. "LOW ⬇" or "HIGH ⬆"
     * @param price     the current BTC price
     * @param reason    human-readable explanation of why the alert fired
     */
    private static void printAlert(String alertType, double price, String reason) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════╗");
        System.out.printf( "║  🔔 PRICE ALERT: %-20s║%n", alertType);
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf( "║  Current Price : $%-19s║%n", String.format("%,.2f", price));
        System.out.printf( "║  Reason        : %-20s║%n", reason);
        System.out.printf( "║  Time          : %-20s║%n", LocalDateTime.now().format(FULL_FMT));
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println();
    }
}
