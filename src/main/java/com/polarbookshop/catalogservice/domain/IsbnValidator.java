package com.polarbookshop.catalogservice.domain;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {
  @Override
  public boolean isValid(String isbn, ConstraintValidatorContext context) {
    if (isbn == null || isbn.isBlank()) return true; // @NotBlank handles this.
    int sum = 0;
    if (isbn.matches("[0-9]{9}[0-9X]")) {
      for (int i = 0; i < 10; i++) {
        int digit = isbn.charAt(i) == 'X' ? 10 : isbn.charAt(i) - '0';
        sum += digit * (10 - i);
      }
      return sum % 11 == 0;
    }
    if (!isbn.matches("97[89][0-9]{10}")) return false;
    for (int i = 0; i < 13; i++) {
      sum += (isbn.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
    }
    return sum % 10 == 0;
  }
}
