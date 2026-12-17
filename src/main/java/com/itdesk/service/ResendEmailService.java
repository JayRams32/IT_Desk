package com.itdesk.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class ResendEmailService {

    private static final URI RESEND_ENDPOINT = URI.create("https://api.resend.com/emails");
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final String apiKey;
    private final String fromEmail;

    public ResendEmailService(
            @Value("${resend.api-key:}") String apiKey,
            @Value("${resend.from-email:IT Desk <onboarding@resend.dev>}") String fromEmail) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.fromEmail = fromEmail;
    }

    public boolean send(String recipient, String subject, String text) {
        if (apiKey.isBlank()) {
            System.out.println("Email delivery skipped: RESEND_API_KEY is not configured.");
            return false;
        }

        if (recipient == null || recipient.isBlank()) {
            System.out.println("Email delivery skipped: recipient address is missing.");
            return false;
        }

        try {
            String payload = "{"
                    + "\"from\":" + jsonString(fromEmail) + ","
                    + "\"to\":[" + jsonString(recipient.trim()) + "],"
                    + "\"subject\":" + jsonString(subject == null ? "" : subject) + ","
                    + "\"text\":" + jsonString(text == null ? "" : text)
                    + "}";

            HttpRequest request = HttpRequest.newBuilder(RESEND_ENDPOINT)
                    .timeout(Duration.ofSeconds(20))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                System.out.println("Email accepted by Resend for " + recipient);
                return true;
            }

            System.err.println("Resend email request failed (HTTP "
                    + response.statusCode() + "): " + response.body());
            return false;

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Resend email request was interrupted.");
            return false;
        } catch (Exception exception) {
            System.err.println("Resend email delivery failed: " + exception.getMessage());
            return false;
        }
    }

    private String jsonString(String value) {
        StringBuilder escaped = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
                }
            }
        }
        return escaped.append('"').toString();
    }
}
