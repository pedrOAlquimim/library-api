package br.com.library;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@TestPropertySource(
    locations = "file:src/main/resources/application.properties",
    properties = "spring.datasource.url=jdbc:h2:mem:errors;MODE=PostgreSQL")
class ErrorResponseTest {

  @Value("${local.server.port}")
  int port;

  private final HttpClient client = HttpClient.newHttpClient();

  private HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
    return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
  }

  private HttpRequest.Builder request(String path) {
    return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
  }

  @Test
  void notFoundIncludesExceptionMessage() throws Exception {
    HttpResponse<String> response = send(request("/books/999999").GET());
    assertThat(response.statusCode()).isEqualTo(404);
    assertThat(response.body()).contains("\"message\":\"Book 999999 not found\"");
  }

  @Test
  void validationErrorIncludesFieldErrors() throws Exception {
    HttpResponse<String> response =
        send(
            request("/books")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{}")));
    assertThat(response.statusCode()).isEqualTo(400);
    assertThat(response.body()).contains("\"errors\"").contains("\"field\":\"title\"");
  }
}
