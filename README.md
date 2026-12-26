# Photos — Image Management API

**Nightstar Dev by Josue Noukeu — Learn. Build. Automate. Improve.**

A Java learning project exploring multipart image uploads, metadata persistence and binary file downloads through REST endpoints.

## Project status

Early backend prototype. The review branch introduces a standard H2 schema, consistent IDs, size and image header/dimension checks, safe filenames, download headers, and local-only server defaults. Runtime verification is pending. Authentication, per-user access control, complete image decoding/verification and malware scanning are not implemented.

## Technology stack

Java 25, Spring Boot 4.0.3 (declared), Spring Web MVC, Spring Data JDBC, H2, Maven Wrapper, HTML and JavaScript. The database is file-based H2, not PostgreSQL.

## Architecture

```text
Upload page / HTTP client
    -> PhotoController / DownloadController
    -> PhotoService
    -> PhotoRepository
    -> H2 (metadata and binary content)
```

## API in source

| Method | Path | Purpose |
| --- | --- | --- |
| GET | / | Basic status |
| GET | /photos | List metadata |
| GET | /photos/{id} | Retrieve metadata |
| POST | /photos | Upload JPEG or PNG using multipart field data |
| GET | /download/{id} | Download attachment |
| DELETE | /photos/{id} | Delete photo |

## Local development (pending runtime verification)

Prerequisite: JDK 25.

```bash
./mvnw spring-boot:run
```

On Windows use `.\mvnw.cmd spring-boot:run`. Open `http://127.0.0.1:8080/PhotoUpload.html`.

The application initializes a new local H2 database at `~/nightstar-photos`. The previous database is not migrated or deleted; back it up separately if you need its data. The H2 console is disabled by default.

Upload limits: JPEG/PNG, 5 MB per file, up to 25 million pixels. Header/dimension checks are not a guarantee of valid or harmless file contents. Use only non-sensitive test images. The server binds to loopback; do not expose an unauthenticated service externally.

## Roadmap

- Validate database startup and upload/download behavior.
- Add automated REST and persistence tests.
- Add authentication and owner-based access controls.
- Evaluate bounded storage, pagination and object storage before deployment.

## License

No license has been selected yet.
