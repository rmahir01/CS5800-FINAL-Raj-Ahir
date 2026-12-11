# Escape Room Business Management System

## 1. Project Description

The Escape Room Business Management System is a monolithic Java application designed to help manage the daily operations of an escape room business.

The system provides a console-based interface through which users can register rooms and customer teams, create and manage bookings, control game sessions, and generate business reports.

The application follows a layered architecture that separates the presentation, business logic, and data access responsibilities. It uses SQLite for persistent data storage.

## 2. Main Features

- Register and manage escape rooms.
- Register customer teams.
- Create, confirm, and cancel bookings.
- Check room availability and prevent overlapping bookings.
- Calculate booking prices using different pricing strategies.
- Start and finish game sessions.
- Record the number of hints used during a game.
- Generate business reports.
- Store application data in an SQLite database.

## 3. Architecture

The application follows a three-layer architecture:

1. **Presentation Layer:** Provides the console menu and handles user interaction.
2. **Business Logic Layer:** Handles rooms, teams, bookings, game sessions, pricing, and reports.
3. **Data Access Layer:** Manages database operations through repositories and SQLite.

## 4. Technologies Used

- Java 21
- Maven
- SQLite
- JDBC
- JUnit 5
- IntelliJ IDEA

## 5. Requirements

Before running the application, install:

- **JDK 21** or later compatible with the project.
- **IntelliJ IDEA** or another Java IDE.
- **Git** (if cloning the repository).

Maven is required. IntelliJ IDEA's bundled Maven can also be used.

SQLite is embedded in the application through its JDBC driver, so a separate SQLite server installation is not required.

## 6. Setup Instructions

#### Step 1: Download the Project

Download the repository as a ZIP file from GitHub and extract it.

#### Step 2: Open the Project

1. Open IntelliJ IDEA.
2. Select File → Open.
3. Select the project's root directory.
4. Allow IntelliJ IDEA to import the Maven project.
5. Wait until Maven dependencies finish downloading.

#### Step 3: Configure the JDK

1. Open File → Project Structure → Project.
2. Set the Project SDK to JDK 21.
3. Apply the changes.

#### Step 4: Run the Application

1. Locate the application's main Java class containing the `main()` method.
2. Open the class.
3. Click the green Run button next to the `main()` method.
4. The console menu should appear.

Follow the menu instructions to interact with the system.

#### Step 5: Database

The application uses SQLite with the following connection URL: `jdbc:sqlite:escape_room.db`

The database file is created automatically when the application initializes the database, provided the application has permission to write to the working directory.  No separate database server is required.

## 7. Running the Tests

To execute the automated tests:

1. Open the Maven tool window in IntelliJ IDEA.
2. Expand Lifecycle.
3. Double-click test.

## 8. Project Structure

The application is organized into packages responsible for:

- Domain models.
- Database configuration.
- Repository operations.
- Business services.
- Design pattern implementations.
- Console commands and user interaction.
- Unit and acceptance tests.

Refer to the source code and diagrams in this repository for the detailed class structure and application workflows.

