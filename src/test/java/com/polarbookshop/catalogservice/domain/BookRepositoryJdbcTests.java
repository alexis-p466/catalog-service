package com.polarbookshop.catalogservice.domain;

import static org.assertj.core.api.Assertions.*;

import com.polarbookshop.catalogservice.config.DataConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.test.context.ActiveProfiles;

@DataJdbcTest
@Import(DataConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("integration")
class BookRepositoryJdbcTests {
  @Autowired BookRepository books;
  @Autowired JdbcAggregateTemplate template;
  final Book ice = Book.of("0306406152", "Ice", "Lee", 9.0, "North Press");
  final Book snow = Book.of("097522980X", "Snow", "Kim", 11.0, null);

  @Test
  void findExisting() {
    template.insert(ice);
    assertThat(books.findByIsbn(ice.isbn()))
        .get()
        .extracting(Book::publisher)
        .isEqualTo("North Press");
  }

  @Test
  void findMissing() {
    assertThat(books.findByIsbn(ice.isbn())).isEmpty();
  }

  @Test
  void listBooks() {
    template.insert(ice);
    template.insert(snow);
    assertThat(books.findAll())
        .extracting(Book::isbn)
        .containsExactlyInAnyOrder(ice.isbn(), snow.isbn());
  }

  @Test
  void existsByIsbn() {
    template.insert(ice);
    assertThat(books.existsByIsbn(ice.isbn())).isTrue();
    assertThat(books.existsByIsbn(snow.isbn())).isFalse();
  }

  @Test
  void deleteByIsbn() {
    template.insert(ice);
    books.deleteByIsbn(ice.isbn());
    assertThat(books.findByIsbn(ice.isbn())).isEmpty();
  }

  @Test
  void saveSetsCreationDate() {
    assertThat(books.save(ice).createdDate()).isNotNull();
  }

  @Test
  void searchByAuthor() {
    template.insert(ice);
    template.insert(snow);
    assertThat(books.findAllByAuthor("Lee")).extracting(Book::isbn).containsExactly(ice.isbn());
  }

  @Test
  void staleUpdateFails() {
    template.insert(ice);
    var first = books.findByIsbn(ice.isbn()).orElseThrow();
    var stale = books.findByIsbn(ice.isbn()).orElseThrow();
    books.save(first.withDetails(snow));
    assertThatThrownBy(() -> books.save(stale))
        .isInstanceOf(OptimisticLockingFailureException.class);
  }
}
