package com.polarbookshop.catalogservice.domain;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({
  ElementType.FIELD,
  ElementType.PARAMETER,
  ElementType.METHOD,
  ElementType.RECORD_COMPONENT
})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = IsbnValidator.class)
public @interface ValidIsbn {
  String message() default "The ISBN format must be valid.";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
