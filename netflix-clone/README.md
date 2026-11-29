# Netflix Clone

A responsive, Netflix-inspired web application built with **Java Servlets, JDBC and MySQL**, with a plain HTML/CSS/JavaScript frontend. Deployed on Apache Tomcat.

## Features
- User registration and login with salted SHA-256 password hashing
- Session-based authentication, with a servlet filter protecting API routes
- Browse movies grouped by genre, filter by genre, search by title
- "My List": add and remove titles (create / read / delete with JDBC)
- Responsive layout for desktop and mobile

## Tech Stack
| Layer | Technology |
|-------|-----------|
| Frontend | HTML, CSS, JavaScript (fetch API) |
| Backend | Java 11, Servlets (Servlet 4.0), Filters |
| Data access | JDBC, `PreparedStatement`, DAO pattern |
| Database | MySQL 8 |
| Build / deploy | Maven, Apache Tomcat 9 |

## Architecture
```
Browser (HTML/CSS/JS)
   │  fetch() JSON over HTTP
   ▼
Servlets (servlet/)  ← AuthFilter checks the session
   ▼
DAO layer (dao/)     ← all SQL lives here, using PreparedStatement
   ▼
MySQL (users, movies, watchlist)
```
```
src/main/java/com/netflixclone/
├── model/    User, Movie
├── dao/      UserDAO, MovieDAO, WatchlistDAO
├── servlet/  RegisterServlet, LoginServlet, SessionServlet, MoviesServlet, WatchlistServlet, AuthFilter
└── util/     DBConnection, PasswordUtil, JsonUtil
src/main/webapp/   HTML pages, css/, js/
database/schema.sql
```

## API
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/register` | Create account (`name`, `email`, `password`) |
| POST | `/api/login` | Log in (`email`, `password`) |
| GET | `/api/me` | Current user |
| POST | `/api/logout` | End session |
| GET | `/api/movies?genre=&q=` | List/search movies (login required) |
| GET / POST / DELETE | `/api/watchlist` | Read / add / remove (`movieId`) |

## Run Locally
**Prerequisites:** JDK 11+, Maven, MySQL 8, Tomcat 9 (not Tomcat 10+, which uses `jakarta.*`).

1. Create the database:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
2. Set DB credentials (defaults: `root` / `root` on `localhost:3306`):
   ```bash
   export DB_USER=root
   export DB_PASS=your_password
   ```
   Optionally set `DB_URL` too.
3. Build:
   ```bash
   mvn clean package
   ```
4. Copy `target/netflix-clone.war` into Tomcat's `webapps/` folder and start Tomcat.
5. Open `http://localhost:8080/netflix-clone/`.

## Notes
Titles in the sample data are fictional. Posters are generated gradients; set `poster_url` on a movie row to use your own image.
