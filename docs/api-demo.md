# API demo

I ran these in order with an empty catalog.

```console
$ curl -sS -w '\nHTTP %{http_code}\n' -X GET http://localhost:9001/books
[]
HTTP 200
```

```console
$ curl -sS -w '\nHTTP %{http_code}\n' -X GET http://localhost:9001/books/0306406152
The book with ISBN 0306406152 was not found.
HTTP 404
```

```console
$ curl -sS -w '\nHTTP %{http_code}\n' -X POST http://localhost:9001/books -H 'Content-Type: application/json' -d '{"isbn":"0306406152","title":"Northern Lights","author":"Lee Kim","price":9.9}'
{"isbn":"0306406152","title":"Northern Lights","author":"Lee Kim","price":9.9}
HTTP 201
```

```console
$ curl -sS -w '\nHTTP %{http_code}\n' -X POST http://localhost:9001/books -H 'Content-Type: application/json' -d '{"isbn":"0306406152","title":"Northern Lights","author":"Lee Kim","price":9.9}'
A book with ISBN 0306406152 already exists.
HTTP 422
```

```console
$ curl -sS -w '\nHTTP %{http_code}\n' -X POST http://localhost:9001/books -H 'Content-Type: application/json' -d '{"isbn":"0306406152","title":"","author":"Lee Kim","price":9.9}'
{"title":"The book title must be defined."}
HTTP 400
```

```console
$ curl -sS -w '\nHTTP %{http_code}\n' -X GET http://localhost:9001/books/0306406152
{"isbn":"0306406152","title":"Northern Lights","author":"Lee Kim","price":9.9}
HTTP 200
```

```console
$ curl -sS -w '\nHTTP %{http_code}\n' -X GET http://localhost:9001/books
[{"isbn":"0306406152","title":"Northern Lights","author":"Lee Kim","price":9.9}]
HTTP 200
```

```console
$ curl -sS -w '\nHTTP %{http_code}\n' -X PUT http://localhost:9001/books/0306406152 -H 'Content-Type: application/json' -d '{"isbn":"0306406152","title":"Northern Lights","author":"Lee Kim","price":12}'
{"isbn":"0306406152","title":"Northern Lights","author":"Lee Kim","price":12.0}
HTTP 200
```

```console
$ curl -sS -w '\nHTTP %{http_code}\n' -X DELETE http://localhost:9001/books/0306406152
HTTP 204
```

```console
$ curl -sS -w '\nHTTP %{http_code}\n' -X PUT http://localhost:9001/books/0306406152 -H 'Content-Type: application/json' -d '{"isbn":"0306406152","title":"Northern Lights","author":"Lee Kim","price":9.9}'
{"isbn":"0306406152","title":"Northern Lights","author":"Lee Kim","price":9.9}
HTTP 201
```
