package pe.edu.soporte.config;

import java.net.URI;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/** Adapta la URI privada generada por Render a las propiedades JDBC de Spring. */
public final class RenderDatabaseEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {
    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String connectionString = environment.getProperty("RENDER_DATABASE_URL");
        if (connectionString == null || connectionString.isBlank() || environment.containsProperty("DB_URL")) {
            return;
        }
        environment.getPropertySources().addFirst(new MapPropertySource(
                "render-postgres", propiedadesJdbc(connectionString)));
    }

    public static Map<String, Object> propiedadesJdbc(String connectionString) {
        final URI uri;
        try {
            uri = URI.create(connectionString);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("RENDER_DATABASE_URL no es una URI PostgreSQL v�lida");
        }
        String userInfo = uri.getUserInfo();
        if (!("postgresql".equals(uri.getScheme()) || "postgres".equals(uri.getScheme()))
                || uri.getHost() == null || userInfo == null || !userInfo.contains(":")
                || uri.getRawPath() == null || uri.getRawPath().length() < 2
                || uri.getFragment() != null) {
            throw new IllegalArgumentException("RENDER_DATABASE_URL requiere host, usuario, contrase�a y base PostgreSQL");
        }
        int separator = userInfo.indexOf(':');
        String username = userInfo.substring(0, separator);
        String password = userInfo.substring(separator + 1);
        int port = uri.getPort() == -1 ? 5432 : uri.getPort();
        if (username.isBlank() || password.isEmpty() || port < 1 || port > 65535) {
            throw new IllegalArgumentException("Credenciales o puerto PostgreSQL inv�lidos");
        }
        String host = uri.getHost().contains(":") && !uri.getHost().startsWith("[")
                ? "[" + uri.getHost() + "]" : uri.getHost();
        String jdbcUrl = "jdbc:postgresql://" + host + ":" + port + uri.getRawPath()
                + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
        // La URL JDBC no contiene credenciales; estas permanecen en memoria y no se imprimen.
        return Map.of("spring.datasource.url", jdbcUrl,
                "spring.datasource.username", username, "spring.datasource.password", password);
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
