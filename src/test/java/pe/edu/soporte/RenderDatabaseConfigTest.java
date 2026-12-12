package pe.edu.soporte;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import pe.edu.soporte.config.RenderDatabaseEnvironmentPostProcessor;
import static org.assertj.core.api.Assertions.*;

class RenderDatabaseConfigTest {
    private final RenderDatabaseEnvironmentPostProcessor config = new RenderDatabaseEnvironmentPostProcessor();

    @Test void convierteUriInternaSinExponerClaveEnJdbc() {
        var properties = RenderDatabaseEnvironmentPostProcessor.propiedadesJdbc(
                "postgresql://usuario:clave-demo@db-interna:5432/soporte");
        assertThat(properties.get("spring.datasource.url")).isEqualTo("jdbc:postgresql://db-interna:5432/soporte");
        assertThat(properties.get("spring.datasource.username")).isEqualTo("usuario");
        assertThat(properties.get("spring.datasource.password")).isEqualTo("clave-demo");
    }

    @Test void decodificaPorcentajesSinCambiarElSignoMas() {
        var properties = RenderDatabaseEnvironmentPostProcessor.propiedadesJdbc(
                "postgres://usuario:ab%40cd+ef%3Agh@db/soporte?sslmode=require");
        assertThat(properties.get("spring.datasource.password")).isEqualTo("ab@cd+ef:gh");
        assertThat(properties.get("spring.datasource.url")).isEqualTo("jdbc:postgresql://db:5432/soporte?sslmode=require");
    }

    @Test void rechazaEsquemaInvalidoSinMostrarLaUri() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                RenderDatabaseEnvironmentPostProcessor.propiedadesJdbc("mysql://u:secreto@db/base"))
                .withMessage("RENDER_DATABASE_URL requiere host, usuario, contrase�a y base PostgreSQL");
    }

    @Test void rechazaUriSinCredenciales() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                RenderDatabaseEnvironmentPostProcessor.propiedadesJdbc("postgresql://db/base"));
    }

    @Test void conservaConfiguracionLocalSiNoExisteUriRender() {
        var environment = new MockEnvironment().withProperty("spring.datasource.url", "jdbc:postgresql://localhost/local");
        config.postProcessEnvironment(environment, null);
        assertThat(environment.getProperty("spring.datasource.url")).isEqualTo("jdbc:postgresql://localhost/local");
    }

    @Test void dbUrlExplicitaTienePrioridad() {
        var environment = new MockEnvironment().withProperty("DB_URL", "jdbc:postgresql://otro/local")
                .withProperty("RENDER_DATABASE_URL", "postgresql://u:demo@db/base")
                .withProperty("spring.datasource.url", "jdbc:postgresql://otro/local");
        config.postProcessEnvironment(environment, null);
        assertThat(environment.getProperty("spring.datasource.url")).isEqualTo("jdbc:postgresql://otro/local");
    }

    @Test void aplicaLasPropiedadesRenderAntesDeCrearElDataSource() {
        var environment = new MockEnvironment().withProperty("RENDER_DATABASE_URL", "postgresql://u:demo@db/base");
        config.postProcessEnvironment(environment, null);
        assertThat(environment.getProperty("spring.datasource.url")).isEqualTo("jdbc:postgresql://db:5432/base");
        assertThat(environment.getProperty("spring.datasource.username")).isEqualTo("u");
        assertThat(environment.getProperty("spring.datasource.password")).isEqualTo("demo");
    }
}
