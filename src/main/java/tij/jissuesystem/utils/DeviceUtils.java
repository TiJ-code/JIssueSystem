package tij.jissuesystem.utils;

import java.util.List;

/**
 * Utility class for retrieving device and environment information.
 *
 * <p>Provides diagnostics that can be attached to issues to help with debugging.</p>
 *
 * <p>All methods are static; instantiation is prevented.</p>
 *
 * @since 0.2.0
 */
public final class DeviceUtils {
    private DeviceUtils() {}

    /**
     * Returns a formatted string containing environment diagnostics,
     * including operating system name, architecture, and Java runtime information.
     *
     * @return a multi-line string with environment info
     */
    public static String getDiagnostics() {
        return getDiagnostics(null);
    }

    /**
     * Returns a formatted string containing environment diagnostics,
     * including operating system name, architecture, and Java runtime information,
     * along with any custom diagnostics provided.
     *
     * @param customInfo a list of custom diagnostics to include
     * @return a multi-line string with environment and custom info
     */
    public static String getDiagnostics(List<String> customInfo) {
        final String environmentInfo = String.format("""
        **Environment Info:**
        * **OS:** %s (%s)
        * **Java:** %s (%s)
        """,
                System.getProperty("os.name"),
                System.getProperty("os.arch"),
                System.getProperty("java.version"),
                System.getProperty("java.vendor")
        );

        if (customInfo == null || customInfo.isEmpty()) {
            return String.format("""
            \n
            ---
            
            %s
            """,
                    environmentInfo
            );
        } else {
            StringBuilder customDiagnosticsSb = new StringBuilder();
            for (String diagnostic : customInfo) {
                customDiagnosticsSb.append(diagnostic).append('\n');
            }

            return String.format("""
            \n
            ---
            %s
            
            %s
            """,
                    customDiagnosticsSb,
                    environmentInfo
            );
        }
    }
}
