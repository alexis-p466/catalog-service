# Polar Bookshop Catalog Service

[![Commit Stage](https://github.com/alexis-p466/catalog-service/actions/workflows/commit-stage.yml/badge.svg)](https://github.com/alexis-p466/catalog-service/actions/workflows/commit-stage.yml)

This is my solo P466 Practicum 1. The service keeps books in memory, so restarting it clears the catalog.

## Run

With JDK 21, run these commands from this directory.

```bash
./gradlew build
./gradlew bootRun
```

Run curl http://localhost:9001/books in another terminal. A fresh catalog returns an empty list.

## Exercise notes

- PUT returns 201 on creation and 200 on update. It rejects mismatched ISBNs with 400 to avoid saving the wrong book.
- ISBN validation verifies the ISBN-10 or ISBN-13 check digit.
- DELETE returns 204 for a missing book. Repeating the request leaves the book absent, so the operation is idempotent.

[API demo](docs/api-demo.md) · [Bonus answers](docs/answers.md)
