package com.polarbookshop.catalogservice;

import static org.assertj.core.api.Assertions.assertThat;

import com.polarbookshop.catalogservice.domain.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.*;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.MountableFile;

@org.springframework.test.context.ActiveProfiles("integration")
@org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient(
    timeout = "30s")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@org.testcontainers.junit.jupiter.Testcontainers
class CatalogServiceApplicationTests {
  @org.testcontainers.junit.jupiter.Container
  static GenericContainer<?> keycloak =
      new GenericContainer<>("quay.io/keycloak/keycloak:26.0")
          .withCopyFileToContainer(
              MountableFile.forClasspathResource("test-realm-config.json"),
              "/opt/keycloak/data/import/realm.json")
          .withCommand("start-dev", "--import-realm")
          .withExposedPorts(8080)
          .waitingFor(
              Wait.forHttp("/realms/PolarBookshop/.well-known/openid-configuration")
                  .withStartupTimeout(java.time.Duration.ofMinutes(4)));

  static String issuer() {
    return "http://"
        + keycloak.getHost()
        + ":"
        + keycloak.getMappedPort(8080)
        + "/realms/PolarBookshop";
  }

  @DynamicPropertySource
  static void properties(DynamicPropertyRegistry registry) {
    registry.add(
        "spring.security.oauth2.resourceserver.jwt.issuer-uri",
        CatalogServiceApplicationTests::issuer);
  }

  static String token(String user) {
    return WebClient.create()
        .post()
        .uri(issuer() + "/protocol/openid-connect/token")
        .body(
            BodyInserters.fromFormData("client_id", "polar-test")
                .with("grant_type", "password")
                .with("username", user)
                .with("password", "password"))
        .retrieve()
        .bodyToMono(com.fasterxml.jackson.databind.JsonNode.class)
        .block()
        .get("access_token")
        .asText();
  }

  @BeforeEach
  void login() {
    webTestClient =
        webTestClient.mutate().defaultHeaders(h -> h.setBearerAuth(token("isabelle"))).build();
  }

  @Test
  void customerCannotWrite() {
    webTestClient
        .post()
        .uri("/books")
        .headers(h -> h.setBearerAuth(token("bjorn")))
        .bodyValue(Book.of("0306406152", "Ice", "Lee", 9.0, null))
        .exchange()
        .expectStatus()
        .isForbidden();
  }

  @Test
  void anonymousCannotWrite() {
    webTestClient
        .mutate()
        .defaultHeaders(h -> h.remove("Authorization"))
        .build()
        .post()
        .uri("/books")
        .bodyValue(Book.of("0306406152", "Ice", "Lee", 9.0, null))
        .exchange()
        .expectStatus()
        .isUnauthorized();
  }

  @Autowired private com.polarbookshop.catalogservice.domain.BookRepository books;

  @org.junit.jupiter.api.AfterEach
  void clearTestCatalog() {
    books.deleteAll();
  }

  @Autowired private WebTestClient webTestClient;

  @Test
  void whenPostRequestThenBookCreated() {
    var expected = Book.of("9780306406157", "Title", "Author", 9.90, null);

    webTestClient
        .post()
        .uri("/books")
        .bodyValue(expected)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody(Book.class)
        .value(
            actual -> {
              assertThat(actual).isNotNull();
              assertThat(actual.isbn()).isEqualTo(expected.isbn());
            });
  }

  @Test
  void bookLifecycle() {
    var book = Book.of("0306406152", "Arctic", "Lee", 9.0, null);
    var updated = Book.of(book.isbn(), "Arctic", "Lee", 12.0, null);
    String uri = "/books/" + book.isbn();
    webTestClient.post().uri("/books").bodyValue(book).exchange().expectStatus().isCreated();
    webTestClient
        .get()
        .uri(uri)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(Book.class)
        .value(
            actual ->
                assertThat(actual)
                    .usingRecursiveComparison()
                    .ignoringFields(
                        "id",
                        "version",
                        "createdDate",
                        "lastModifiedDate",
                        "createdBy",
                        "lastModifiedBy")
                    .isEqualTo(book));
    webTestClient
        .put()
        .uri(uri)
        .bodyValue(updated)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(Book.class)
        .value(
            actual ->
                assertThat(actual)
                    .usingRecursiveComparison()
                    .ignoringFields(
                        "id",
                        "version",
                        "createdDate",
                        "lastModifiedDate",
                        "createdBy",
                        "lastModifiedBy")
                    .isEqualTo(updated));
    webTestClient.delete().uri(uri).exchange().expectStatus().isNoContent();
    webTestClient.get().uri(uri).exchange().expectStatus().isNotFound();
  }

  @Test
  void putCreatesMissingBook() {
    var book = Book.of("097522980X", "Ice", "Kim", 5.0, null);
    webTestClient
        .put()
        .uri("/books/" + book.isbn())
        .bodyValue(book)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody(Book.class)
        .value(
            actual ->
                assertThat(actual)
                    .usingRecursiveComparison()
                    .ignoringFields(
                        "id",
                        "version",
                        "createdDate",
                        "lastModifiedDate",
                        "createdBy",
                        "lastModifiedBy")
                    .isEqualTo(book));
  }

  @Test
  void mismatchedIsbnsLeaveCatalogAlone() {
    var book = Book.of("0134685997", "Title", "Author", 8.0, null);
    String path = "/books/0132350882";
    webTestClient.put().uri(path).bodyValue(book).exchange().expectStatus().isBadRequest();
    webTestClient.get().uri(path).exchange().expectStatus().isNotFound();
    webTestClient.get().uri("/books/" + book.isbn()).exchange().expectStatus().isNotFound();
  }

  @Test
  void stalePutReturns409() {
    var book = Book.of("0132350882", "Clean Code", "Martin", 20.0, "Press");
    String uri = "/books/" + book.isbn();
    var first =
        webTestClient
            .post()
            .uri("/books")
            .bodyValue(book)
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(Book.class)
            .returnResult()
            .getResponseBody();
    webTestClient.put().uri(uri).bodyValue(first).exchange().expectStatus().isOk();
    webTestClient.put().uri(uri).bodyValue(first).exchange().expectStatus().isEqualTo(409);
    webTestClient.delete().uri(uri).exchange().expectStatus().isNoContent();
  }
}
