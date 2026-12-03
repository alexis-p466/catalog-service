package com.polarbookshop.catalogservice.web;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.polarbookshop.catalogservice.domain.Book;
import com.polarbookshop.catalogservice.domain.BookAlreadyExistsException;
import com.polarbookshop.catalogservice.domain.BookNotFoundException;
import com.polarbookshop.catalogservice.domain.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookController.class)
class BookControllerMvcTests {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private BookService bookService;

  @Test
  void whenGetBookNotExistingThenShouldReturn404() throws Exception {
    String isbn = "7373731394";
    given(bookService.viewBookDetails(isbn)).willThrow(BookNotFoundException.class);

    mockMvc.perform(get("/books/" + isbn)).andExpect(status().isNotFound());
  }

  @Test
  void duplicateIsbnReturns422() throws Exception {
    var book = Book.of("0306406152", "Ice", "Lee", 9.0, null);
    given(bookService.addBookToCatalog(book))
        .willThrow(new BookAlreadyExistsException(book.isbn()));
    mockMvc
        .perform(
            post("/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
"""
{"isbn":"0306406152","title":"Ice","author":"Lee","price":9}
"""))
        .andExpect(status().isUnprocessableEntity());
  }

  @Test
  void invalidBookReturns400() throws Exception {
    mockMvc
        .perform(post("/books").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.title").exists());
  }

  @Test
  void searchByAuthor() throws Exception {
    given(bookService.viewBookList("Lee"))
        .willReturn(java.util.List.of(Book.of("0306406152", "Ice", "Lee", 9.0, "North Press")));
    mockMvc
        .perform(get("/books").param("author", "Lee"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].author").value("Lee"));
  }
}
