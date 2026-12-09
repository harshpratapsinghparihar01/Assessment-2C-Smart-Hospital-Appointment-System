# Assessment-2C-Smart-Hospital-Appointment-System
A console-based Hospital Appointment Management System developed using Core Java 17, Stream API, Records, Optional and CompletableFuture.

# Smart Hospital Appointment Management System

## Assessment-2C

A console-based Hospital Appointment Management System developed using Core Java 17+. The application manages doctors, patients, appointment bookings, cancellations and hospital analytics.

## Features

### Module 1: Doctor & Patient Management
- Display all doctors.
- Search doctors by specialization.
- Search patients using Patient ID.
- Filter doctors with consultation fees above Rs.600.
- Sort doctors by consultation fee.

### Module 2: Appointment Management
- Book appointments using Patient ID and Doctor ID.
- Automatically calculate consultation fees.
- Generate unique appointment IDs.
- Search appointments by ID.
- Display all appointments.
- Cancel appointments.
- Display today's appointments.
- Prevent duplicate doctor time-slot bookings.
- Validate patient and doctor IDs.

### Module 3: Hospital Analytics
- Calculate total appointments.
- Count booked and cancelled appointments.
- Calculate total consultation revenue.
- Identify the doctor with the highest appointments.
- Group appointments by doctor.
- Generate asynchronous reports.

## Technologies Used

- Java 17+
- Records
- Collections Framework
- Stream API
- Lambda Expressions
- Functional Interfaces
- Optional
- LocalDate and LocalTime
- Sealed Interfaces
- Pattern Matching
- Switch Expressions
- ExecutorService
- Callable and Future
- CompletableFuture
- Collectors API

## Project Structure

```text
Smart-Hospital-Appointment-System/
│
├── src/
│   └── Main.java
│
├── README.md
└── .gitignore
```

## How to Run

### Prerequisites
- Java JDK 17 or above.
- VS Code or IntelliJ IDEA.

### Compilation

```bash
javac -d out src/Main.java
```

### Execution

```bash
java -cp out Main
```

## Sample Doctor Data

| ID | Doctor Name | Specialization | Fee |
|---|---|---|---|
| 101 | Dr. Amit | Cardiologist | 800 |
| 102 | Dr. Priya | Dermatologist | 600 |
| 103 | Dr. Rahul | Neurologist | 1000 |
| 104 | Dr. Neha | Dentist | 500 |
| 105 | Dr. Karan | Orthopedic | 700 |

## Data Storage

The application uses in-memory Java Collections:
- List for doctor records.
- Map for patient records.
- ArrayList for appointments.

Data is maintained during application execution and is not persisted after termination.

## Author

Harsh Pratap Singh Parihar

Assessment-2C: Smart Hospital Appointment Management System

