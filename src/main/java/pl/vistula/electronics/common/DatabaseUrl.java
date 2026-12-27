package pl.vistula.electronics.common;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Hosting providers give one address: postgresql://user:password@host/db?sslmode=require.
 * JDBC needs the URL, user name and password separately, so they are split here.
 */
public final class DatabaseUrl {

    private DatabaseUrl() {
    }

    public static void applyFromEnvironment() {
        String value = System.getenv("DATABASE_URL");
        if (value != null && !value.isBlank()) {
            apply(value.trim());
        }
    }

    static void apply(String value) {
        URI uri = URI.create(value);
        String[] credentials = uri.getRawUserInfo().split(":", 2);
        String port = uri.getPort() > 0 ? ":" + uri.getPort() : "";
        boolean ssl = uri.getQuery() != null && uri.getQuery().contains("sslmode=require");

        System.setProperty("spring.datasource.url",
                "jdbc:postgresql://" + uri.getHost() + port + uri.getPath() + (ssl ? "?sslmode=require" : ""));
        System.setProperty("spring.datasource.username", decode(credentials[0]));
        System.setProperty("spring.datasource.password", decode(credentials[1]));
    }

    private static String decode(String text) {
        return URLDecoder.decode(text.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
