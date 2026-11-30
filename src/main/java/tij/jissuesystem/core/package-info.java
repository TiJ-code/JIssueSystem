/**
 * Core functionality for issue reporting and management.
 *
 * <p>This package includes:</p>
 * <ul>
 *     <li>{@link IssueReporter} - a high-level reporter that handles labels,
 *     diagnostics, and dispatching issues to providers.</li>
 *     <li>{@link IssueProviderFactory} - a factory to create
 *     {@link IIssueProvider} implementations</li>
 *     <li>{@link LabelContract} - defines required and allowed labels for a repository</li>
 * </ul>
 *
 * <p>Developers typically interact with this package to initialise reporters and
 * submit issues programmatically</p>
 *
 * @since 0.2.0
 */
package tij.jissuesystem.core;

import tij.jissuesystem.api.IIssueProvider;
