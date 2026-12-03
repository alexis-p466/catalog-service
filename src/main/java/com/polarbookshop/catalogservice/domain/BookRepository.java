package com.polarbookshop.catalogservice.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jdbc.repository.query.*;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;

public interface BookRepository extends CrudRepository<Book, Long> {
  Optional<Book> findByIsbn(String isbn);

  boolean existsByIsbn(String isbn);

  List<Book> findAllByAuthor(String author);

  @Modifying
  @Transactional
  @Query("delete from book where isbn = :isbn")
  void deleteByIsbn(String isbn);
}
