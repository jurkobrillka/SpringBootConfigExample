# Spring Boot Configuration Sources

## Overview

Legend: **!!Yes!!** marks the one place you would actually set this setting
in practice. A plain `Yes` means it is technically overridable there too,
because Spring's precedence chain lets any downstream source (env var, JVM
property, command-line arg) override an upstream one (`application.yml`,
`application-{profile}.yml`) — but that's an escape hatch for one-off
overrides, not where you'd deliberately configure the value day to day.
See `demo.txt` PHASE 3 in this project for the precedence chain itself.

A rendered, colored version of this table is available as a companion
artifact (ask to have it re-published if the link has gone stale) — plain
Markdown can't render font color reliably across every renderer (GitHub
strips inline `style` attributes), so `!!Yes!!` is the portable stand-in.

| Setting | `application.yml` | `application-{profile}.yml` | Environment Variables | JVM Properties (`-D...`) | Command-line (`--...`) | Notes |
|---|---|---|---|---|---|---|
| `spring.application.name` | **!!Yes!!** | No | No | No | No | Usually constant. |
| `server.port` | **!!Yes!!** | Yes | Yes | Yes | Yes | Baseline default lives here; override per deployment only when needed. |
| `spring.datasource.url` | No | **!!Yes!!** | Yes | Yes | Yes | Different database per environment. |
| `spring.datasource.username` | No | Yes (`${DB_USERNAME}`) | **!!Yes!!** | Yes | Yes | Usually provided externally. |
| `spring.datasource.password` | No | Yes (`${DB_PASSWORD}`) | **!!Yes!!** | Yes | Yes | Never commit real passwords. |
| `spring.jpa.hibernate.ddl-auto` | No | **!!Yes!!** | Yes | Yes | Yes | Often `update` in dev, `validate` in prod. |
| `logging.level.root` | No | **!!Yes!!** | Yes | Yes | Yes | `DEBUG` in dev, `WARN` in prod. |
| External API URL | No | **!!Yes!!** | Yes | Yes | Yes | Sandbox vs production endpoint. |
| API Key | No | Yes (`${API_KEY}`) | **!!Yes!!** | Yes | Yes | Store as a secret. |
| JWT Secret | No | Yes (`${JWT_SECRET}`) | **!!Yes!!** | Yes | Yes | Store as a secret. |
| JWT Expiration | **!!Yes!!** | No | Yes | Yes | Yes | Usually common across environments - set once. |
| Timeouts | **!!Yes!!** | No | Yes | Yes | Yes | Usually common. |
| Retry Count | **!!Yes!!** | No | Yes | Yes | Yes | Usually common. |
| SMTP Host | No | **!!Yes!!** | Yes | Yes | Yes | Depends on environment. |
| Cache Enabled | No | **!!Yes!!** | Yes | Yes | Yes | Often disabled in dev. |
| Swagger/OpenAPI | No | **!!Yes!!** | Yes | Yes | Yes | Usually enabled only in dev/test. |
| H2 Console | No | **!!Yes!!** | No | No | No | Dev only. Verified in this project: Spring Boot 4.1 removed `H2ConsoleAutoConfiguration` entirely, so this key is currently a no-op regardless of where it's set - see `application-dev.yml`. |

## Setting-by-Setting Explanations

This section explains, for each row in the table above, what the setting
actually controls, why it exists, and what it maps to in a real-world
deployment.

### `spring.application.name`

-   **What it sets:** the logical name of the application, used internally
    by Spring Boot (e.g. shown in Actuator's `/info` endpoint) and by
    infrastructure that identifies services by name.
-   **Why we set it:** every service needs a stable identity. If you run
    service discovery (Eureka, Consul), distributed tracing (Zipkin,
    Jaeger), or centralized logging (ELK, Splunk), this name is how those
    tools group and label requests/logs as belonging to *this* service.
-   **Real-world significance:** in a microservices architecture with
    dozens of services, this is literally how you tell them apart on a
    dashboard. Because it identifies "what this service is" rather than
    "how it's configured for an environment," it almost never changes
    between dev/test/prod, so it lives in the shared `application.yml`.

### `server.port`

-   **What it sets:** the TCP port the embedded web server (Tomcat/Netty)
    listens on.
-   **Why we set it:** every HTTP service needs a port. A sane baseline
    (e.g. `8080`) belongs in `application.yml` so the app runs
    out-of-the-box.
-   **Real-world significance:** in practice, the *actual* port used in a
    given environment is frequently decided by the platform, not by you —
    container orchestrators (Kubernetes, ECS) or PaaS platforms (Heroku,
    Cloud Foundry) often inject the port via an environment variable at
    container start. That's why it's overridable everywhere, even though
    a default belongs in the base file.

### `spring.datasource.url`

-   **What it sets:** the JDBC connection string (host, port, database
    name) the app uses to reach its relational database.
-   **Why we set it per profile:** the whole point of dev/test/staging/prod
    environments is that they talk to *different* databases — you never
    want a test run accidentally hitting production data.
-   **Real-world significance:** this is one of the most common causes of
    real incidents when misconfigured (e.g. a test suite pointed at prod).
    Keeping it in `application-{profile}.yml` makes the environment
    boundary explicit and reviewable in source control.

### `spring.datasource.username` / `spring.datasource.password`

-   **What they set:** the credentials used to authenticate to the
    database.
-   **Why we set them via environment variables:** credentials are
    secrets. They must never be committed to source control (a leaked
    credential in git history is a security incident, not just a bug).
    Environment variables are the standard mechanism for injecting secrets
    at runtime without writing them to disk in the repo.
-   **Real-world significance:** in production this is usually wired
    through a secrets manager (AWS Secrets Manager, HashiCorp Vault,
    Kubernetes Secrets) that populates the environment variable when the
    container starts, so the actual password value never appears in any
    config file at all — only the placeholder `${DB_USERNAME}` /
    `${DB_PASSWORD}` does.

### `spring.jpa.hibernate.ddl-auto`

-   **What it sets:** whether Hibernate is allowed to automatically modify
    your database schema to match your Java entities (`create`, `update`,
    `validate`, `none`, etc.).
-   **Why it differs per environment:** in development you want fast
    iteration, so `update` lets Hibernate auto-adjust tables as you change
    entity classes. In production you never want an application to
    silently alter your schema — schema changes should go through
    reviewed migrations (Flyway/Liquibase). `validate` makes Hibernate
    check the schema matches but refuse to change it.
-   **Real-world significance:** using `create` or `update` in production
    is a well-known way to lose data (e.g. a dropped/renamed column
    wiping a table). This setting is a direct guardrail against that.

### `logging.level.root`

-   **What it sets:** the default verbosity of the application's log
    output (`TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`).
-   **Why it differs per environment:** `DEBUG` in development gives you
    the detail needed to troubleshoot while coding. In production,
    `DEBUG`-level logging is both a performance cost (huge log volume)
    and a potential information-leak risk (verbose logs can expose
    internal details), so it's dialed back to `WARN` or `INFO`.
-   **Real-world significance:** log volume directly affects your logging
    infrastructure bill (e.g. CloudWatch, Datadog, ELK ingestion costs)
    and how easy it is to find the signal you actually need during an
    incident.

### External API URL

-   **What it sets:** the base URL of a third-party or internal service
    this application calls (e.g. a payment gateway, a mail provider).
-   **Why it differs per environment:** most external providers offer a
    sandbox/test endpoint and a production endpoint. You want your dev
    and test environments hitting the sandbox so you don't, for example,
    trigger a real payment or send a real email while testing.
-   **Real-world significance:** pointing dev/test at the wrong (real)
    endpoint is a classic source of embarrassing incidents (test orders
    processed as real charges, test emails sent to real customers).

### API Key

-   **What it sets:** the credential your application presents to an
    external service to authenticate its requests.
-   **Why via environment variable:** same reasoning as database
    credentials — it's a secret, and secrets don't belong in source
    control.
-   **Real-world significance:** a leaked API key can let anyone rack up
    usage/cost on your account, or access data through that third-party
    service on your behalf. This is one of the most common real-world
    causes of cloud/API bills spiraling out of control after a public
    GitHub leak.

### JWT Secret

-   **What it sets:** the cryptographic key used to sign and verify JSON
    Web Tokens issued by the application (used for authentication).
-   **Why via environment variable:** if this secret leaks, anyone can
    forge a valid authentication token and impersonate any user — it is
    arguably the single most sensitive value in the whole configuration.
-   **Real-world significance:** this is the key that underpins your
    entire authentication system's trust. It must be unique per
    environment (so a leaked dev secret doesn't compromise prod) and
    rotated if ever exposed.

### JWT Expiration

-   **What it sets:** how long an issued JWT remains valid before the
    client must re-authenticate or refresh it.
-   **Why it's usually constant across environments:** this is a business
    rule ("sessions last 15 minutes" / "access tokens last 1 hour"), not
    an environment concern — it's the same policy in dev, test, and prod,
    so it lives in the shared `application.yml`.
-   **Real-world significance:** this is a security/UX trade-off. Shorter
    expiration reduces the damage window if a token is stolen, but forces
    more frequent logins/refreshes.

### Timeouts

-   **What it sets:** how long the application waits (e.g. for an HTTP
    call, a database query) before giving up and raising an error.
-   **Why it's usually constant:** timeout policy is typically a design
    decision about acceptable latency, not something that should vary by
    environment.
-   **Real-world significance:** timeouts that are too long make your app
    hang and pile up resources (threads/connections) when a downstream
    service is slow, which can cascade into an outage. Timeouts that are
    too short cause spurious failures under normal load. Getting this
    right is central to resilience engineering.

### Retry Count

-   **What it sets:** how many times the application retries a failed
    operation (e.g. a flaky network call) before giving up.
-   **Why it's usually constant:** like timeouts, this is a resilience
    policy decision, independent of environment.
-   **Real-world significance:** retries help absorb transient failures
    (a brief network blip), but too many retries against a struggling
    downstream service can make an outage worse (a "retry storm") — this
    is why retry counts are usually paired with backoff strategies in
    production systems.

### SMTP Host

-   **What it sets:** the mail server the application uses to send email.
-   **Why it differs per environment:** dev/test environments typically
    point at a fake or local mail catcher (e.g. Mailhog, Mailtrap) so no
    real emails are sent while testing; production points at a real SMTP
    provider (SendGrid, SES, etc.).
-   **Real-world significance:** same category of risk as the external
    API URL — pointing a test run at the real SMTP server can spam real
    users with test emails.

### Cache Enabled

-   **What it sets:** whether application-level caching (e.g. Spring
    Cache backed by Redis/Caffeine) is turned on.
-   **Why it differs per environment:** caching is often disabled in dev
    so that code changes and data changes are immediately visible without
    a stale cache hiding them, which would slow down debugging.
-   **Real-world significance:** caching is a major lever for production
    performance and cost (fewer database hits), but it introduces its own
    class of bugs (stale data) that are easier to reason about with
    caching off while developing.

### Swagger/OpenAPI

-   **What it sets:** whether the interactive API documentation UI
    (`/swagger-ui`) and the underlying OpenAPI spec endpoint are exposed.
-   **Why it differs per environment:** Swagger UI is extremely useful for
    developers and testers exploring the API, but in production it can
    expose your entire API surface (including internal/undocumented
    endpoints) to anyone who finds the URL, which is an unnecessary
    attack-surface increase.
-   **Real-world significance:** leaving Swagger enabled in production is
    a common finding in security audits/pentests — it's low severity on
    its own but makes reconnaissance trivially easy for an attacker.

### H2 Console

-   **What it sets:** whether the H2 database's built-in web-based SQL
    console is exposed (normally at `/h2-console`).
-   **Why it's dev only:** it gives direct, unauthenticated (by default)
    SQL access to the database from a browser — useful for quickly
    inspecting an in-memory dev database, catastrophic if exposed in
    production.
-   **Real-world significance in this project:** as noted in the table,
    Spring Boot 4.1 removed `H2ConsoleAutoConfiguration` entirely, so this
    setting is currently a no-op in this codebase regardless of where you
    set it — see `application-dev.yml`. It's kept in the table because the
    *pattern* (dev-only debug tooling should never reach prod) is still
    the important lesson, even though the specific mechanism no longer
    applies here.

## Configuration Flow

``` mermaid
flowchart TD
    A[application.yml] --> B[application-{profile}.yml]
    B --> C[Environment Variables]
    C --> D[JVM Properties -D...]
    D --> E[Command-line Arguments --...]
    E --> F[Final Configuration]
```

## When to use each source

### application.yml

Use for configuration that:

-   is shared across all environments
-   is not secret
-   rarely changes

Typical examples:

-   application name
-   default port
-   timeout values
-   retry counts
-   common application settings

### application-{profile}.yml

Use for configuration that differs between environments.

Typical examples:

-   database URL
-   logging level
-   sandbox vs production API URLs
-   cache settings
-   Swagger enable/disable

### Environment Variables

Use for:

-   passwords
-   API keys
-   JWT secrets
-   cloud credentials
-   any other sensitive values

These should not be committed to source control.

### JVM Properties

Used mainly for:

-   CI/CD pipelines
-   automated tests
-   temporary overrides

Example:

``` text
-Dserver.port=9090
```


### Command-line Arguments

Highest priority.

Used for one-time overrides when starting the application.

Example:

``` text
--server.port=9090
```

### External Configuration / Secrets Service (Vault, Config Server, Secrets Manager)

This is the piece missing from the table above: plain environment
variables are *where* a secret ends up inside the running process, but
in a real production setup something has to **populate** that
environment variable securely in the first place — and that something
is usually a dedicated external config/secrets service, not a value
typed into a deployment YAML.

Common examples:

-   **HashiCorp Vault** — the most common vendor-neutral choice; Spring
    integrates via `spring-cloud-vault-config`.
-   **AWS Secrets Manager** / **Parameter Store** — native AWS option,
    often paired with IAM roles for access control.
-   **Azure Key Vault** — native Azure option, integrates via
    `spring-cloud-azure-starter-keyvault-secrets`.
-   **GCP Secret Manager** — the GCP equivalent.
-   **Spring Cloud Config Server** — a self-hosted alternative for
    centralizing non-secret *and* secret config across many
    microservices, backed by a Git repo or a vault-like store.
-   **Kubernetes Secrets** — the cluster-native option; typically still
    surfaced to the app as env vars or mounted files, but sourced from
    an encrypted store rather than a plain manifest value.

**What it sets:** the same kinds of values as the "Environment
Variables" row above (DB passwords, API keys, JWT secrets) — but
sourced from a system built specifically for secret storage rather than
however the deployment pipeline happens to set env vars.

**Why it's a separate thing from "just use env vars":**

-   **Centralized rotation.** Change a secret once in Vault/Key Vault
    and every consuming service can pick it up (some integrations even
    support refreshing at runtime without a restart) instead of
    redeploying every service that hardcodes the old value in its env.
-   **Audit trail.** Who read which secret and when is logged —
    plain environment variables give you no such record.
-   **Fine-grained access control.** Each service/identity can be
    scoped to only the secrets it needs, instead of every process on a
    host being able to read the full environment.
-   **Reduced exposure surface.** A plain env var is visible to
    anything that can read the process (`docker inspect`,
    `/proc/<pid>/environ`, a misconfigured CI log dump). A secrets
    service narrows who/what can ever see the plaintext value.

**Real-world significance:** this is what your senior colleague flagged
as missing — for a hobby/demo project, "secret lives in an environment
variable" is a perfectly fine stopping point. In a real production
system, *how that env var got populated* matters just as much, and the
answer should be "fetched from Vault/Key Vault/Secrets Manager at
deploy or boot time," not "pasted into a `.env` file or a Kubernetes
manifest by hand."

**Where it fits in the precedence chain:** it isn't really a seventh
rung on the same ladder — it's usually the *source* that feeds the
"Environment Variables" rung (or, with the Spring Cloud Config /
Vault client, its own early-bootstrap `PropertySource` that Spring
loads before `application.yml` is even fully resolved). Conceptually:
secrets service → environment variable / bootstrap property → rest of
the precedence chain as already described above.

### Worked Example: Wiring Azure Key Vault into This Project

This walks through what it would actually take to plug Azure Key Vault
in front of `application-prod.yml` (`src/main/resources/application-prod.yml`
in this repo), replacing "someone set `DB_PASSWORD` as a plain OS env
var" with "the app pulls it from Key Vault at startup using its
identity, no credential stored anywhere."

#### 1. The flow

``` mermaid
flowchart TD
    subgraph Azure["Azure"]
        MI["Managed Identity\n(assigned to the App Service / AKS pod)"]
        AAD["Azure AD"]
        KV["Azure Key Vault\nDB-USERNAME, DB-PASSWORD, PAYMENT-API-URL"]
    end
    subgraph App["Spring Boot app (prod)"]
        Boot["Startup: spring.config.import=\naz-keyvault://my-project-kv.vault.azure.net/"]
        Env["Spring Environment\n(Key Vault PropertySource)"]
        Yml["application-prod.yml\nusername: ${DB_USERNAME}\npassword: ${DB_PASSWORD}"]
        Bean["DataSource bean\n(fully resolved values)"]
    end

    Boot -- "1. request token, no secret in code" --> MI
    MI -- "2. issue access token" --> AAD
    AAD -- "3. token" --> Boot
    Boot -- "4. fetch secrets with token" --> KV
    KV -- "5. secret values" --> Env
    Env -- "6. resolves placeholders" --> Yml
    Yml --> Bean
```

The key point: no password, connection string, or service-principal
secret is stored *anywhere* — not in the YAML, not in an env var, not
in a Docker image. The app authenticates to Azure AD using an identity
Azure itself vouches for (the compute resource's Managed Identity), and
only then is it handed a short-lived token it can use to read secrets.

#### 2. Add the dependency (`pom.xml`)

``` xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.azure.spring</groupId>
            <artifactId>spring-cloud-azure-dependencies</artifactId>
            <!-- pick the release compatible with this project's
                 spring-boot-starter-parent version (4.1.0) - check the
                 Spring Cloud Azure compatibility table before pinning -->
            <version>${spring-cloud-azure.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>com.azure.spring</groupId>
        <artifactId>spring-cloud-azure-starter-keyvault-secrets</artifactId>
    </dependency>
</dependencies>
```

#### 3. Point the prod profile at the vault

Spring Boot's `spring.config.import` mechanism (the same one used for
`import: application-{profile}.yml` style composition) can pull in an
entire vault as a config source:

``` yaml
# application-prod.yml
spring:
  config:
    import: "az-keyvault://my-project-kv.vault.azure.net/"
```

Nothing else in `application-prod.yml` changes — `username: ${DB_USERNAME}`
and `password: ${DB_PASSWORD}` stay exactly as they are today (see the
file's current content). Azure Key Vault secret names can't contain
underscores, so the secrets in the vault are named `DB-USERNAME` and
`DB-PASSWORD`; Spring's relaxed-binding rules map dash-separated Key
Vault names onto the underscore-style placeholders already used in the
YAML, so the existing `${DB_USERNAME}` / `${DB_PASSWORD}` placeholders
resolve without being rewritten.

#### 4. Grant the app access — no code, no secret

``` text
# one-time infra setup, not application code:
az keyvault set-policy \
  --name my-project-kv \
  --object-id <managed-identity-object-id> \
  --secret-permissions get list
```

(or, with Azure RBAC-mode vaults, assign the **Key Vault Secrets User**
role to the app's Managed Identity.) This is the entire "credential":
an Azure-level trust relationship between the compute resource and the
vault, not anything the application carries.

#### 5. Leave `dev` alone

This is the part that's easy to over-engineer: **don't** wire Key Vault
into `application-dev.yml`. Local development keeps using the
already-documented `${DB_USERNAME}` / plain OS env var path (or a
`.env` file, per the earlier explanation) — Key Vault earns its keep in
shared/production environments where rotation, audit, and access
control actually matter. `DefaultAzureCredential` (the credential chain
`spring-cloud-azure-starter-keyvault-secrets` uses under the hood) does
support falling back to `az login`-based auth for local dev against a
*dev* vault, but for a project this size that's usually not worth the
extra setup - profile-scoped env vars are enough.

#### 6. Verify secrets aren't leaking

If Actuator's `/actuator/env` endpoint is exposed, confirm
`DB-PASSWORD` / `DB_PASSWORD` shows up **sanitized** (`******`), the
same way `${DB_PASSWORD}` already does today - Spring's built-in
`Sanitizer` matches on key name patterns (`password`, `secret`, `key`,
`token`, ...) regardless of which `PropertySource` the value came from,
so this doesn't need extra configuration, just verification.

## Rule of Thumb

-   `application.yml` → shared configuration.
-   `application-{profile}.yml` → environment-specific differences.
-   Environment variables → secrets, *for simple setups*.
-   External config/secrets service (Vault, Key Vault, Secrets
    Manager, Config Server) → where those secrets should actually come
    from in a real production system — centralized, rotatable,
    audited.
-   JVM properties → temporary or build-time overrides.
-   Command-line arguments → one-time overrides with the highest
    precedence.
