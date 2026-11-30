/**
 * Module descriptor for JIssueSystem library.
 *
 * <p>Exports the API and core functionality for external consumption</p>
 *
 * <p>Requires:</p>
 * <ul>
 *     <li>{@code java.net.http} - for HTTP communication with issue providers</li>
 * </ul>
 */
module dk.tij.jissuesystem {
    requires java.net.http;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;

    exports tij.jissuesystem;
    exports tij.jissuesystem.api;
    exports tij.jissuesystem.core;
    exports tij.jissuesystem.utils;
    exports tij.jissuesystem.provider;
    exports tij.jissuesystem.provider.endpoint;
    exports tij.jissuesystem.provider.github;
}