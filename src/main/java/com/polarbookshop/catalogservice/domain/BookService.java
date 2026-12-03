package com.polarbookshop.catalogservice.domain;

import org.springframework.stereotype.Service;

@Service
public class BookService {

  private final BookRepository bookRepository;

  // Constructor injection: the dependency is required, final, and never null.
  public BookService(BookRepository bookRepository) {
    this.bookRepository = bookRepository;
  }

  public Iterable<Book> viewBookList() {
    return bookRepository.findAll();
  }

  public Book viewBookDetails(String isbn) {
    return bookRepository.findByIsbn(isbn).orElseThrow(() -> new BookNotFoundException(isbn));
  }

  public Book addBookToCatalog(Book book) {
    if (!bookRepository.insert(book)) {
      throw new BookAlreadyExistsException(book.isbn());
    }
    return book;
  }

  public void removeBookFromCatalog(String isbn) {
    bookRepository.deleteByIsbn(isbn);
  }

  public boolean editBookDetails(Book book) {
    return bookRepository.upsert(book);
  }
}
