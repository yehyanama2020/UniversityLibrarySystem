# University Library Management System

A desktop application developed as a Running Project
for the Software Engineering course at the Islamic
University of Gaza.

## Project Overview

The Library Management System aims to simplify university
library operations and improve the management of book
records through a user-friendly desktop application.

## Implemented Features

### 1. Manage Books

- Add new books.
- Update existing book information.
- Delete eligible book records.
- Display all books.
- Prevent duplicate book IDs.
- Validate required input fields.

### 2. Search Books

- Search books by title or author.
- Display matching books.
- Check book availability.
- Handle empty search inputs.
- Display messages when no results are found.

## Technologies Used

- Java JDK 26
- Java Swing
- Apache NetBeans IDE 31
- MariaDB
- JDBC
- XAMPP
- phpMyAdmin

## Project Architecture

The application follows a three-package architecture:

| Package | Responsibility |
|---------|----------------|
| boundary | Graphical user interfaces |
| control | Business logic and database operations |
| entity | Data representation |

## Project Structure

- src: Java source code.
- database: SQL database backup.
- lib: MariaDB JDBC driver.
- nbproject: NetBeans project configuration.
- build.xml: Apache Ant build configuration.

## How to Run

### Step 1: Database Setup

1. Install XAMPP.
2. Start Apache and MySQL.
3. Open http://localhost/phpmyadmin
4. Create a database named library_management_system.
5. Select the database.
6. Import the SQL file from the database folder.

### Step 2: Application Setup

1. Install Java JDK 26 and Apache NetBeans.
2. Download or clone this repository.
3. Open the project in NetBeans.
4. Verify the MariaDB JDBC driver under Libraries.
5. Configure the local database connection in
   DatabaseConnection.java if necessary.
6. Open src/boundary/LibraryUI.java.
7. Right-click and select Run File.

## Testing

The implemented features were tested through:

- Unit Testing
- Database Integration Testing
- System Testing
- Manual Acceptance Checks

### Test Results

| Test Category | Passed | Failed |
|---------------|--------|--------|
| Book Unit Checks | 6 | 0 |
| Functional Test Cases | 8 | 0 |

## Future Development

- Student Management
- Book Borrowing
- Book Returning
- Report Generation
- Role-Based Access Control

## Academic Purpose

This project was developed for educational purposes
as part of the Software Engineering course.

The application was implemented without using
a software application framework.
