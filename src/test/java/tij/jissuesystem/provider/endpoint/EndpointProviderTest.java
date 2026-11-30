package tij.jissuesystem.provider.endpoint;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import tij.jissuesystem.api.Issue;
import tij.jissuesystem.api.Label;
import tij.jissuesystem.testing.MockHttpClient;

import java.net.URI;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EndpointProviderTest {
    private static final URI ENDPOINT = URI.create("https://example.test/issues");
    private static final ObjectMapper JSON = new ObjectMapper();

    @Test
    void fetchLabelsSendsAuthlessGetAndParsesLabels() {
        MockHttpClient client = new MockHttpClient(request ->
                new MockHttpClient.Reply(200, """
                        [{"name":"bug"},{"name":"enhancement"},{"name":"bug"}]
                        """));
        EndpointProvider provider = new EndpointProvider(ENDPOINT, null, client);

        Set<Label> labels = provider.fetchLabels().join();

        assertEquals(Set.of(new Label("bug"), new Label("enhancement")), labels);
        assertEquals("GET", client.lastRequest().request().method());
        assertEquals(ENDPOINT, client.lastRequest().request().uri());
        assertEquals("application/json",
                client.lastRequest().request().headers().firstValue("Accept").orElseThrow());
        assertEquals("JIssueSystem",
                client.lastRequest().request().headers().firstValue("User-Agent").orElseThrow());
        assertFalse(client.lastRequest().request().headers().firstValue("Authorization").isPresent());
    }

    @Test
    void reportPostsDefaultPayloadAndMergesOptionalProperties() throws Exception {
        MockHttpClient client = new MockHttpClient(request -> new MockHttpClient.Reply(201, "created"));
        EndpointProvider provider = new EndpointProvider(ENDPOINT, null, client);
        Issue issue = new Issue.Builder()
                .title("Title \"with quotes\"")
                .body("Issue body")
                .labels(Set.of(new Label("bug")))
                .build();

        var response = provider.report(issue, Map.of("title", "Override", "priority", "high")).join();
        JsonNode payload = JSON.readTree(client.lastRequest().body());

        assertEquals(201, response.statusCode());
        assertEquals("POST", client.lastRequest().request().method());
        assertEquals(ENDPOINT, client.lastRequest().request().uri());
        assertEquals("application/json; charset=UTF-8",
                client.lastRequest().request().headers().firstValue("Content-Type").orElseThrow());
        assertEquals("JIssueSystem",
                client.lastRequest().request().headers().firstValue("User-Agent").orElseThrow());
        assertFalse(client.lastRequest().request().headers().firstValue("Authorization").isPresent());
        assertEquals("Override", payload.get("title").asText());
        assertEquals("Issue body", payload.get("body").asText());
        assertEquals("high", payload.get("priority").asText());
        assertEquals("bug", payload.get("labels").get(0).asText());
    }

    @Test
    void reportRejectsNonObjectCustomPayloadWhenMergingProperties() {
        MockHttpClient client = new MockHttpClient(request -> new MockHttpClient.Reply(200, ""));
        EndpointProvider provider = new EndpointProvider(ENDPOINT, issue -> "[]", client);
        Issue issue = new Issue.Builder().title("Title").build();

        assertThrows(IllegalArgumentException.class,
                () -> provider.report(issue, Map.of("extra", "value")));
    }

    @Test
    void fetchLabelsFailsOnUnsuccessfulStatus() {
        MockHttpClient client = new MockHttpClient(request -> new MockHttpClient.Reply(503, "unavailable"));
        EndpointProvider provider = new EndpointProvider(ENDPOINT, null, client);

        assertThrows(CompletionException.class, () -> provider.fetchLabels().join());
    }
}
