package tij.jissuesystem.provider;

import tij.jissuesystem.api.IIssueProvider;
import tij.jissuesystem.api.IPayloadBuilder;
import tij.jissuesystem.core.IssueProviderFactory;
import tij.jissuesystem.provider.endpoint.EndpointProvider;
import tij.jissuesystem.provider.github.GitHubProvider;

/**
 * Enumerates the supported issue provider types.
 *
 * <p>Each value supplies a {@link ProviderCreator} used to instantiate
 * the corresponding {@link IIssueProvider} implementation.</p>
 *
 * <p>This enum is primarily used by
 * {@link IssueProviderFactory} to create provider
 * instances without exposing implementation classes.</p>
 *
 * <p>Example:</p>
 * <pre>{@code
 * IIssueProvider provider = IssueProviderFactory.create(
 *     IssueProviderType.GITHUB,
 *     "owner",
 *     "repo",
 *     "token"
 * );
 * }</pre>
 *
 * @since 0.2.0
 */
public enum IssueProviderType {
    /** Invalid issue provider type. */
    NONE(null),
    /** GitHub issue provider. */
    GITHUB(GitHubProvider::new);

    /** Factory used to create the provider instance for this type. */
    public final ProviderCreator creator;

    IssueProviderType(ProviderCreator creator) {
        this.creator = creator;
    }

    /**
     * Simple no-auth endpoint issue provider builder function.
     *
     * @param url URL of the endpoint
     * @return {@link EndpointProvider} instance
     */
    public static EndpointProvider createEndpointProvider(String url) {
        return createEndpointProvider(url, null);
    }

    /**
     * Simple no-auth endpoint issue provider builder function.
     *
     * @param url URL of the endpoint
     * @param customBuilder Custom payload builder
     * @return {@link EndpointProvider} instance
     */
    public static EndpointProvider createEndpointProvider(String url, IPayloadBuilder customBuilder) {
        return new EndpointProvider(url, customBuilder);
    }

    /**
     * Functional interface used to construct {@link IIssueProvider} instances.
     */
    @FunctionalInterface
    public interface ProviderCreator {
        /**
         * Creates a new issue provider.
         *
         * @param owner repository owner or organization
         * @param repo  repository name
         * @param token authentication token
         * @return a configured {@link IIssueProvider}
         */
        IIssueProvider create(String owner, String repo, String token);
    }
}
