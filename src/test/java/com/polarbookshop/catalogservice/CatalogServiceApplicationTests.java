package com.polarbookshop.catalogservice;

import static org.assertj.core.api.Assertions.assertThat;

import com.polarbookshop.catalogservice.domain.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@org.springframework.test.context.ActiveProfiles("integration")
@org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient(
    timeout = "30s")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CatalogServiceApplicationTests {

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
                    .ignoringFields("id", "version", "createdDate", "lastModifiedDate")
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
                    .ignoringFields("id", "version", "createdDate", "lastModifiedDate")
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
                    .ignoringFields("id", "version", "createdDate", "lastModifiedDate")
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
