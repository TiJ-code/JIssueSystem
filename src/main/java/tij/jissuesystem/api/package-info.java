/**
 * Contains the public API interfaces and data classes for the JIssueSystem library.
 *
 * <p>This package defines contracts for issue providers, label parsing,
 * payload building, and the core {@link Issue} and {@link Label}
 * objects.</p>
 *
 * <p>All provider implementations should implement {@link IIssueProvider} to integrate
 * with {@link IssueReporter}</p>
 *
 * @since 0.2.0
 */
package tij.jissuesystem.api;

import tij.jissuesystem.core.IssueReporter;