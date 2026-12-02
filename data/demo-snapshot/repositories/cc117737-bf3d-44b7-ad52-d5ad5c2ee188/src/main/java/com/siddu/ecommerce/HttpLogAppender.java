package com.siddu.ecommerce;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import lombok.Setter;
import net.logstash.logback.encoder.LogstashEncoder;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
public class HttpLogAppender extends AppenderBase<ILoggingEvent> {

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Setter
    private LogstashEncoder encoder;

    private String endpoint;

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    @Override
    public void start() {

        if (encoder == null) {
            encoder = new LogstashEncoder();
        }

        encoder.setContext(getContext());
        encoder.start();

        super.start();
    }
    @Override
    protected void append(ILoggingEvent event) {

        byte[] logBytes = encoder.encode(event);
        String jsonLog = new String(logBytes, StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonLog))
                .build();

        httpClient.sendAsync(
                request,
                HttpResponse.BodyHandlers.discarding()
        );
    }
}