package com.polarbookshop.catalogservice.demo;

import com.polarbookshop.catalogservice.domain.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "polar.testdata.enabled", havingValue = "true")
public class BookDataLoader {
  private final BookService books;

  public BookDataLoader(BookService books) {
    this.books = books;
  }

  @EventListener(ApplicationReadyEvent.class)
  public void load() {
    seed(Book.of("0306406152", "Northern Lights", "Lyra Silverstar", 9.90, null));
    seed(Book.of("097522980X", "Polar Journey", "Iorek Polarson", 12.90, null));
  }

  private void seed(Book book) {
    try {
      books.addBookToCatalog(book);
    } catch (BookAlreadyExistsException alreadySeeded) {
      // Another replica or an earlier startup already added this ISBN.
    }
  }
}
