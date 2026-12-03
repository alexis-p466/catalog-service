# Polar Bookshop Catalog Service

[![Commit Stage](https://github.com/alexis-p466/catalog-service/actions/workflows/commit-stage.yml/badge.svg)](https://github.com/alexis-p466/catalog-service/actions/workflows/commit-stage.yml)

My solo P466 catalog service stores books in PostgreSQL 17. Flyway creates the schema when the service starts.

## Run

Use JDK 21 and a running Docker engine. From this directory:

```bash
./gradlew build
# First run only. For an existing stopped container, use docker start polar-postgres.
docker run -d --name polar-postgres -p 127.0.0.1:5432:5432 \
  -e POSTGRES_USER=user -e POSTGRES_PASSWORD=password \
  -e POSTGRES_DB=polardb_catalog postgres:17
java -jar build/libs/catalog-service-0.0.1-SNAPSHOT.jar
```

Run curl localhost:9001/books in another terminal. A fresh database returns an empty list. Tests start their own temporary PostgreSQL database.

## Practicum 2

- Release 1 allows a null publisher for existing rows and older instances. New instances supply it. After rollout, release 2 fills in missing publishers, adds NOT NULL and requires the field in the API.
- GET /books?author=Lyra%20Silverstar returns books by Lyra Silverstar or an empty list.
- Both ./gradlew bootRun and the JAR with POLAR_TESTDATA_ENABLED=true reset the catalog to two books.
- PUT returns 409 if the submitted version is stale.

[Configuration demo](docs/config-demo.md) · [Practicum 2 bonus answers](docs/answers-p2.md)

## Practicum 1

- PUT returns 201 on creation and 200 on update. It rejects mismatched ISBNs with 400 to avoid saving the wrong book.
- ISBN validation verifies the ISBN-10 or ISBN-13 check digit.
- DELETE returns 204 for a missing book. Repeating the request leaves the book absent, so the operation is idempotent.

[API demo](docs/api-demo.md) · [Bonus answers](docs/answers.md)
