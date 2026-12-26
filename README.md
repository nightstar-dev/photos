# Photos — Image Management API

**Nightstar Dev by Josue Noukeu — Learn. Build. Automate. Improve.**

Local learning project exploring REST uploads, controlled downloads, bounded metadata listing and binary persistence.

## Status

Review branch: JPEG/PNG structural and full decoding checks, size limits, owner-specific tokens and resource access checks, secure attachment headers, local UI, H2 schema and CI tests are implemented in source. The earlier integration test passed in GitHub Actions. Expanded corruption and browser smoke checks require a fresh CI run.

Java 25, Spring Boot 4.0.3 (declared), Spring Data JDBC, H2, Maven Wrapper, HTML and JavaScript.

```mermaid
flowchart LR
    UI[Local upload and library] -->|owner token| F[Token filter]
    F --> C[REST controllers]
    C --> S[Photo service]
    S --> R[Owner-scoped JDBC repository]
    R --> DB[(H2 metadata and BLOB)]
```

## Local setup

Set PHOTO_TOKENS in the application process environment as a comma-separated mapping of owner to random URL-safe tokens, e.g. `alice:<random-token>,bob:<different-random-token>` (replace placeholders; each token 32–128 characters). Never commit or share tokens. Reuse an owner name only for the same person; rotating its token preserves owner mapping.

```bash
./mvnw spring-boot:run
```

Windows: use `.\mvnw.cmd spring-boot:run`. Open http://127.0.0.1:8080/PhotoUpload.html. Enter an owner token, upload a non-sensitive test image, refresh the list, download or delete it. No browser storage of tokens. A new local H2 file `~/nightstar-photos-v2` is used to avoid silently migrating existing photos. Earlier files remain untouched.

## API

All photo routes require X-Nightstar-Token: GET /photos (newest 50 metadata only), GET /photos/{id}, POST /photos (multipart data), GET /download/{id}, DELETE /photos/{id}. Unknown owner resources return 404. Uploads are limited to JPEG/PNG, 5 MB, 25 million pixels. Health and upload HTML are accessible without a token on localhost.

## Tests

`./mvnw verify` runs owner isolation, validation, upload/download/delete HTTP checks using an isolated in-memory H2 database and test-only tokens. GitHub Actions defines a Java 25 verification job. CI also exercises corrupt and oversized images and launches a local browser upload/download/delete smoke test. Check live job output before claiming passing integration tests.

## Storage and security

Small bounded files remain in H2 BLOBs; listing queries exclude bytes and cap results. Before external deployment add production identity, rate limits, malware scanning and further decoder resource isolation, storage quotas, streaming/object storage, backups, TLS and operational monitoring. This local token model is not a production authentication system.

No license selected.
