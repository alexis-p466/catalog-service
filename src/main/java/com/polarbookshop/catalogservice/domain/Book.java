package com.polarbookshop.catalogservice.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;
import org.springframework.data.annotation.*;

public record Book(
    @Id Long id,
    @NotBlank(message = "The book ISBN must be defined.") @ValidIsbn String isbn,
    @NotBlank(message = "The book title must be defined.") String title,
    @NotBlank(message = "The book author must be defined.") String author,
    @NotNull(message = "The book price must be defined.")
        @Positive(message = "The book price must be greater than zero.")
        Double price,
    String publisher,
    @CreatedDate Instant createdDate,
    @LastModifiedDate Instant lastModifiedDate,
    @CreatedBy String createdBy,
    @LastModifiedBy String lastModifiedBy,
    @Version Integer version) {
  public static Book of(String isbn, String title, String author, Double price, String publisher) {
    return new Book(null, isbn, title, author, price, publisher, null, null, null, null, null);
  }

  public Book withDetails(Book input) {
    return new Book(
        id,
        isbn,
        input.title,
        input.author,
        input.price,
        input.publisher,
        createdDate,
        lastModifiedDate,
        createdBy,
        lastModifiedBy,
        version);
  }
}
