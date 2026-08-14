# Clinic Patient Management System

A console-based, menu-driven Java application for managing patients and
appointments at a small community health clinic with 15 appointment
slots (3 days x 5 time slots per day).

## Files

| File | Purpose |
|---|---|
| `PatientType.java` | Enum: GENERAL, SPECIALIST, CHRONIC |
| `AppointmentStatus.java` | Enum: AVAILABLE, BOOKED, CANCELLED |
| `Patient.java` | Base class for all patients |
| `GeneralPatient.java` | Subclass of `Patient` for GENERAL patients (adds preferred doctor + insurance provider) |
| `Appointment.java` | Represents a single appointment slot |
| `ClinicManagementSystem.java` | Core logic: patient management, appointment management, reports, console menu |
| `ClinicApp.java` | Entry point — loads sample data and starts the menu |
| `ClinicManagementSystemTest.java` | JUnit 5 tests |

## How to Compile and Run

From the project's `src` folder:

```bash
javac -d bin src/*.java
java -cp bin ClinicApp
```

## How to Run the Tests

The test class uses **JUnit 5 (Jupiter)**. If you're using an IDE
(IntelliJ IDEA or Eclipse), add the JUnit 5 library to the project and
run `ClinicManagementSystemTest` directly — both IDEs can do this out
of the box via "Run as JUnit Test".

If you're using the command line with Maven/Gradle, add the standard
JUnit Jupiter dependency and run:

```bash
mvn test
```

or

```bash
gradle test
```

## How to Use the Menu System

On launch, the app loads three sample patients (one GENERAL, one
SPECIALIST, one CHRONIC) and books one sample appointment, so the menu
has data to show immediately.

```
Main Menu:
1. Patient Management
2. Appointment Management
3. View Reports
4. Exit
```

- **Patient Management** — register, search, update, delete, or list
  patients.
- **Appointment Management** — schedule or cancel an appointment, or
  view the clinic schedule / available / booked slots.
- **View Reports** — patient and appointment reports, plus clinic
  occupancy percentage.

Only **GENERAL** patients can schedule appointments online (per the
assignment brief); SPECIALIST and CHRONIC patients require a referral
and are not permitted to book through this system.

## Sample Test Data

| Patient ID | Name | Type |
|---|---|---|
| P001 | Thabo Nkosi | GENERAL (Dr. Dlamini, Discovery Health) — has a booked appointment on Monday 9:00 AM |
| P002 | Lindiwe Mokoena | SPECIALIST |
| P003 | Sipho Zulu | CHRONIC |

## Input Validation Rules

- **Patient ID**: format `P001`–`P999` (P000 is not valid)
- **Email**: must contain both `@` and `.`
- **Contact number**: exactly 10 digits
- **Date of birth**: `DD/MM/YYYY`
- Duplicate Patient IDs are rejected on registration.

## Assumptions

- The clinic has a single department and exactly 15 appointment slots.
- Each slot can be booked by only one patient at a time.
- A patient can hold only one appointment at a time.
- Only GENERAL patients can schedule appointments; SPECIALIST and
  CHRONIC patients require a referral (not handled by this system).
- All data is held in memory for the lifetime of the running program —
  nothing is persisted to a file or database.
- The application is console-based and entirely menu-driven.
