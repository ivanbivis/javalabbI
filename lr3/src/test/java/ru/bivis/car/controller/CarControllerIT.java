package ru.bivis.car.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class CarControllerIT {
    private static final Pattern SERVER_PORT = Pattern.compile("Tomcat started on port (\\d+)");
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void packagedApplicationPersistsCarsInPostgres(@TempDir Path directory) throws Exception {
        try (PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18")) {
            postgres.start();
            Path log = directory.resolve("application.log");
            ProcessBuilder builder = new ProcessBuilder(
                    Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                    "-jar", System.getProperty("application.jar"),
                    "--server.address=127.0.0.1", "--server.port=0");
            builder.environment().put("SPRING_DATASOURCE_URL", postgres.getJdbcUrl());
            builder.environment().put("SPRING_DATASOURCE_USERNAME", postgres.getUsername());
            builder.environment().put("SPRING_DATASOURCE_PASSWORD", postgres.getPassword());
            Process application = builder.redirectErrorStream(true).redirectOutput(log.toFile()).start();
            try {
                verifyCrud(awaitServer(application, log));
            } finally {
                application.destroy();
                if (!application.waitFor(10, TimeUnit.SECONDS)) {
                    application.destroyForcibly().waitFor();
                }
            }
        }
    }

    private URI awaitServer(Process application, Path log) throws Exception {
        Instant deadline = Instant.now().plusSeconds(60);
        while (application.isAlive() && Instant.now().isBefore(deadline)) {
            Matcher port = SERVER_PORT.matcher(Files.readString(log));
            if (port.find()) {
                return URI.create("http://127.0.0.1:" + port.group(1) + "/cars");
            }
            Thread.sleep(100);
        }
        throw new AssertionError("Приложение не запустилось:\n" + Files.readString(log));
    }

    private void verifyCrud(URI cars) throws Exception {
        String input = """
                {"model":"Golf","year":2019}
                """;
        int id = Integer.parseInt(request("POST", cars, input, 201));
        assertTrue(id > 0);
        URI car = URI.create(cars + "/" + id);
        JsonNode saved = mapper.readTree(request("GET", car, null, 200));
        assertEquals(id, saved.get("id").asInt());
        assertEquals("Golf", saved.get("model").asText());
        assertEquals(2019, saved.get("year").asInt());
        assertEquals(saved, mapper.readTree(request("GET", URI.create(cars + "?model=Golf"), null, 200)));
        assertEquals(saved, mapper.readTree(request("GET", cars, null, 200)).get(0));

        request("PUT", car, """
                {"model":"Polo","year":2020}
                """, 204);
        JsonNode updated = mapper.readTree(request("GET", car, null, 200));
        assertEquals("Polo", updated.get("model").asText());
        assertEquals(2020, updated.get("year").asInt());
        request("DELETE", car, null, 204);
        request("GET", car, null, 404);
        assertEquals(0, mapper.readTree(request("GET", cars, null, 200)).size());
    }

    private String request(String method, URI uri, String body, int expectedStatus) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(expectedStatus, response.statusCode(), method + " " + uri + ": " + response.body());
        return response.body();
    }
}
