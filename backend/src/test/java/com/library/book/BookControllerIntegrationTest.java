package com.library.book;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class BookControllerIntegrationTest {
  @Autowired
  private TestRestTemplate rest;

  @Autowired
  private BookRepository books;

  @BeforeEach
  void resetData() {
    books.deleteAll();
  }

  @AfterEach
  void cleanUp() {
    // H2 test DB is shared across test classes; leave it as found for SchemaValidationTest.
    books.deleteAll();
  }

  @Test
  void createBookReturnsCreatedWithEnvelope() {
    ResponseEntity<Map> response = rest.postForEntity("/api/v1/books", json(
        "{\"isbn\":\"978-1\",\"title\":\"Clean Code\",\"author\":\"Robert Martin\",\"totalCopies\":3}"), Map.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().get("code")).isEqualTo("OK");
    Map<?, ?> data = (Map<?, ?>) response.getBody().get("data");
    assertThat(data.get("id")).isNotNull();
    assertThat(data.get("isbn")).isEqualTo("978-1");
    assertThat(data.get("title")).isEqualTo("Clean Code");
    assertThat(data.get("author")).isEqualTo("Robert Martin");
    assertThat(data.get("totalCopies")).isEqualTo(3);
    assertThat(data.get("availableCopies")).isEqualTo(3);
    assertThat(data.get("status")).isEqualTo("ACTIVE");
    assertThat(books.count()).isEqualTo(1);
  }

  @Test
  void duplicateIsbnReturnsConflict() {
    rest.postForEntity("/api/v1/books", json(
        "{\"isbn\":\"978-1\",\"title\":\"First\",\"author\":\"A\",\"totalCopies\":1}"), Map.class);

    ResponseEntity<Map> response = rest.postForEntity("/api/v1/books", json(
        "{\"isbn\":\"978-1\",\"title\":\"Second\",\"author\":\"B\",\"totalCopies\":2}"), Map.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().get("code")).isEqualTo("CONFLICT");
    assertThat(books.count()).isEqualTo(1);
  }

  @Test
  void validationFailureReturnsBadRequest() {
    ResponseEntity<Map> response = rest.postForEntity("/api/v1/books", json(
        "{\"isbn\":\"\",\"title\":\"No ISBN\",\"author\":\"A\",\"totalCopies\":1}"), Map.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().get("code")).isEqualTo("INVALID_PARAM");
    assertThat(books.count()).isZero();
  }

  @Test
  void listBooksFiltersByTitleOrAuthorAndPaginates() {
    rest.postForEntity("/api/v1/books", json(
        "{\"isbn\":\"1\",\"title\":\"Clean Code\",\"author\":\"Robert Martin\",\"totalCopies\":2}"), Map.class);
    rest.postForEntity("/api/v1/books", json(
        "{\"isbn\":\"2\",\"title\":\"Design Patterns\",\"author\":\"Gamma\",\"totalCopies\":2}"), Map.class);
    rest.postForEntity("/api/v1/books", json(
        "{\"isbn\":\"3\",\"title\":\"Refactoring\",\"author\":\"Martin Fowler\",\"totalCopies\":2}"), Map.class);

    ResponseEntity<Map> byTitle = rest.getForEntity("/api/v1/books?q=clean", Map.class);
    assertThat(byTitle.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(byTitle.getBody().get("code")).isEqualTo("OK");
    assertThat(titles(byTitle.getBody())).containsExactly("Clean Code");

    ResponseEntity<Map> byAuthor = rest.getForEntity("/api/v1/books?q=martin", Map.class);
    assertThat(titles(byAuthor.getBody())).containsExactly("Clean Code", "Refactoring");

    ResponseEntity<Map> paged = rest.getForEntity("/api/v1/books?page=1&size=2", Map.class);
    assertThat(titles(paged.getBody())).containsExactly("Refactoring");
    assertThat(data(paged.getBody()).get("totalElements")).isEqualTo(3);

    ResponseEntity<Map> all = rest.getForEntity("/api/v1/books", Map.class);
    assertThat(titles(all.getBody())).containsExactlyInAnyOrder("Clean Code", "Design Patterns", "Refactoring");
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> data(Map<String, Object> body) {
    return (Map<String, Object>) body.get("data");
  }

  @SuppressWarnings("unchecked")
  private static List<String> titles(Map<String, Object> body) {
    return ((List<Map<String, Object>>) data(body).get("items")).stream()
        .map(item -> (String) item.get("title"))
        .toList();
  }

  private static HttpEntity<String> json(String body) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    return new HttpEntity<>(body, headers);
  }
}
