/**
 * GitHub-specific implementations for JIssueSystem.
 *
 * <p>This package contains:</p>
 * <ul>
 *     <li>{@link GitHubProvider} - communicates with GitHub repository
 *     dispatch events</li>
 *     <li>{@link GitHubLabelParser} - parses labels from GitHub API responses.</li>
 *     <li>{@link GitHubPayloadBuilder} - builds JSON payloads for
 *     repository_dispatch events.</li>
 * </ul>
 *
 * <p>These classes are used internally by {@link IssueReporter}
 * when the GitHub provider is selected.</p>
 *
 * @since 0.2.0
 */
package tij.jissuesystem.provider.github;

import tij.jissuesystem.core.IssueReporter;
