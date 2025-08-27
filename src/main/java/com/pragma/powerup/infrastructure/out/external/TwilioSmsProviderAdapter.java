package com.pragma.powerup.infrastructure.out.external;

import com.pragma.powerup.domain.spi.ISMSProviderPort;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

@Component
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "messaging.sms.enabled", havingValue = "true")
public class TwilioSmsProviderAdapter implements ISMSProviderPort {

    @Value("${twilio.accountSid:}")
    private String accountSid;

    @Value("${twilio.authToken:}")
    private String authToken;

    @Value("${twilio.fromNumber:}")
    private String fromNumber;

    @Override
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 500L, multiplier = 2.0))
    public String send(String toPhoneNumber, String message) {
        try {
            String body = "To="
                    + urlEncode(toPhoneNumber)
                    + "&From="
                    + urlEncode(fromNumber)
                    + "&Body="
                    + urlEncode(message);

            String url = String.format("https://api.twilio.com/2010-04-01/Accounts/%s/Messages.json", accountSid);

            String basicAuth = Base64.getEncoder()
                    .encodeToString((accountSid + ":" + authToken).getBytes(StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Basic " + basicAuth)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                Pattern p = Pattern.compile("\"sid\"\s*:\s*\"(.*?)\"");
                Matcher m = p.matcher(response.body());
                if (m.find()) {
                    return m.group(1);
                }
                return "unknown";
            }
            throw new IllegalStateException("Twilio error status: " + response.statusCode());
        } catch (Exception e) {
            throw new RuntimeException("Twilio send failed", e);
        }
    }

    private String urlEncode(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }
}
