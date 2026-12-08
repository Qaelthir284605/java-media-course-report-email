package com.example.mediareport;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

public final class InfraiEmailClient {
    private final HttpClient http;
    private final String key;

    public InfraiEmailClient(HttpClient http, String key) {
        this.http = http;
        this.key = key;
    }

    public String send(String to, String subject, String body, String requestId) throws IOException, InterruptedException {
        String json = "{\"to\":\"" + quote(to) + "\",\"subject\":\"" + quote(subject)
                + "\",\"body\":\"" + quote(body) + "\"}";
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.infrai.cc/v1/email/send"))
                    .timeout(Duration.ofSeconds(20))
                    .header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json")
                    .header("Idempotency-Key", requestId)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            boolean ok = envelope.contains("\"ok\":true");
            if (!ok && response.statusCode() == 429 && attempt < 2) {
                Thread.sleep((long) Math.pow(2, attempt) * 500);
                continue;
            }
            if (!ok) {
                throw new IOException("Infrai email rejected: " + envelope);
            }
            return envelope;
        }
        throw new IOException("email request did not complete");
    }

    private static String quote(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    // canonical idiom: infrai.email.send
    public static InfraiEmailClient fromEnvironment() {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        return new InfraiEmailClient(HttpClient.newHttpClient(), key);
    }
}
