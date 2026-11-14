package com.interview.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Lets the app connect with a single DATABASE_URL, the format Neon (and most hosts) hand out:
 * postgresql://user:password@host:port/database?sslmode=require
 *
 * When DATABASE_URL is set (as an environment variable or in a .env file), it is turned into
 * the spring.datasource.* settings and takes priority over the DB_* variables.
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment,
                                       SpringApplication application) {

        String raw = environment.getProperty("DATABASE_URL");
        if (raw == null || raw.isBlank()) {
            return;
        }

        // .env files often quote their values
        raw = raw.trim().replaceAll("^['\"]|['\"]$", "");
        if (!raw.startsWith("postgres://") && !raw.startsWith("postgresql://")) {
            throw new IllegalStateException(
                    "DATABASE_URL must start with postgres:// or postgresql://");
        }

        URI uri = URI.create(raw);
        if (uri.getHost() == null || uri.getRawUserInfo() == null) {
            throw new IllegalStateException(
                    "DATABASE_URL must look like postgresql://user:password@host/database");
        }

        String[] userInfo = uri.getRawUserInfo().split(":", 2);

        StringBuilder jdbc = new StringBuilder("jdbc:postgresql://").append(uri.getHost());
        if (uri.getPort() != -1) {
            jdbc.append(':').append(uri.getPort());
        }
        jdbc.append(uri.getRawPath() == null ? "/" : uri.getRawPath());
        if (uri.getRawQuery() != null) {
            jdbc.append('?').append(uri.getRawQuery());
        }

        Map<String, Object> props = new HashMap<>();
        props.put("spring.datasource.url", jdbc.toString());
        props.put("spring.datasource.username", decode(userInfo[0]));
        props.put("spring.datasource.password", userInfo.length > 1 ? decode(userInfo[1]) : "");

        environment.getPropertySources().addFirst(new MapPropertySource("databaseUrl", props));
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
