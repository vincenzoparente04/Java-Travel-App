# SealY Travel 🦭✈️

A JavaFX desktop app that brings shopping, social networking and trip organizing together in one place:

- 🛒 **Store** — browse travel packages, add them to a cart and book them (providers create and sell their own products)
- 📒 **Diary** — write travel diaries, shown as cards
- 📅 **Calendar** — plan trips and events in a month view
- 💸 **Expenses** — track travel spending per category with a monthly budget bar
- 👥 **Social** — a feed with posts and likes, plus follow/unfollow and people search
- 💬 **Messages** — 1-to-1 chat with message bubbles, timestamps and live polling
- ⚙️ **Settings** — editable profile, password change, persistent light/dark theme

## Tech stack

| Layer | Technology |
|---|---|
| UI | JavaFX 22 + FXML, central `theme.css` (light/dark via looked-up colors), Ikonli icons |
| Architecture | Controller → Service → DAO, hand-wired composition root (`AppContext`), constructor injection |
| Persistence | PostgreSQL via plain JDBC, HikariCP connection pool |
| Security | bcrypt password hashing (legacy plaintext rows upgraded on first login) |
| Logging | SLF4J + Logback (console + rolling file in `logs/`) |
| Tests | JUnit 5 + Mockito unit tests; tagged integration tests against the docker Postgres |

## Getting started

Requirements: **Java 21**, **Docker** (for the local database).

```bash
# 1. Start the local database (schema + seed data auto-applied from db/init.sql)
docker compose up -d

# 2. Configure the DB connection
cp config.example.properties config.properties   # defaults already match docker compose

# 3. Run the app
./mvnw javafx:run
```

Seed users: `test / 1234` (customer), `Bob / 1234` (customer), `Alice / 1234` (provider).

### Configuration

Database credentials are resolved in this order — they are never committed to source control:

1. Environment variables `DB_URL`, `DB_USER`, `DB_PASSWORD`
2. `config.properties` in the working directory (gitignored)
3. `~/.sealytravel/config.properties`

## Architecture

```
sealytravel/            Main, App (Application), AppContext (composition root), Session
├── domain/             User, Product, Booking, Diary, Schedule, Expense, Post, Message, …
├── services/           UserService, BookingService, ExpenseService, FeedService, ChatService, …
├── persistance/dao/    one DAO interface + Postgres implementation per aggregate
└── ui/                 FXML controllers, Navigator (routing), Async (off-FX-thread DB calls),
                        Alerts, ThemeManager
```

- **`AppContext`** wires the pooled `DataSource` → DAOs → services once at startup and hands
  controllers their dependencies through the `FXMLLoader` controller factory — no singletons,
  everything unit-testable.
- **`Navigator`** owns all FXML loading: swapping pages into the home content area, opening
  modals, and switching the login/home scenes.
- **`Async`** runs every DB call on a background executor and returns results on the FX thread.
- DAOs use try-with-resources everywhere, log via SLF4J and throw `DataAccessException`;
  checkout inserts the whole cart in a single transaction.

## Tests

```bash
./mvnw test                                                          # unit tests (mocked DAOs)
./mvnw test -Dsurefire.groups=integration -Dsurefire.excludedGroups= # DAO integration tests (needs docker compose up)
```

## Security notes

- Passwords are stored as bcrypt hashes; rows created before the hashing change are upgraded
  transparently on the user's first successful login. Accounts that never log in keep their
  legacy value until they do.
- An earlier revision of this repository contained hardcoded cloud database credentials. That
  credential is still visible in the git history and **must be considered compromised** — it has
  to be rotated in the database console before this repository is shared.

## Diagrams

Original PlantUML design diagrams live in [docs/diagrams](docs/diagrams).
