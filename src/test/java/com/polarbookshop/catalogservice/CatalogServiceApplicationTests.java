package com.polarbookshop.catalogservice;

import static org.assertj.core.api.Assertions.assertThat;

import com.polarbookshop.catalogservice.domain.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CatalogServiceApplicationTests {

  @Autowired private WebTestClient webTestClient;

  @Test
  void whenPostRequestThenBookCreated() {
    var expected = new Book("9780306406157", "Title", "Author", 9.90);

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
    var book = new Book("0306406152", "Arctic", "Lee", 9.0);
    var updated = new Book(book.isbn(), "Arctic", "Lee", 12.0);
    String uri = "/books/" + book.isbn();
    webTestClient.post().uri("/books").bodyValue(book).exchange().expectStatus().isCreated();
    webTestClient
        .get()
        .uri(uri)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(Book.class)
        .isEqualTo(book);
    webTestClient
        .put()
        .uri(uri)
        .bodyValue(updated)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(Book.class)
        .isEqualTo(updated);
    webTestClient.delete().uri(uri).exchange().expectStatus().isNoContent();
    webTestClient.get().uri(uri).exchange().expectStatus().isNotFound();
  }

  @Test
  void putCreatesMissingBook() {
    var book = new Book("097522980X", "Ice", "Kim", 5.0);
    webTestClient
        .put()
        .uri("/books/" + book.isbn())
        .bodyValue(book)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody(Book.class)
        .isEqualTo(book);
  }

  @Test
  void mismatchedIsbnsLeaveCatalogAlone() {
    var book = new Book("0134685997", "Title", "Author", 8.0);
    String path = "/books/0132350882";
    webTestClient.put().uri(path).bodyValue(book).exchange().expectStatus().isBadRequest();
    webTestClient.get().uri(path).exchange().expectStatus().isNotFound();
    webTestClient.get().uri("/books/" + book.isbn()).exchange().expectStatus().isNotFound();
  }
}
