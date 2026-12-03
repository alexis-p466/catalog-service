package com.polarbookshop.catalogservice.domain;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BookValidationTests {

  private static Validator validator;

  @BeforeAll
  static void setUp() {
    validator = Validation.buildDefaultValidatorFactory().getValidator();
  }

  @Test
  void whenAllFieldsCorrectThenValidationSucceeds() {
    var book = Book.of("0306406152", "Title", "Author", 9.90, null);
    Set<ConstraintViolation<Book>> violations = validator.validate(book);
    assertThat(violations).isEmpty();
  }

  @Test
  void whenIsbnDefinedButIncorrectThenValidationFails() {
    var book = Book.of("a234567890", "Title", "Author", 9.90, null);
    Set<ConstraintViolation<Book>> violations = validator.validate(book);
    assertThat(violations).hasSize(1);
    assertThat(violations.iterator().next().getMessage())
        .isEqualTo("The ISBN format must be valid.");
  }

  @Test
  void blankTitle() {
    var errors = validator.validate(Book.of("0306406152", " ", "Author", 1.0, null));
    assertThat(errors)
        .extracting(error -> error.getPropertyPath().toString())
        .containsExactly("title");
  }

  @Test
  void blankAuthor() {
    var errors = validator.validate(Book.of("0306406152", "Title", "", 1.0, null));
    assertThat(errors)
        .extracting(error -> error.getPropertyPath().toString())
        .containsExactly("author");
  }

  @Test
  void missingPrice() {
    var errors = validator.validate(Book.of("0306406152", "Title", "Author", null, null));
    assertThat(errors)
        .extracting(error -> error.getPropertyPath().toString())
        .containsExactly("price");
  }

  @Test
  void zeroPrice() {
    var errors = validator.validate(Book.of("0306406152", "Title", "Author", 0.0, null));
    assertThat(errors)
        .extracting(error -> error.getPropertyPath().toString())
        .containsExactly("price");
  }

  @ParameterizedTest
  @ValueSource(strings = {"097522980X", "9780306406157"})
  void acceptsValidCheckDigits(String isbn) {
    assertThat(validator.validate(Book.of(isbn, "Title", "Author", 1.0, null))).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"0306406153", "9780306406158"})
  void rejectsWrongCheckDigits(String isbn) {
    assertThat(validator.validate(Book.of(isbn, "Title", "Author", 1.0, null))).hasSize(1);
  }
}
