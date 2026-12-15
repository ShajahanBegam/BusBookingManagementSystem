# BusBookingManagementSystem
Bus Booking System using Java and MySQL
Bus Booking Management System

Project Overview

The Bus Booking Management System is a console-based application developed using Java and MariaDB/MySQL. It allows users to register, log in, view available buses, book tickets, cancel bookings, and view their booking history.

Technologies Used

- Java
- MariaDB / MySQL
- JDBC (Java Database Connectivity)
- VS Code

Features

1. User Registration – Register with passenger name, email, and password.
2. Email Validation – Validates email format and prevents duplicate email registration.
3. User Login – Login using registered email and password.
4. View Available Buses – Display bus details, routes, available seats, and fares.
5. Book Tickets – Book tickets by selecting a bus and number of seats.
6. Seat Availability Check – Prevents booking more seats than available.
7. Booking ID Generation – Generates a booking ID after successful booking.
8. Cancel Tickets – Cancel bookings using the booking ID.
9. View My Bookings – View booking details using the registered email.

Database

Database Name: "BusBookingDB"

Tables used:

- "passengers"
- "buses"
- "bookings"

How to Run

1. Install Java JDK.
2. Install MariaDB or MySQL.
3. Create the database and required tables.
4. Configure the JDBC connection details in the Java source code.
5. Add the MariaDB/MySQL JDBC driver.
6. Compile and run the Java program.

Learning Outcomes

- Java programming fundamentals
- Object-oriented programming concepts
- SQL queries and database operations
- JDBC connectivity
- CRUD operations
- Input validation and exception handling