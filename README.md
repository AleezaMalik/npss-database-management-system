# NPSS Database Console

## Overview

This project is a Java-based command-line application that uses JDBC (Java Database Connectivity) to connect to a cloud-hosted Microsoft Azure SQL Database. It provides a menu-driven interface for managing and querying a National Park Service-style database system.

The application supports creating, reading, updating, and deleting records across multiple related entities such as visitors, rangers, researchers, donors, park programs, and ranger teams.

---

## Features

### Person and Role Management
- Add new visitors, rangers, researchers, and donors
- Automatically create and associate people with roles (Visitor, Ranger, Researcher, Donor)
- Manage ranger team assignments and leadership roles

### Park Program Management
- Create new park programs
- Enroll visitors into programs with accessibility needs
- Retrieve program participation details

### Donation System
- Record donations from donors
- Support credit card and check donations
- Track anonymous donations
- Calculate total and average donations for a given month

### Research and Reporting
- Assign researchers to ranger teams
- Store oversight reports between researchers and teams
- Update researcher salaries based on number of teams overseen

### Queries and Reporting
- Retrieve emergency contact information
- List visitors enrolled in specific programs
- View ranger certifications and roles within teams
- Generate mailing and subscription lists

### Data Import and Export
- Import ranger team data from CSV files
- Export mailing lists to CSV files

### Data Maintenance
- Delete visitors with no enrollments and expired passes

---

## Technologies Used

- Java (JDK 8 or higher)
- JDBC (Java Database Connectivity)
- Microsoft Azure SQL Database (Cloud-hosted SQL Server)
- SQL Server
- File I/O (CSV import and export)
- Command Line Interface (CLI)

---

## Project Structure

All functionality is contained in a single Java class:

NPSSproject1.java

The program is menu-driven and organized into modular methods:
- query1() through query17()
- Utility methods for input handling and validation
- Database helper methods for existence checks

---

## How JDBC Works in This Project

JDBC (Java Database Connectivity) is the bridge between Java and the database.

1. The application defines a database URL, username, and password.
2. JDBC establishes a connection to the Azure SQL Database.
3. SQL queries are executed using PreparedStatement or Statement objects.
4. Results are returned through ResultSet objects.
5. The connection is automatically closed using try-with-resources.

This allows the Java application to remotely manage a cloud-hosted database.

---

## How to Run

### Compile
javac NPSSproject1.java

### Run
java project1DBapp.NPSSproject1


## Database Connection Configuration

The application connects to Azure SQL using:

jdbc:sqlserver://<server>.database.windows.net:1433;
database=<database>;
encrypt=true;
trustServerCertificate=false;
loginTimeout=30;

Important: Do not hardcode credentials in production. Use environment variables or a secure configuration system.

---

## Menu Options

1. Insert visitor and enroll in programs  
2. Insert ranger and assign to team  
3. Create ranger team and set leader  
4. Insert donation from donor  
5. Insert researcher and assign to teams  
6. Insert ranger team report  
7. Create park program  
8. Retrieve emergency contacts  
9. Retrieve program enrollments  
10. Retrieve park programs after a date  
11. Donation statistics for anonymous donors  
12. View rangers with certifications and roles  
13. List individuals with contact and subscription info  
14. Increase researcher salaries based on workload  
15. Delete inactive visitors  
16. Import ranger teams from CSV  
17. Export mailing list to CSV  
18. Exit program  

## Example Use Cases

- Managing park visitors and program enrollments
- Tracking ranger team assignments and leadership
- Recording and analyzing donations
- Assigning researchers to park teams and logging reports
- Exporting subscriber data for mailing campaigns

## Limitations

- Command-line only interface (no GUI)
- Single-user application
- Direct database connection without abstraction layer
- Minimal input validation beyond type checking
- Credentials currently hardcoded (not secure for production)


## Future Improvements

- Move database credentials to environment variables
- Add authentication system
- Build a GUI using JavaFX or a web frontend
- Refactor into layered architecture (DAO/service layers)
- Improve CSV parsing robustness
- Add logging framework instead of console output


## Author

Java JDBC database management system developed as part of an academic database systems project.
