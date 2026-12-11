# 🎬 Movie Streaming Platform

A Java-based Movie Streaming Platform built using **Object-Oriented Programming (OOP), Java Collections, Lambda Expressions, Stream API, MySQL, and JDBC**.

The project simulates the core backend operations of a movie streaming platform, including user management, movie catalog management, reviews, watchlists, watch history, subscription plans, and transactional multi-step workflows.

---

## ✨ Features

### 👤 User Management
- Register and manage users with strict input validation.
- Retrieve users by ID, username, or email.
- Manage account statuses: `ACTIVE`, `SUSPENDED`, and `CLOSED`.
- Manage user roles (`USER` and `ADMIN`) and promote active users to administrators.
- Filter and sort users by status and username.

### 🎥 Movie Management
- Add, update, retrieve, search, and delete movies.
- Manage movie availability (`AVAILABLE` and `UNAVAILABLE`).
- Search movies by title.
- Filter and sort movies by title, release year, and duration.
- Identify long movies (`>= 150` minutes) and format runtime durations.

### 🏷️ Genre Management
- Create, update, retrieve, and delete movie genres.
- Assign single or multiple genres to movies.
- Atomically replace all genres assigned to a movie.
- Retrieve movies by genre and genres by movie.

### ⭐ Review Management
- Add, update, and delete user reviews (restricted to active users and available movies).
- Prevent duplicate reviews by the same user for the same movie.
- Validate ratings (`1` to `10`) and calculate average movie ratings.
- Filter positive/negative reviews and sort reviews by rating.

### 📋 Watchlist Management
- Add movies to active users' watchlists while preventing duplicates.
- Check whether a specific movie exists in a user's watchlist.
- Retrieve and remove watchlist entries by user/movie or entry ID.

### ⏱️ Watch History
- Track users' movie-watching progress in seconds.
- Update watch progress and mark movies as completed.
- Retrieve completed and incomplete movies per user.
- Sort watch history by progress and clear user watch history.

### 💳 Subscription Management
- Create, update, activate/deactivate, and delete subscription plans with configurable pricing, duration, and device limits.
- Subscribe active users to active plans while preventing overlapping active subscriptions.
- Manage subscription statuses: `ACTIVE`, `EXPIRED`, and `CANCELLED`.
- Track remaining subscription days and retrieve expired subscriptions.

### 🔄 Transactional Workflows
- **Movie Catalog Workflow:** Register a new movie and assign multiple genres in a single atomic transaction.
- **Movie Genre Workflow:** Assign or replace movie genres atomically with automatic rollback on failure.
- **User Streaming Workflow:** Verify active user subscription, initialize watch history, and automatically remove the movie from the user's watchlist upon starting a stream.

### 📊 Reports
- **User Report:** Total users, counts by account status (`ACTIVE`, `SUSPENDED`, `CLOSED`), administrator count, and sorted user lists.
- **Movie Report:** Total movies, available vs. unavailable counts, average duration, and duration-based filtering.
- **Review Report:** Total reviews, positive/negative counts, overall and per-movie average ratings, and sorted reviews.
- **Watch Activity Report:** Total watch records, completed vs. incomplete counts, completion rate percentage, total watched seconds per user, and recently watched lists.
- **Subscription Report:** Total subscriptions, counts by status, total and active subscriptions grouped by plan, and date-sorted records.

---

## 🧱 Project Architecture

The project follows a layered architecture to separate responsibilities, isolate database logic, and keep business rules clean and maintainable.

| Package | Responsibility |
|---|---|
| `application` | Application entry point and end-to-end execution demo |
| `config` | Database connection setup and external property loading |
| `model` | Encapsulated domain entities, validation rules, and enums |
| `dao` | Data Access Objects executing parameterized JDBC queries |
| `service` | Single-entity business rules, validations, and service transactions |
| `workflow` | Multi-service coordination and atomic cross-table transactions |
| `report` | Analytical summaries and aggregated statistics |

### 📁 Project Structure

```text
MovieStreamingPlatform/
│
├── MovieStreamingDB/
│   ├── database_setup.sql
│   ├── tables.sql
│   ├── basic_queries.sql
│   └── indexes.sql
│
├── src/
│   ├── config/
│   │   └── database.properties.example
│   │
│   └── com/
│       └── moviestreaming/
│           ├── application/
│           │   └── Main.java
│           │
│           ├── config/
│           │   └── DatabaseConnection.java
│           │
│           ├── model/
│           │   ├── enums/
│           │   │   ├── MovieStatus.java
│           │   │   ├── SubscriptionStatus.java
│           │   │   ├── UserRole.java
│           │   │   └── UserStatus.java
│           │   ├── Genre.java
│           │   ├── Movie.java
│           │   ├── MovieGenre.java
│           │   ├── Review.java
│           │   ├── SubscriptionPlan.java
│           │   ├── User.java
│           │   ├── UserSubscription.java
│           │   ├── WatchHistory.java
│           │   └── Watchlist.java
│           │
│           ├── dao/
│           │   ├── GenreDAO.java
│           │   ├── MovieDAO.java
│           │   ├── MovieGenreDAO.java
│           │   ├── ReviewDAO.java
│           │   ├── SubscriptionPlanDAO.java
│           │   ├── UserDAO.java
│           │   ├── UserSubscriptionDAO.java
│           │   ├── WatchHistoryDAO.java
│           │   └── WatchlistDAO.java
│           │
│           ├── service/
│           │   ├── GenreService.java
│           │   ├── MovieGenreService.java
│           │   ├── MovieService.java
│           │   ├── ReviewService.java
│           │   ├── SubscriptionPlanService.java
│           │   ├── UserService.java
│           │   ├── UserSubscriptionService.java
│           │   ├── WatchHistoryService.java
│           │   └── WatchlistService.java
│           │
│           ├── workflow/
│           │   ├── MovieCatalogWorkflow.java
│           │   ├── MovieGenreWorkflow.java
│           │   ├── UserStreamingWorkflow.java
│           │   └── WorkflowTransaction.java
│           │
│           └── report/
│               ├── MovieReport.java
│               ├── ReviewReport.java
│               ├── SubscriptionReport.java
│               ├── UserReport.java
│               └── WatchActivityReport.java
│
├── .gitignore
└── README.md

```

---

## 🗄️ Database Design

The project uses **MySQL** with a database named `MovieStreamingDB`.

It contains 9 relational tables:

| Table | Description |
| --- | --- |
| `users` | Stores user credentials, profile details, roles, and account statuses |
| `movies` | Stores movie metadata, release info, duration, and availability status |
| `genres` | Stores movie genre definitions |
| `movie_genres` | Junction table connecting movies with their genres |
| `reviews` | Stores user ratings and reviews per movie |
| `watch_history` | Tracks users' watching progress and completion status |
| `watchlist` | Stores movies saved by users to watch later |
| `subscription_plans` | Stores available subscription tiers, pricing, and device limits |
| `user_subscriptions` | Stores user subscription records, validity dates, and statuses |

The SQL scripts are located in the `MovieStreamingDB` directory.

---

## 🛠️ Technologies Used

* **Java** – Core programming language (`java.time`, `BigDecimal`, functional interfaces).
* **Object-Oriented Programming (OOP)** – Encapsulation, defensive domain validation, and separation of concerns.
* **Java Collections Framework** – Managing and structuring domain objects.
* **Lambda Expressions & Stream API** – Filtering, sorting, grouping, and aggregating data.
* **MySQL** – Relational database management system.
* **JDBC** – Connecting Java applications to MySQL with manual transaction control (`commit` / `rollback`).
* **PreparedStatement** – Executing safe, parameterized SQL queries.
* **Git & GitHub** – Version control and branch-based refactoring workflow.
* **IntelliJ IDEA** – Development environment.

---

## ⚙️ Setup and Installation

### 1. Clone the Repository

```bash
git clone -b jdbc-rebuild https://github.com/OmarMattarDev/StreamingPlatform.git

```

### 2. Create the Database

Open MySQL and execute the SQL scripts in this order:

1. `database_setup.sql`
2. `tables.sql`
3. `indexes.sql`

The `basic_queries.sql` file contains example SQL queries for reference.

### 3. Configure Database Connection

Inside `src/config/`, create a local file named:

```text
database.properties

```

Add your own database credentials:

```properties
db.url=jdbc:mysql://localhost:3306/MovieStreamingDB
db.username=YOUR_USERNAME
db.password=YOUR_PASSWORD

```

The repository includes `database.properties.example` as a configuration template.

**Important:** Never commit your actual database credentials to GitHub (`.gitignore` excludes `database.properties`).

### 4. Add MySQL Connector/J

Download **MySQL Connector/J** and add the JAR file to the project libraries in IntelliJ IDEA.

### 5. Run the Application

Open the project in IntelliJ IDEA and run:

```text
com.moviestreaming.application.Main

```

The `Main` class executes a comprehensive demonstration of the application's workflows, services, and reports using sample data.

> ⚠️ The demo inserts records with predefined unique values. Run it against a fresh, empty database. Running it again without cleaning the sample data may cause duplicate-entry errors.

---

## 📚 What This Project Demonstrates

This project applies backend Java engineering principles in a practical application connected to a relational database:

* Designing and organizing a clean, multi-layered Java application (`model`, `dao`, `service`, `workflow`, `report`).
* Enforcing defensive programming and domain invariants inside model entities.
* Working with Java Collections, Lambda Expressions, and Stream API pipelines.
* Designing normalized relational database schemas with constraints and indexes.
* Implementing full CRUD operations using JDBC, `PreparedStatement`, and `ResultSet`.
* Managing atomic multi-step database transactions with commit and rollback handling.
* Securing sensitive database configuration using externalized `.properties` files.

---

## 👨‍💻 Author

**Omar Mattar**

Java Backend Development Learner