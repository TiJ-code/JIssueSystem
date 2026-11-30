package tij.jissuesystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tij.jissuesystem.api.Issue;
import tij.jissuesystem.api.Label;
import tij.jissuesystem.core.IssueReporter;
import tij.jissuesystem.core.LabelContract;
import tij.jissuesystem.provider.generic.GenericProvider;
import tij.jissuesystem.testing.MockHttpClient;

import java.net.URI;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GenericProviderTest {
    private static final String LABELS_JSON = """
            [
              {"name":"automated-report"},
              {"name":"enhancement"},
              {"name":"bug"},
              {"name":"duplicate"}
            ]
            """;

    private MockHttpClient client;
    private IssueReporter reporter;

    @BeforeEach
    void setup() {
        client = new MockHttpClient(request -> request.method().equals("GET")
                ? new MockHttpClient.Reply(200, LABELS_JSON)
                : new MockHttpClient.Reply(204, ""));

        GenericProvider provider = GenericProvider.builder()
                .owner("TiJ-code")
                .repo("JIssueSystem")
                .token("test-token")
                .httpClient(client)
                .labelsEndpoint(URI.create("https://api.example.test/repos/TiJ-code/JIssueSystem/labels"))
                .issueEndpoint(URI.create("https://api.example.test/repos/TiJ-code/JIssueSystem/dispatches"))
                .build();

        reporter = IssueReporter.builder()
                .provider(provider)
                .contract(LabelContract.DEFAULT_CONTRACT)
                .build();

        reporter.initialise().join();
    }

    @Test
    void testLabelFetchingUsesConfiguredEndpointAndParsesLabels() {
        var fetchedLabels = reporter.getProvider().fetchLabels().join();

        assertTrue(fetchedLabels.contains(new Label("automated-report")), "Must contain automated-report label");
        assertTrue(fetchedLabels.size() > 3, "Must have more than 3 labels");
        assertEquals("GET", client.lastRequest().request().method());
        assertEquals(URI.create("https://api.example.test/repos/TiJ-code/JIssueSystem/labels"),
                client.lastRequest().request().uri());
        assertEquals("Bearer test-token",
                client.lastRequest().request().headers().firstValue("Authorization").orElseThrow());
    }

    @Test
    void testReportingBuildsRequestWithoutCallingAnExternalService() {
        Issue issueToReport = new Issue.Builder()
                .title("Generic Provider Test")
                .body("A safe local test")
                .labels(Set.of(new Label("bug")))
                .build();

        var response = reporter.report(issueToReport).join();

        assertEquals(204, response.statusCode());
        assertEquals("POST", client.lastRequest().request().method());
        assertEquals(URI.create("https://api.example.test/repos/TiJ-code/JIssueSystem/dispatches"),
                client.lastRequest().request().uri());
        assertTrue(client.lastRequest().body().contains("\"title\": \"Generic Provider Test\""));
        assertTrue(client.lastRequest().body().contains("\"body\": \"A safe local test"));
    }
}
