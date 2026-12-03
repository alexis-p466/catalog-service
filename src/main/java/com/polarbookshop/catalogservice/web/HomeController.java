package com.polarbookshop.catalogservice.web;

import com.polarbookshop.catalogservice.config.PolarProperties;
import org.springframework.web.bind.annotation.*;

@RestController
public class HomeController {
  private final PolarProperties properties;

  public HomeController(PolarProperties properties) {
    this.properties = properties;
  }

  @GetMapping("/")
  public String greeting() {
    return properties.greeting();
  }
}
