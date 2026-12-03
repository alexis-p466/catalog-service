package com.polarbookshop.catalogservice.domain;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

@Service
public class BookService {

  private final BookRepository bookRepository;

  // Constructor injection: the dependency is required, final, and never null.
  public BookService(BookRepository bookRepository) {
    this.bookRepository = bookRepository;
  }

  public Iterable<Book> viewBookList(String author) {
    return author == null ? bookRepository.findAll() : bookRepository.findAllByAuthor(author);
  }

  public Book viewBookDetails(String isbn) {
    return bookRepository.findByIsbn(isbn).orElseThrow(() -> new BookNotFoundException(isbn));
  }

  public Book addBookToCatalog(Book book) {
    try {
      return bookRepository.save(
          Book.of(book.isbn(), book.title(), book.author(), book.price(), book.publisher()));
    } catch (RuntimeException ex) {
      for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
        if (cause instanceof DuplicateKeyException)
          throw new BookAlreadyExistsException(book.isbn());
      }
      throw ex;
    }
  }

  public record EditResult(Book book, boolean created) {}

  public EditResult editBookDetails(Book input) {
    var existing = bookRepository.findByIsbn(input.isbn());
    if (existing.isEmpty()) return new EditResult(addBookToCatalog(input), true);
    var current = existing.get();
    if (input.version() != null && !input.version().equals(current.version())) {
      throw new OptimisticLockingFailureException("Book was updated. Reload it and retry.");
    }
    return new EditResult(bookRepository.save(current.withDetails(input)), false);
  }

  public void removeBookFromCatalog(String isbn) {
    bookRepository.deleteByIsbn(isbn);
  }
}
