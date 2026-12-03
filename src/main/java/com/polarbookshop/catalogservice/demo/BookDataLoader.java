package com.polarbookshop.catalogservice.demo;

import com.polarbookshop.catalogservice.domain.*;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("testdata")
public class BookDataLoader {
  private final BookRepository books;
  public BookDataLoader(BookRepository books) { this.books = books; }
  @EventListener(ApplicationReadyEvent.class)
  public void load() {
    books.insert(new Book("0306406152", "Northern Lights", "Lyra Silverstar", 9.90));
    books.insert(new Book("097522980X", "Polar Journey", "Iorek Polarson", 12.90));
  }
}
