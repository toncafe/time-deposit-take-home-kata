package org.ikigaidigital.api;

import io.smallrye.openapi.api.OpenApiConfig;
import io.smallrye.openapi.api.OperationHandler;
import io.smallrye.openapi.api.SmallRyeOpenAPI;
import io.smallrye.openapi.runtime.scanner.FilteredIndexView;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.microprofile.openapi.OASFactory;
import org.eclipse.microprofile.openapi.OASFilter;
import org.eclipse.microprofile.openapi.models.OpenAPI;
import org.eclipse.microprofile.openapi.models.servers.Server;
import org.jboss.jandex.IndexView;
import org.jboss.jandex.Indexer;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Mirrors Quarkus' OpenAPI builder so the committed spec can be regenerated without booting Quarkus or a database. */
class OpenApiDriftTest {
    private static final Path MAIN_CLASSES = Paths.get("target", "classes");
    private static final Path COMMITTED_SPEC = Paths.get("src", "main", "resources", "openapi", "v1", "openapi.yaml");

    @Test
    void committedSpecMatchesAnnotations() throws IOException {
        String regenerated = regenerate();
        Object expected = new Yaml().load(Files.newBufferedReader(COMMITTED_SPEC));
        Object actual = new Yaml().load(regenerated);

        assertThat(actual)
                .as("Committed OpenAPI spec drifted from the annotations; run ./mvnw package to refresh it")
                .isEqualTo(expected);
    }

    private static String regenerate() throws IOException {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        Config config = ConfigProvider.getConfig();
        FilteredIndexView index = new FilteredIndexView(applicationIndex(), OpenApiConfig.fromConfig(config));

        SmallRyeOpenAPI intermediate = SmallRyeOpenAPI.builder()
                .withConfig(config)
                .withIndex(index)
                .withApplicationClassLoader(classLoader)
                .withScannerClassLoader(classLoader)
                .enableModelReader(true)
                .enableStandardStaticFiles(true)
                .enableAnnotationScan(true)
                .withScannerFilter("JAX-RS"::equals)
                .withContextRootResolver(applications -> null)
                .withOperationHandler(OperationHandler.DEFAULT)
                .enableUnannotatedPathParameters(true)
                .enableStandardFilter(false)
                .withIntermediateModel(true)
                .build();

        SmallRyeOpenAPI stored = SmallRyeOpenAPI.builder()
                .enableModelReader(false)
                .enableStandardStaticFiles(false)
                .enableAnnotationScan(false)
                .enableStandardFilter(false)
                .withInitialModel(intermediate.model())
                .addFilter(new AutoServerEquivalent(config))
                .build();

        return stored.toYAML();
    }

    private static IndexView applicationIndex() throws IOException {
        if (!Files.isDirectory(MAIN_CLASSES)) {
            throw new IllegalStateException(MAIN_CLASSES + " is missing; run the build before this test");
        }
        Indexer indexer = new Indexer();
        try (var paths = Files.walk(MAIN_CLASSES)) {
            paths.filter(Files::isRegularFile)
                    .sorted()
                    .filter(path -> path.toString().endsWith(".class"))
                    .filter(path -> !path.getFileName().toString().equals("module-info.class"))
                    .forEach(path -> index(indexer, path));
        }
        indexer.indexClass(Collection.class);
        indexer.indexClass(Map.class);
        indexer.indexClass(Object.class);
        indexer.indexClass(java.time.LocalDate.class);
        return indexer.complete();
    }

    private static void index(Indexer indexer, Path path) {
        try (InputStream in = Files.newInputStream(path)) {
            indexer.index(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static final class AutoServerEquivalent implements OASFilter {
        private final String host;
        private final int port;

        private AutoServerEquivalent(Config config) {
            this.host = config.getOptionalValue("quarkus.http.host", String.class).orElse("0.0.0.0");
            this.port = config.getOptionalValue("quarkus.http.port", Integer.class).orElse(8080);
        }

        @Override
        public void filterOpenAPI(OpenAPI openAPI) {
            if (openAPI.getServers() != null && !openAPI.getServers().isEmpty()) {
                return;
            }
            List<Server> servers = new ArrayList<>();
            if ("0.0.0.0".equals(host)) {
                servers.add(server("localhost"));
            }
            servers.add(server(host));
            openAPI.setServers(servers);
        }

        private Server server(String serverHost) {
            Server server = OASFactory.createServer();
            server.setUrl("http://" + serverHost + ":" + port);
            server.setDescription("Auto generated value");
            return server;
        }
    }
}
