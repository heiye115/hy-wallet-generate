package com.hy.wallet.cli;

import java.io.IOException;
import java.io.InputStream;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

/** Reads implementation version from the executable manifest. */
final class AppVersion {
    private static final String FALLBACK = "1.0.0";

    private AppVersion() {
    }

    static String get() {
        try (InputStream input = AppVersion.class.getResourceAsStream("/META-INF/MANIFEST.MF")) {
            if (input == null) {
                return FALLBACK;
            }
            String version = new Manifest(input).getMainAttributes()
                    .getValue(Attributes.Name.IMPLEMENTATION_VERSION);
            return version == null || version.isBlank() ? FALLBACK : version;
        } catch (IOException e) {
            return FALLBACK;
        }
    }
}
