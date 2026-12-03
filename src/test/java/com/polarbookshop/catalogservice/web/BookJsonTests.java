package com.polarbookshop.catalogservice.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.polarbookshop.catalogservice.domain.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

@JsonTest
class BookJsonTests {

  private static final java.time.Instant now = java.time.Instant.parse("2026-01-01T12:00:00Z");
  @Autowired private JacksonTester<Book> json;

  @Test
  void testSerialize() throws Exception {
    var book =
        new Book(3L, "0306406152", "Title", "Author", 9.90, "Press", now, now, null, null, 2);
    var content = json.write(book);
    assertThat(content).extractingJsonPathNumberValue("@.id").isEqualTo(3);
    assertThat(content).extractingJsonPathNumberValue("@.version").isEqualTo(2);
    assertThat(content).extractingJsonPathStringValue("@.createdDate").isEqualTo(now.toString());
    assertThat(content)
        .extractingJsonPathStringValue("@.lastModifiedDate")
        .isEqualTo(now.toString());
    assertThat(content).extractingJsonPathStringValue("@.publisher").isEqualTo("Press");
    assertThat(content).extractingJsonPathStringValue("@.isbn").isEqualTo(book.isbn());
    assertThat(content).extractingJsonPathStringValue("@.title").isEqualTo(book.title());
    assertThat(content).extractingJsonPathStringValue("@.author").isEqualTo(book.author());
    assertThat(content).extractingJsonPathNumberValue("@.price").isEqualTo(book.price());
  }

  @Test
  void testDeserialize() throws Exception {
    var content =
"""
{
"isbn": "0306406152",
"id":3, "publisher":"Press", "version":2,
"createdDate":"2026-01-01T12:00:00Z", "lastModifiedDate":"2026-01-01T12:00:00Z",
"title": "Title",
"author": "Author",
"price": 9.90
}
""";
    assertThat(json.parse(content))
        .usingRecursiveComparison()
        .isEqualTo(
            new Book(3L, "0306406152", "Title", "Author", 9.90, "Press", now, now, null, null, 2));
  }
}
