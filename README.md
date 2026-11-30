# JIssueSystem

JIssueSystem is a Java library for fetching issue labels and reporting issues to an HTTP endpoint.

## Endpoint provider

`EndpointProvider` uses one URL for both requests. It fetches labels with an unauthenticated `GET` (expecting JSON objects with a `name` property) and reports issues with an unauthenticated JSON `POST`.

```java
import tij.jissuesystem.api.IIssueProvider;
import tij.jissuesystem.api.Issue;
import tij.jissuesystem.api.Label;
import tij.jissuesystem.core.LabelContract;
import tij.jissuesystem.provider.IssueProviderType;
import tij.jissuesystem.provider.endpoint.EndpointProvider;

import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Set;

IIssueProvider provider = IssueProviderType.createEndpointProvider("https://example.com/issues");
Set<Label> labels = provider.fetchLabels().join();

Issue issue = new Issue.Builder()
        .title("Example issue")
        .body("Description of the issue")
        .labels(Set.of(new Label("bug")))
        .build();

HttpResponse<String> response = provider.report(issue, Map.of("source", "automation")).join();
```

By default, the POST body contains `title`, `body`, and `labels`. Optional properties are merged at the top level and replace existing properties with the same name. A custom JSON payload builder can be passed to the provider constructor.
