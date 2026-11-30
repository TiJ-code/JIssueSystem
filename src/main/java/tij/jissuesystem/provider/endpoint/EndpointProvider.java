package tij.jissuesystem.provider.endpoint;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import tij.jissuesystem.api.IIssueProvider;
import tij.jissuesystem.api.ILabelParser;
import tij.jissuesystem.api.IPayloadBuilder;
import tij.jissuesystem.api.Issue;
import tij.jissuesystem.api.Label;
import tij.jissuesystem.provider.generic.GenericLabelParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Provides authless issue reporting through a single HTTP endpoint.
 *
 * <p>The configured URL receives a {@code GET} request when labels are fetched
 * and a {@code POST} request when an issue is reported. Label responses are
 * expected to contain JSON objects with a {@code name} property.</p>
 *
 * @since 0.4.0
 * @author TiJ
 */
public class EndpointProvider implements IIssueProvider {
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private static final String USER_AGENT = "JIssueSystem";

    private final URI url;
    private final HttpClient client;
    private IPayloadBuilder payloadBuilder = EndpointProvider::defaultPayload;
    private ILabelParser labelParser = new GenericLabelParser();

    /**
     * Creates an endpoint provider with the default issue payload.
     *
     * @param url the URL used for both fetching labels and reporting issues
     */
    public EndpointProvider(String url) {
        this(url, null);
    }

    /**
     * Creates an endpoint provider with an optional custom payload builder.
     *
     * @param url the URL used for both fetching labels and reporting issues
     * @param customPayloadBuilder optional builder for issue payloads
     */
    public EndpointProvider(String url, IPayloadBuilder customPayloadBuilder) {
        this(URI.create(Objects.requireNonNull(url, "url cannot be null")),
                customPayloadBuilder, HttpClient.newHttpClient());
    }

    EndpointProvider(URI url, IPayloadBuilder customPayloadBuilder, HttpClient client) {
        this.url = Objects.requireNonNull(url, "url cannot be null");
        this.client = Objects.requireNonNull(client, "client cannot be null");
        if (customPayloadBuilder != null) {
            this.payloadBuilder = customPayloadBuilder;
        }
    }

    /**
     * Fetches labels by sending an authless {@code GET} request to the configured URL.
     *
     * @return a future containing the unique labels parsed from the response
     */
    @Override
    public CompletableFuture<Set<Label>> fetchLabels() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(url)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        throw new CompletionException(new IOException(
                                "Label request failed with HTTP status " + response.statusCode()));
                    }
                    return labelParser.parseLabels(response.body());
                });
    }

    /**
     * Reports an issue by sending an authless JSON {@code POST} request.
     *
     * @param issue the issue to report
     * @return a future containing the endpoint's HTTP response
     */
    @Override
    public CompletableFuture<HttpResponse<String>> report(Issue issue) {
        return report(issue, null);
    }

    /**
     * Reports an issue with additional top-level JSON string properties.
     * Properties with names already present in the payload replace those values.
     *
     * @param issue the issue to report
     * @param optionalProperties additional properties to merge into the payload
     * @return a future containing the endpoint's HTTP response
     * @throws IllegalArgumentException if the payload is invalid JSON or is not a JSON object
     */
    public CompletableFuture<HttpResponse<String>> report(
            Issue issue,
            Map<String, String> optionalProperties
    ) {
        Objects.requireNonNull(issue, "issue cannot be null");
        String payload = payloadBuilder.buildPayload(issue);

        if (optionalProperties != null && !optionalProperties.isEmpty()) {
            payload = mergeProperties(payload, optionalProperties);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(url)
                .header("User-Agent", USER_AGENT)
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

    @Override
    public void payloadBuilder(IPayloadBuilder payloadBuilder) {
        this.payloadBuilder = Objects.requireNonNull(payloadBuilder, "payloadBuilder cannot be null");
    }

    @Override
    public IPayloadBuilder payloadBuilder() {
        return payloadBuilder;
    }

    @Override
    public void labelParser(ILabelParser labelParser) {
        this.labelParser = Objects.requireNonNull(labelParser, "labelParser cannot be null");
    }

    @Override
    public ILabelParser labelParser() {
        return labelParser;
    }

    private static String defaultPayload(Issue issue) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("title", issue.title());
        payload.put("body", issue.body());
        payload.put("labels", issue.labels().stream().map(Label::name).toList());
        return writeJson(payload);
    }

    private static String mergeProperties(String payload, Map<String, String> properties) {
        JsonNode parsed;
        try {
            parsed = JSON.readTree(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("The generated payload is not valid JSON", exception);
        }

        if (!(parsed instanceof ObjectNode object)) {
            throw new IllegalArgumentException("The generated payload must be a JSON object");
        }

        properties.forEach(object::put);
        return writeJson(object);
    }

    private static String writeJson(Object value) {
        try {
            return JSON.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Failed to serialize the issue payload", exception);
        }
    }
}
