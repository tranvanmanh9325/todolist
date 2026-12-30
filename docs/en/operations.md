# Operations

## Tests
```bash
docker compose --profile test run --rm --build backend-test   # integration tests on real PostgreSQL
docker compose --profile test run --rm --build web-test       # lint, types, unit tests, build
docker compose --profile ios run --rm ios-test                # Swift core
docker compose --profile android run --rm --build android-build
docker compose --profile test down                            # stop the test database
```

## CI/CD (`.github`)
| Workflow | Trigger | Does |
|---|---|---|
| `ci.yml` | pull request, main | backend and web tests, stack smoke test, image scan, Android build, iOS build |
| `codeql.yml` | pull request, main, weekly | static analysis |
| `release.yml` | tag `v*.*.*` | multi-arch images to GHCR, GitHub release with the debug APK |

## Release
```bash
git tag v1.0.0
git push origin v1.0.0
```

## Production
On a server whose DNS name points to it, with ports 80 and 443 open, create `.env` with `TAG`, `DOMAIN`, `DB_PASSWORD`, `JWT_SECRET`, `MAIL_HOST`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`:
```bash
docker compose -f compose.prod.yaml up -d
```
Caddy obtains the TLS certificate. If the GHCR packages are private, run `docker login ghcr.io` first. Health: `/actuator/health` inside the network, `/healthz` on the gateway.

## Backup and restore
```bash
docker compose -f compose.prod.yaml --profile backup run --rm backup
docker compose -f compose.prod.yaml exec -T db pg_restore -U todolist -d todolist --clean < backups/FILE.dump
```
Copy backups off the server and rehearse a restore.
