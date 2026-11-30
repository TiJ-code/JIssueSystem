package tij.jissuesystem;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tij.jissuesystem.api.Issue;
import tij.jissuesystem.api.Label;
import tij.jissuesystem.core.IssueReporter;
import tij.jissuesystem.core.LabelContract;
import tij.jissuesystem.provider.github.GitHubProvider;
import tij.jissuesystem.testing.MockHttpClient;

import java.net.URI;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GitHubProviderTest {
    private static final String LABELS_JSON = """
            [
              {"name":"automated-report"},
              {"name":"enhancement"},
              {"name":"bug"},
              {"name":"duplicate"}
            ]
            """;

    static IssueReporter reporter;
    static MockHttpClient client;

    @BeforeAll
    static void setup() {
        client = new MockHttpClient(request -> request.method().equals("GET")
                ? new MockHttpClient.Reply(200, LABELS_JSON)
                : new MockHttpClient.Reply(204, ""));

        GitHubProvider provider = new GitHubProvider("TiJ-code", "JIssueSystem", "test-token", client);
        reporter = IssueReporter.builder()
                .provider(provider)
                .contract(LabelContract.DEFAULT_CONTRACT)
                .build();

        reporter.initialise().join();
    }

    @Test
    void testLabelFetchingUsesGitHubLabelsEndpoint() {
        var fetchedLabels = reporter.getProvider().fetchLabels().join();

        assertTrue(fetchedLabels.contains(new Label("automated-report")), "Must contain automated-report label");
        assertTrue(fetchedLabels.size() > 3, "Must have more than 3 labels");
        assertEquals("GET", client.lastRequest().request().method());
        assertEquals(URI.create("https://api.github.com/repos/TiJ-code/JIssueSystem/labels"),
                client.lastRequest().request().uri());
        assertEquals("Bearer test-token",
                client.lastRequest().request().headers().firstValue("Authorization").orElseThrow());
    }

    @Test
    void testReportingBuildsRepositoryDispatchRequestWithoutSendingItToGitHub() {
        Issue issueToReport = new Issue.Builder()
                .title("Mock GitHub test")
                .body("This request is intercepted by the test client.")
                .labels(Set.of(new Label("bug")))
                .build();

        var response = reporter.report(issueToReport).join();

        assertEquals(204, response.statusCode());
        assertEquals("POST", client.lastRequest().request().method());
        assertEquals(URI.create("https://api.github.com/repos/TiJ-code/JIssueSystem/dispatches"),
                client.lastRequest().request().uri());
        assertEquals("Bearer test-token",
                client.lastRequest().request().headers().firstValue("Authorization").orElseThrow());
        assertTrue(client.lastRequest().body().contains("\"event_type\": \"create-issue\""));
        assertTrue(client.lastRequest().body().contains("\"title\": \"Mock GitHub test\""));
        assertTrue(client.lastRequest().body().contains("\"bug\""));
    }
}