# MinIO

Local MinIO runs from `infra/docker-compose.yml`.

Default development values:

- API: `http://localhost:9000`
- Console: `http://localhost:9001`
- Root user: `minioadmin`

Override with `VEZONE_MINIO_ROOT_USER`, `VEZONE_MINIO_ROOT_PASSWORD`,
`VEZONE_MINIO_API_PORT`, and `VEZONE_MINIO_CONSOLE_PORT`.
