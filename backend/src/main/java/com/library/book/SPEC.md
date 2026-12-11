# Book module SPEC (slice 1)

- Contracts: contracts/openapi.yaml (/api/v1/books), contracts/schema.sql (books table)
- Implemented: POST /api/v1/books (create) and GET /api/v1/books (list) with page/size pagination and q filter (matches title or author, case-insensitive).
- ISBN is unique; duplicate create returns 409 CONFLICT. Validation failure returns 400 INVALID_PARAM.
- All responses use the ApiResponse envelope; error codes are defined in contracts/openapi.yaml.
