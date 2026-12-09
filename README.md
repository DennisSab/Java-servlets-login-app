# Volunteer Firefighter Registration Portal (Java Servlets)

A web app for registering **citizens and volunteer firefighters**, built with **Java Servlets**, **MySQL** and plain **HTML/CSS/JavaScript**. Users can register, log in, see and edit their profile, and log out. It was built for the *Web Programming* course (HY-359) at the University of Crete.

## Features

- **Two account types:** citizen or volunteer firefighter. Volunteers fill in extra fields (type, height, weight) and accept extra terms.
- **Registration with checks:** password strength and match checks in the browser, and a duplicate check on username, email and phone on the server.
- **Address geocoding:** the address is turned into latitude and longitude through a server-side proxy to a geocoding API, so the API key never reaches the browser.
- **Sessions:** login creates an `HttpSession` with a 30-minute timeout. Profile pages only work with an active session.
- **Profile:** view and update personal details through JSON endpoints called with `fetch`.

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java, Servlet API 4.0, JDBC with prepared statements |
| Database | MySQL 8 (`users` and `volunteers` tables) |
| Frontend | HTML, CSS, JavaScript (`fetch`, `XMLHttpRequest`) |
| Build | Maven, packaged as a `.war` |
| Server | Apache Tomcat 9 |

## API

| Method | Path | What it does |
|---|---|---|
| `POST` | `/register` | Create a citizen or volunteer account (JSON body) |
| `POST` | `/login` | Check credentials and start a session |
| `GET` | `/getUserDetails` | Return the logged-in user's details as JSON |
| `POST` | `/updateUserDetails` | Update the logged-in user's details |
| `POST` | `/logout` | End the session |
| `GET` | `/geocode?q=` | Geocode an address (proxy to RapidAPI, key read from `RAPIDAPI_KEY`) |

## Run it locally

1. Install JDK 11+, Maven, MySQL 8 and Tomcat 9.
2. Create a MySQL database named `hy359_2024` with `users` and `volunteers` tables, and set your connection details in [`DBConnection.java`](src/main/java/com/example/DBConnection.java).
3. Set your RapidAPI key as an environment variable for Tomcat: `export RAPIDAPI_KEY=...`
4. Build and deploy:

```bash
mvn clean package
cp target/example.war $CATALINA_HOME/webapps/
```

5. Open `http://localhost:8080/example/`.

## What I would improve

This was a course project. In a production version I would:

- Hash passwords with BCrypt instead of storing them as plain text.
- Read the database credentials from environment variables too.
- Add a schema file (or Flyway migrations), unit tests and a CI pipeline.
- Package it as a Docker image with MySQL in Docker Compose.
