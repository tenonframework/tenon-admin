# Tenon Admin

A full-stack administration console built by refactoring the legacy `shiro` project onto [**Tenon Framework**](https://github.com/tenonframework/tenon-framework) (backend) and **shadcn-vue-admin** (frontend). The original `shiro` project is kept untouched.

- **Backend**: `org.tenonframework.admin` on Tenon Framework, Apache Shiro 3, MyBatis, MySQL / H2
- **Frontend**: Vue 3, TypeScript, Vite, Pinia, vue-router, shadcn-vue, vue-i18n

## Features

- **Database-driven RBAC** — users, roles, resources (menus and buttons), and role-resource / user-role mappings.
- **Dynamic navigation & Shiro filter chains** — sidebar menus and URL permission chains are generated from `sys_resources` at login/startup.
- **Permission-aware UI** — action buttons are shown only when the signed-in role grants the matching `permission` key (e.g. `user:add`, `role:delete`), backed by method-level `PermissionGuard` checks on the API.
- **Resource management** — tree table, hierarchical parent selector, 5x5 paginated icon picker, typed status badges.
- **Tree-based role authorization** — assign menus and buttons in a collapsible tree with parent/child cascading and indeterminate states.
- **Bilingual i18n (English by default)** — frontend dictionaries (`en.json` / `zh.json`) plus backend `tenon-web-i18n` messages (`i18n/messages.yml`), including `Accept-Language` / `?lang=` locale resolution and a header language switcher.
- **Dual database profiles** — local MySQL (`tenonadmin`) by default, or zero-setup in-memory H2 (`-Dapp.env=h2`).

## Project Structure

```text
tenon-admin/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/org/tenonframework/admin/
│       │   ├── Main.java                 # Entry point: App.start(Main.class, args)
│       │   ├── common/                   # ApiResponse, BizException, Messages, PermissionGuard, PasswordCodec
│       │   ├── config/                   # SecurityBeans, H2SchemaInitializer
│       │   ├── controller/               # Auth, User, Role, Resource, SystemInfo
│       │   ├── mapper/                   # MyBatis mappers
│       │   ├── model/                    # Entities and VO / form classes
│       │   ├── security/                 # DatabaseRealm, CompatibleCredentialsMatcher
│       │   └── service/                  # AuthService, SysUserService, SysRoleService, SysResourcesService
│       └── resources/
│           ├── config.yml                # App, CORS, i18n, Shiro settings
│           ├── config-{dev,mysql,h2}.yml # Datasource profiles
│           ├── db/schema-{mysql,h2}.sql  # Schema, seed data, and table/column comments
│           └── i18n/messages.yml         # Backend zh_CN / en_US messages
└── frontend/
    ├── package.json
    └── src/
        ├── pages/system/                 # users.vue, roles.vue, resources.vue, info.vue
        ├── composables/use-permission.ts # Reactive permission check
        ├── stores/auth.ts                # Session, permissions, menus
        ├── plugins/i18n/                 # en.json, zh.json
        └── services/api/                 # API client and typed endpoints
```

## Prerequisites

| Tool | Version |
| --- | --- |
| JDK | 17+ |
| Maven | 3.9+ |
| Node.js | >= 22.15 |
| pnpm | >= 10 (project pins `11.28.11`) |
| MySQL | 8.x (optional when using the H2 profile) |

Tenon Framework artifacts (`org.tenonframework:tenon-*:1.0.0-SNAPSHOT`) must be installed in the local Maven repository.

## Quick Start

### 1. Database (MySQL, default)

Create the `tenonadmin` database and import the schema with seed data:

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS tenonadmin DEFAULT CHARACTER SET utf8mb4;"
mysql -u root -p tenonadmin < backend/src/main/resources/db/schema-mysql.sql
```

The default `dev` / `mysql` profile in `backend/src/main/resources/config-dev.yml` connects to `127.0.0.1:3306/tenonadmin` with `root / 12345678`. Change these credentials for your environment (see [Configuration](#configuration)).

> **Zero-setup alternative:** start the backend with `-Dapp.env=h2` to run against an in-memory H2 database initialized once from `db/schema-h2.sql`.

### 2. Backend

```bash
cd backend
mvn clean package -DskipTests
java -jar target/tenon-admin-1.0.0-SNAPSHOT-all.jar
```

The API listens on `http://127.0.0.1:8080` by default. With the H2 profile:

```bash
java -Dapp.env=h2 -jar target/tenon-admin-1.0.0-SNAPSHOT-all.jar
```

### 3. Frontend

```bash
cd frontend
pnpm install
pnpm dev
```

Open the URL printed by Vite (default `http://127.0.0.1:5173`). CORS is preconfigured for ports `5173` and `5174` on `localhost` / `127.0.0.1`.

For local development, `src/constants/app-config.ts` automatically aligns the API hostname with the browser hostname so Shiro's `SameSite=Lax` session cookie (`TENONSESSIONID`) is sent reliably. Do not mix `localhost` and `127.0.0.1` between the browser and `VITE_SERVER_API_URL`.

### Default Accounts

| Username | Password | User Type | Permissions |
| --- | --- | --- | --- |
| `root` | `123456` | `ROOT` | All 18 permissions (role `role:root`) |
| `admin` | `123456` | `ADMIN` | 9 permissions (role `role:admin`) |

Passwords are compatible with both the legacy AES ciphertext from `shiro` and newly generated `$SHA256$salt$hash` values. Change the seeded passwords before any non-local deployment.

## Configuration

Key settings in `backend/src/main/resources/config.yml`:

| Key | Default | Description |
| --- | --- | --- |
| `app.port` | `8080` | HTTP port |
| `app.env` | `dev` | Profile suffix: loads `config-<env>.yml` |
| `web.cors.allowed-origins` | `localhost/127.0.0.1:5173,5174` | Allowed frontend origins |
| `web.i18n.default-locale` | `en-US` | Fallback locale when none is requested |
| `web.i18n.supported-locales` | `zh-CN, en-US` | Supported locales |
| `web.i18n.locale-param` | `lang` | Query parameter override, e.g. `?lang=zh-CN` |
| `web.i18n.locale-header` | `accept-language` | Request header (case-insensitive resolution) |
| `web.security.shiro.session-cookie-name` | `TENONSESSIONID` | Session cookie name |

Frontend environment variables are in `frontend/.env` (template: `frontend/.env.example`):

```dotenv
VITE_SERVER_API_URL=http://127.0.0.1:8080
VITE_SERVER_API_PREFIX=/api
VITE_SERVER_API_TIMEOUT=10000
VITE_SHOW_THEME_CUSTOMIZER=true
```

Default appearance settings are loaded at startup from `frontend/public/appearance.json` (theme, radius, color mode, menu layout, navigation mode, page tabs). Browser-local preferences saved in `localStorage` take precedence over these defaults. Use **Copy JSON** at the bottom of the theme customizer to export the current configuration into `public/appearance.json`. Set `VITE_SHOW_THEME_CUSTOMIZER=false` to hide the customizer button in the header.

## API Overview

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/auth/login` | Authenticate and create a Shiro session |
| `POST` | `/api/auth/logout` | Invalidate the session |
| `GET` | `/api/auth/me` | Return profile, roles, permissions, and menu tree |
| `GET/POST` | `/api/system/users` | List / create users |
| `GET/PUT/DELETE` | `/api/system/users/{id}` | Get / update / delete a user |
| `POST` | `/api/system/users/batch-delete` | Delete multiple users |
| `GET` | `/api/system/users/role-options?userId=` | Roles with selection state for a user |
| `PUT` | `/api/system/users/{id}/roles` | Assign roles to a user |
| `GET/POST` | `/api/system/roles` | List / create roles |
| `GET/PUT/DELETE` | `/api/system/roles/{id}` | Get / update / delete a role |
| `POST` | `/api/system/roles/batch-delete` | Delete multiple roles |
| `GET` | `/api/system/roles/options` | All roles for dropdowns |
| `GET` | `/api/system/roles/resource-options?roleId=` | Resource tree with selection state for a role |
| `PUT` | `/api/system/roles/{id}/resources` | Assign resources to a role |
| `GET/POST` | `/api/system/resources` | List / create resources |
| `GET` | `/api/system/resources/tree` | Resource tree |
| `GET/PUT/DELETE` | `/api/system/resources/{id}` | Get / update / delete a resource |
| `POST` | `/api/system/resources/batch-delete` | Delete multiple resources |
| `GET` | `/api/system/info` | System runtime information |

All `/api/**` endpoints except `/api/auth/login` require an authenticated session. Write operations additionally enforce permission keys via `PermissionGuard` and dynamic Shiro filter chains.

## Permissions & i18n

**Permission keys** are stored in `sys_resources.permission` (for example `user:add`, `user:edit`, `user:delete`, `user:allotRole`, `role:add`, `role:edit`, `role:delete`, `role:allotResource`, `resource:add`, `resource:edit`, `resource:delete`). They drive three layers:

1. **Shiro URL chains** built at startup by `SecurityBeans` from `sys_resources.url` + `permission`.
2. **Method-level checks** via `PermissionGuard.requireAny(...)` in each controller.
3. **Frontend button visibility** via `usePermission()` in `frontend/src/composables/use-permission.ts`, which reads `permissions` from `/api/auth/me`. Wildcards (`*`, `user:*`) and permission lists are supported.

**Language selection:** English is the default on both ends. Switch to Simplified Chinese using the top-right language switcher, `Accept-Language: zh-CN`, or `?lang=zh-CN`. Backend messages live in `backend/src/main/resources/i18n/messages.yml`; frontend dictionaries live in `frontend/src/plugins/i18n/{en,zh}.json`.

## Verification

```bash
# Backend
cd backend && mvn clean package -DskipTests

# Frontend: lint + unit tests + type-check + production build
cd frontend && pnpm run check
```

## Notes

- `frontend/README.md` is the documentation inherited from the upstream `shadcn-vue-admin` template; this root README describes the integrated `tenon-admin` application.
- `backend/src/main/resources/config-dev.yml` and `config-mysql.yml` contain local development database credentials. Move them to environment variables before pushing to a shared repository.

## License

[MIT](./LICENSE) © 2026 tenonframework
