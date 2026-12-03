package com.polarbookshop.catalogservice.web;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@org.springframework.context.annotation.Import(
    com.polarbookshop.catalogservice.config.SecurityConfig.class)
@WebMvcTest(BookController.class)
class BookControllerMvcTests {

  @MockitoBean org.springframework.security.oauth2.jwt.JwtDecoder decoder;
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
                .with(employee())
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
        .perform(
            post("/books").with(employee()).contentType(MediaType.APPLICATION_JSON).content("{}"))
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

  static org.springframework.test.web.servlet.request.RequestPostProcessor employee() {
    return org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.jwt()
        .authorities(
            new org.springframework.security.core.authority.SimpleGrantedAuthority(
                "ROLE_employee"));
  }

  @Test
  void deletePolicies() throws Exception {
    var path = "/books/0306406152";
    mockMvc.perform(delete(path)).andExpect(status().isUnauthorized());
    mockMvc
        .perform(delete(path).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer"))))
        .andExpect(status().isForbidden());
    mockMvc.perform(delete(path).with(employee())).andExpect(status().isNoContent());
  }
}
