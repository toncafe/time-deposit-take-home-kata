package org.ikigaidigital.api;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiContractTest {
    private static final Path COMMITTED_SPEC = Paths.get("src", "main", "resources", "openapi", "v1", "openapi.yaml");
    private static final List<String> HTTP_METHODS =
            List.of("get", "put", "post", "delete", "options", "head", "patch", "trace");

    @Test
    void exactlyTwoBusinessOperationsAreDocumented() throws IOException {
        Map<String, Object> root = loadSpec();

        // Anything under the Quarkus management root is infrastructure, not a business endpoint.
        Set<String> businessOperations = new TreeSet<>();
        for (Map.Entry<String, Object> pathEntry : paths(root).entrySet()) {
            String path = pathEntry.getKey();
            if (path.startsWith("/q/")) {
                continue;
            }
            Map<String, Object> pathItem = object(pathEntry.getValue());
            for (String method : HTTP_METHODS) {
                if (pathItem.containsKey(method)) {
                    businessOperations.add(method.toUpperCase(Locale.ROOT) + " " + path);
                }
            }
        }

        assertThat(businessOperations).containsExactlyInAnyOrder(
                "GET /api/v1/time-deposits",
                "POST /api/v1/time-deposits/balance-updates");
    }

    @Test
    void balanceUpdateAcceptsAnOptionalDateQueryParameter() throws IOException {
        Map<String, Object> post = operation(loadSpec(), "/api/v1/time-deposits/balance-updates", "post");

        Map<String, Object> dateParameter = parameters(post).stream()
                .filter(parameter -> "date".equals(parameter.get("name")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("POST /balance-updates does not document a date parameter"));

        assertThat(dateParameter.get("in")).isEqualTo("query");
        assertThat(dateParameter.get("required")).isEqualTo(Boolean.FALSE);
    }

    @Test
    void depositResponseSchemaContainsEveryDocumentedField() throws IOException {
        Map<String, Object> root = loadSpec();
        Map<String, Object> get = operation(root, "/api/v1/time-deposits", "get");
        Map<String, Object> schema = dereference(root, responseSchema(get));

        assertThat(schema.get("type")).isEqualTo("array");
        Map<String, Object> depositSchema = dereference(root, object(schema.get("items")));

        assertThat(properties(depositSchema)).containsKeys(
                "id", "planType", "balance", "openedDate", "lastInterestAppliedDate", "withdrawals");
    }

    @Test
    void postDocumentsBadRequestForUnparseableDate() throws IOException {
        Map<String, Object> post = operation(loadSpec(), "/api/v1/time-deposits/balance-updates", "post");

        Map<String, Object> responses = object(post.get("responses"));

        assertThat(responses).containsKey("400");
        assertThat(object(responses.get("400"))).containsKey("description");
    }

    @Test
    void lastInterestAppliedDateMayBeNull() throws IOException {
        Map<String, Object> root = loadSpec();
        Map<String, Object> get = operation(root, "/api/v1/time-deposits", "get");
        Map<String, Object> depositSchema = dereference(root, object(responseSchema(get).get("items")));

        Map<String, Object> lastInterestAppliedDate = property(depositSchema, "lastInterestAppliedDate");
        assertThat(permitsNull(root, lastInterestAppliedDate))
                .as("lastInterestAppliedDate must permit null")
                .isTrue();

        Map<String, Object> openedDate = property(depositSchema, "openedDate");
        assertThat(permitsNull(root, openedDate))
                .as("openedDate must stay non-nullable")
                .isFalse();

        Map<String, Object> withdrawals = property(depositSchema, "withdrawals");
        Map<String, Object> withdrawalSchema = dereference(root, object(withdrawals.get("items")));
        Map<String, Object> withdrawalDate = property(withdrawalSchema, "date");
        assertThat(permitsNull(root, withdrawalDate))
                .as("withdrawal date must stay non-nullable")
                .isFalse();
    }

    private static Map<String, Object> property(Map<String, Object> schema, String name) {
        return object(properties(schema).get(name));
    }

    private static boolean permitsNull(Map<String, Object> root, Map<String, Object> schema) {
        return declaresNull(schema) || declaresNull(dereference(root, schema));
    }

    private static boolean declaresNull(Map<String, Object> schema) {
        if (Boolean.TRUE.equals(schema.get("nullable"))) {
            return true;
        }
        Object type = schema.get("type");
        if (type instanceof List<?> types) {
            return types.contains("string") && types.contains("null");
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> loadSpec() throws IOException {
        try (var reader = Files.newBufferedReader(COMMITTED_SPEC)) {
            return (Map<String, Object>) new Yaml().load(reader);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> paths(Map<String, Object> root) {
        return (Map<String, Object>) root.get("paths");
    }

    private static Map<String, Object> operation(Map<String, Object> root, String path, String method) {
        Map<String, Object> pathItem = object(paths(root).get(path));
        assertThat(pathItem).as("path " + path).containsKey(method);
        return object(pathItem.get(method));
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> parameters(Map<String, Object> operation) {
        Object parameters = operation.get("parameters");
        if (parameters == null) {
            return List.of();
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object parameter : (List<Object>) parameters) {
            result.add(object(parameter));
        }
        return result;
    }

    private static Map<String, Object> responseSchema(Map<String, Object> operation) {
        Map<String, Object> responses = object(operation.get("responses"));
        Map<String, Object> ok = object(responses.get("200"));
        Map<String, Object> content = object(ok.get("content"));
        Map<String, Object> mediaType = object(content.get("application/json"));
        return object(mediaType.get("schema"));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> dereference(Map<String, Object> root, Map<String, Object> schema) {
        Object reference = schema.get("$ref");
        if (!(reference instanceof String ref)) {
            return schema;
        }
        String name = ref.substring(ref.lastIndexOf('/') + 1);
        Map<String, Object> components = object(root.get("components"));
        Map<String, Object> schemas = object(components.get("schemas"));
        assertThat(schemas).as("schema " + ref).containsKey(name);
        return object(schemas.get(name));
    }

    private static Map<String, Object> properties(Map<String, Object> schema) {
        return object(schema.get("properties"));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> object(Object value) {
        if (value instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        return new LinkedHashMap<>();
    }
}
