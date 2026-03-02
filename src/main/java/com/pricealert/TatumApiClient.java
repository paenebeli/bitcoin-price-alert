package com.pricealert;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Talks to the Tatum REST API to fetch the current Bitcoin price in USD.
 *
 * Endpoint used:
 *   GET https://api.tatum.io/v3/tatum/rate/BTC?basePair=USD
 *
 * The JSON response looks like:
 *   {"id":"BTC","basePair":"USD","timestamp":...,"value":"67543.21"}
 *
 * We parse the "value" field manually — no external libraries needed.
 */
public class TatumApiClient {

    // Tatum exchange-rate endpoint — requires a free API key
    private static final String TATUM_API_URL =
            "https://api.tatum.io/v3/tatum/rate/BTC?basePair=USD";

    // One shared HttpClient instance (thread-safe, reuse is best practice)
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    // The API key — read once from the environment variable TATUM_API_KEY
    private static final String API_KEY = System.getenv("TATUM_API_KEY");

    /**
     * Fetches the current Bitcoin price in USD from the Tatum API.
     *
     * @return current BTC price as a double (e.g. 67543.21)
     * @throws Exception if the HTTP call fails or the response is unexpected
     */
    public static double getBitcoinPrice() throws Exception {

        if (API_KEY == null || API_KEY.isBlank()) {
            throw new Exception(
                "TATUM_API_KEY environment variable is not set.\n" +
                "Get a free key at https://dashboard.tatum.io and run:\n" +
                "  export TATUM_API_KEY=your_key_here"
            );
        }

        // Build the HTTP GET request, adding the API key as a header
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(TATUM_API_URL))
                .header("x-api-key", API_KEY)
                .header("accept", "application/json")
                .GET()
                .build();

        // Send the request and read the response body as a String
        HttpResponse<String> response = HTTP_CLIENT.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new Exception(
                "Tatum API returned HTTP " + response.statusCode() +
                ": " + response.body()
            );
        }

        // Parse the "value" field from the JSON without any external library
        return extractValueField(response.body());
    }

    /**
     * Extracts the numeric "value" field from a JSON string like:
     *   {"id":"BTC","basePair":"USD","timestamp":1234567890,"value":"67543.21"}
     *
     * @param json raw JSON response body
     * @return the parsed double value
     * @throws Exception if the field cannot be found or parsed
     */
    static double extractValueField(String json) throws Exception {
        // Find  "value":  in the JSON
        String key = "\"value\"";
        int keyIndex = json.indexOf(key);
        if (keyIndex == -1) {
            throw new Exception("Field 'value' not found in response: " + json);
        }

        // Move past  "value":
        int colonIndex = json.indexOf(':', keyIndex + key.length());
        if (colonIndex == -1) {
            throw new Exception("Malformed JSON — no colon after 'value': " + json);
        }

        // Skip whitespace and optional opening quote
        int start = colonIndex + 1;
        while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == '"')) {
            start++;
        }

        // Read until we hit a quote, comma, or closing brace
        int end = start;
        while (end < json.length()) {
            char c = json.charAt(end);
            if (c == '"' || c == ',' || c == '}') break;
            end++;
        }

        String valueStr = json.substring(start, end).trim();
        try {
            return Double.parseDouble(valueStr);
        } catch (NumberFormatException e) {
            throw new Exception("Could not parse price value '" + valueStr + "' as a number.");
        }
    }
}
