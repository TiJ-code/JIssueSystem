package tij.jissuesystem;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import tij.jissuesystem.provider.generic.GenericProvider;
import tij.jissuesystem.testing.MockHttpClient;

import java.net.URI;

public class JIssueSystemTest {
    @Test
    void testReportUsesInjectedProviderWithoutExternalRequests() {
        MockHttpClient client = new MockHttpClient(request -> request.method().equals("GET")
                ? new MockHttpClient.Reply(200, """
                [{"name":"automated-report"}]
                """)
                : new MockHttpClient.Reply(204, ""));
        GenericProvider provider = GenericProvider.builder()
                .owner("example")
                .repo("issues")
                .token("test-token")
                .httpClient(client)
                .labelsEndpoint(URI.create("https://api.example.test/labels"))
                .issueEndpoint(URI.create("https://api.example.test/dispatches"))
                .build();
        JIssueSystem issueSystem = new JIssueSystem(provider);

        Integer result = issueSystem.report("Test", "Safe local report").join();

        Assertions.assertEquals(204, result);
        Assertions.assertEquals("POST", client.lastRequest().request().method());
        Assertions.assertEquals(URI.create("https://api.example.test/dispatches"),
                client.lastRequest().request().uri());
        Assertions.assertTrue(client.lastRequest().body().contains("\"title\": \"Test\""));
    }
}