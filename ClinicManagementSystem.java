import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * ClinicManagementSystem.java
 *
 * Core class of the Clinic Patient Management System. Holds the
 * patient list, the appointment schedule (15 slots in a 3x5 grid),
 * and a map tracking which patient has booked which time slot.
 * Also drives the console menu system.
 */
public class ClinicManagementSystem {

    public static final String[] DAYS = {"Monday", "Tuesday", "Wednesday"};
    public static final String[] TIMES = {"9:00 AM", "10:00 AM", "11:00 AM", "2:00 PM", "3:00 PM"};

    private List<Patient> patients;
    private List<Appointment> appointments;
    private Map<String, String> patientBookings; // patientId -> timeSlot

    private static final Pattern PATIENT_ID_PATTERN = Pattern.compile("^P[0-9]{3}$");
    private static final Pattern CONTACT_NUMBER_PATTERN = Pattern.compile("^[0-9]{10}$");
    private static final Pattern DATE_OF_BIRTH_PATTERN =
            Pattern.compile("^([0-2][0-9]|3[01])/(0[1-9]|1[0-2])/[0-9]{4}$");

    private final Scanner scanner;

    public ClinicManagementSystem() {
        this.patients = new ArrayList<>();
        this.appointments = new ArrayList<>();
        this.patientBookings = new HashMap<>();
        this.scanner = new Scanner(System.in);
        initializeAppointments();
    }

    /**
     * Creates the 15 appointment slots (3 days x 5 times), all AVAILABLE.
     */
    public void initializeAppointments() {
        for (String day : DAYS) {
            for (String time : TIMES) {
                String slot = day + " " + time;
                appointments.add(new Appointment(slot, null, AppointmentStatus.AVAILABLE, "Dr. On Duty"));
            }
        }
    }

    // =========================================================
    // Feature 1: Patient Management
    // =========================================================

    /**
     * Adds a patient if no existing patient shares their ID.
     * @return true if added, false if the ID is already in use.
     */
    public boolean addPatient(Patient patient) {
        if (searchPatient(patient.getPatientId()) != null) {
            return false;
        }
        patients.add(patient);
        return true;
    }

    /**
     * @return the patient with the given ID, or null if not found.
     */
    public Patient searchPatient(String patientId) {
        for (Patient p : patients) {
            if (p.getPatientId().equals(patientId)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Updates the core details of an existing patient.
     * @return true if the patient was found and updated, false otherwise.
     */
    public boolean updatePatient(String patientId, String firstName, String lastName, String dateOfBirth,
                                  String contactNumber, String email, String medicalHistory) {
        Patient patient = searchPatient(patientId);
        if (patient == null) {
            return false;
        }
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setDateOfBirth(dateOfBirth);
        patient.setContactNumber(contactNumber);
        patient.setEmail(email);
        patient.setMedicalHistory(medicalHistory);
        return true;
    }

    /**
     * Deletes a patient, but only if they have no active appointment.
     * @return true if deleted, false if the patient has an appointment
     *         or does not exist.
     */
    public boolean deletePatient(String patientId) {
        Patient patient = searchPatient(patientId);
        if (patient == null) {
            return false;
        }
        if (patientBookings.containsKey(patientId)) {
            return false; // patient still has an appointment booked
        }
        patients.remove(patient);
        return true;
    }

    /**
     * Prints every registered patient's details, or a message if none exist.
     */
    public void displayAllPatients() {
        if (patients.isEmpty()) {
            System.out.println("No patients registered");
            return;
        }
        for (Patient p : patients) {
            p.displayDetails();
        }
    }

    /**
     * @return patients sorted by last name (ascending). Does not
     *         modify the original patient list's order.
     */
    public List<Patient> sortPatientsByLastName() {
        List<Patient> sorted = new ArrayList<>(patients);
        sorted.sort(Comparator.comparing(Patient::getLastName, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    /**
     * @return patients sorted by patient ID (ascending). Does not
     *         modify the original patient list's order.
     */
    public List<Patient> sortPatientsById() {
        List<Patient> sorted = new ArrayList<>(patients);
        sorted.sort(Comparator.comparing(Patient::getPatientId));
        return sorted;
    }

    // =========================================================
    // Feature 2: Appointment Management
    // =========================================================

    private Appointment findAppointment(String timeSlot) {
        for (Appointment a : appointments) {
            if (a.getTimeSlot().equalsIgnoreCase(timeSlot)) {
                return a;
            }
        }
        return null;
    }

    /**
     * Books the given time slot for the given patient. Only GENERAL
     * patients may book, the slot must be AVAILABLE, and the patient
     * must not already hold another appointment.
     * @return true if the booking succeeded, false if any check fails.
     */
    public boolean scheduleAppointment(String timeSlot, String patientId) {
        Patient patient = searchPatient(patientId);
        if (patient == null) {
            return false;
        }
        if (patient.getPatientType() != PatientType.GENERAL) {
            return false;
        }
        Appointment appointment = findAppointment(timeSlot);
        if (appointment == null || appointment.getStatus() != AppointmentStatus.AVAILABLE) {
            return false;
        }
        if (patientBookings.containsKey(patientId)) {
            return false; // patient already has an appointment
        }
        appointment.setStatus(AppointmentStatus.BOOKED);
        appointment.setPatientId(patientId);
        patientBookings.put(patientId, timeSlot);
        return true;
    }

    /**
     * Cancels the appointment at the given time slot.
     * @return true if it was booked and is now cancelled/available,
     *         false if it was not booked.
     */
    public boolean cancelAppointment(String timeSlot) {
        Appointment appointment = findAppointment(timeSlot);
        if (appointment == null || appointment.getStatus() != AppointmentStatus.BOOKED) {
            return false;
        }
        String patientId = appointment.getPatientId();
        appointment.setStatus(AppointmentStatus.AVAILABLE);
        appointment.setPatientId(null);
        if (patientId != null) {
            patientBookings.remove(patientId);
        }
        return true;
    }

    /**
     * Displays all 15 slots in a 3 x 5 grid, with each slot's status
     * and, if booked, the patient's name.
     */
    public void displaySchedule() {
        System.out.println("=================== Clinic Schedule ===================");
        for (String day : DAYS) {
            StringBuilder row = new StringBuilder(String.format("%-10s", day));
            for (String time : TIMES) {
                Appointment appointment = findAppointment(day + " " + time);
                String cell;
                if (appointment.getStatus() == AppointmentStatus.BOOKED) {
                    Patient p = searchPatient(appointment.getPatientId());
                    String name = (p != null) ? p.getLastName() : "Booked";
                    cell = time + "[" + name + "]";
                } else {
                    cell = time + "[Open]";
                }
                row.append(String.format("%-20s", cell));
            }
            System.out.println(row);
        }
    }

    // =========================================================
    // Feature 3: Reports
    // =========================================================

    public void displayAllPatientsReport() {
        System.out.println("================ All Registered Patients ================");
        displayAllPatients();
    }

    public void displayAvailableSlotsReport() {
        System.out.println("================ Available Appointment Slots ================");
        boolean any = false;
        for (Appointment a : appointments) {
            if (a.getStatus() == AppointmentStatus.AVAILABLE) {
                a.displayDetails();
                any = true;
            }
        }
        if (!any) {
            System.out.println("No available slots");
        }
    }

    public void displayBookedSlotsReport() {
        System.out.println("================ Booked Appointments ================");
        boolean any = false;
        for (Appointment a : appointments) {
            if (a.getStatus() == AppointmentStatus.BOOKED) {
                Patient p = searchPatient(a.getPatientId());
                String name = (p != null) ? p.getFirstName() + " " + p.getLastName() : "Unknown";
                System.out.println("Slot: " + a.getTimeSlot() + " | Patient: " + name);
                any = true;
            }
        }
        if (!any) {
            System.out.println("No booked appointments");
        }
    }

    public int displayTotalPatients() {
        int total = patients.size();
        System.out.println("Total Registered Patients: " + total);
        return total;
    }

    public int displayTotalBookedSlots() {
        int total = 0;
        for (Appointment a : appointments) {
            if (a.getStatus() == AppointmentStatus.BOOKED) {
                total++;
            }
        }
        System.out.println("Total Booked Appointments: " + total);
        return total;
    }

    public double displayOccupancyPercentage() {
        int booked = 0;
        for (Appointment a : appointments) {
            if (a.getStatus() == AppointmentStatus.BOOKED) {
                booked++;
            }
        }
        double percentage = ((double) booked / appointments.size()) * 100;
        System.out.printf("Clinic Occupancy: %.2f%%%n", percentage);
        return percentage;
    }

    // =========================================================
    // Input validation (Task 8.6)
    // =========================================================

    public boolean isValidPatientId(String id) {
        return id != null && PATIENT_ID_PATTERN.matcher(id).matches() && !id.equals("P000");
    }

    public boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }

    public boolean isValidContactNumber(String number) {
        return number != null && CONTACT_NUMBER_PATTERN.matcher(number).matches();
    }

    public boolean isValidDateOfBirth(String dob) {
        return dob != null && DATE_OF_BIRTH_PATTERN.matcher(dob).matches();
    }

    // =========================================================
    // Feature: Console Menu System (Step 8)
    // =========================================================

    /**
     * Starts the menu-driven console application. Runs until the
     * user selects the exit option.
     */
    public void run() {
        System.out.println("=======================================");
        System.out.println(" Welcome to the Clinic Patient Management System");
        System.out.println("=======================================");

        boolean running = true;
        while (running) {
            System.out.println("\nMain Menu:");
            System.out.println("1. Patient Management");
            System.out.println("2. Appointment Management");
            System.out.println("3. View Reports");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    patientManagementMenu();
                    break;
                case "2":
                    appointmentManagementMenu();
                    break;
                case "3":
                    reportsMenu();
                    break;
                case "4":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void patientManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\nPatient Management:");
            System.out.println("1. Register New Patient");
            System.out.println("2. Search for Patient");
            System.out.println("3. Update Patient Details");
            System.out.println("4. Delete Patient");
            System.out.println("5. Display All Patients");
            System.out.println("6. Back to Main Menu");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    registerPatientFlow();
                    break;
                case "2":
                    searchPatientFlow();
                    break;
                case "3":
                    updatePatientFlow();
                    break;
                case "4":
                    deletePatientFlow();
                    break;
                case "5":
                    displayAllPatients();
                    break;
                case "6":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void appointmentManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\nAppointment Management:");
            System.out.println("1. Schedule Appointment");
            System.out.println("2. Cancel Appointment");
            System.out.println("3. View Clinic Schedule");
            System.out.println("4. View Available Appointments");
            System.out.println("5. View Booked Appointments");
            System.out.println("6. Back to Main Menu");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    scheduleAppointmentFlow();
                    break;
                case "2":
                    cancelAppointmentFlow();
                    break;
                case "3":
                    displaySchedule();
                    break;
                case "4":
                    displayAvailableSlotsReport();
                    break;
                case "5":
                    displayBookedSlotsReport();
                    break;
                case "6":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void reportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\nView Reports:");
            System.out.println("1. All Registered Patients");
            System.out.println("2. All Available Appointments");
            System.out.println("3. All Booked Appointments");
            System.out.println("4. Total Registered Patients");
            System.out.println("5. Total Booked Appointments");
            System.out.println("6. Clinic Occupancy Percentage");
            System.out.println("7. Back to Main Menu");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    displayAllPatientsReport();
                    break;
                case "2":
                    displayAvailableSlotsReport();
                    break;
                case "3":
                    displayBookedSlotsReport();
                    break;
                case "4":
                    displayTotalPatients();
                    break;
                case "5":
                    displayTotalBookedSlots();
                    break;
                case "6":
                    displayOccupancyPercentage();
                    break;
                case "7":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // ----- Menu flows that gather and validate input -----

    private void registerPatientFlow() {
        System.out.print("Patient ID (format P001-P999): ");
        String id = scanner.nextLine().trim();
        if (!isValidPatientId(id)) {
            System.out.println("Invalid Patient ID format. Registration cancelled.");
            return;
        }
        if (searchPatient(id) != null) {
            System.out.println("A patient with this ID already exists. Registration cancelled.");
            return;
        }

        System.out.print("First Name: ");
        String firstName = scanner.nextLine().trim();
        System.out.print("Last Name: ");
        String lastName = scanner.nextLine().trim();

        System.out.print("Date of Birth (DD/MM/YYYY): ");
        String dob = scanner.nextLine().trim();
        if (!isValidDateOfBirth(dob)) {
            System.out.println("Invalid date of birth format. Registration cancelled.");
            return;
        }

        System.out.print("Contact Number (10 digits): ");
        String contact = scanner.nextLine().trim();
        if (!isValidContactNumber(contact)) {
            System.out.println("Invalid contact number. Registration cancelled.");
            return;
        }

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        if (!isValidEmail(email)) {
            System.out.println("Invalid email format. Registration cancelled.");
            return;
        }

        System.out.print("Medical History: ");
        String medicalHistory = scanner.nextLine().trim();

        System.out.print("Patient Type (GENERAL, SPECIALIST, CHRONIC): ");
        String typeInput = scanner.nextLine().trim().toUpperCase();
        PatientType type;
        try {
            type = PatientType.valueOf(typeInput);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid patient type. Registration cancelled.");
            return;
        }

        Patient patient;
        if (type == PatientType.GENERAL) {
            System.out.print("Preferred Doctor: ");
            String preferredDoctor = scanner.nextLine().trim();
            System.out.print("Insurance Provider: ");
            String insuranceProvider = scanner.nextLine().trim();
            patient = new GeneralPatient(id, firstName, lastName, dob, contact, email,
                    medicalHistory, preferredDoctor, insuranceProvider);
        } else {
            patient = new Patient(id, firstName, lastName, dob, contact, email, medicalHistory, type);
        }

        if (addPatient(patient)) {
            System.out.println("Patient registered successfully.");
        } else {
            System.out.println("Registration failed: duplicate Patient ID.");
        }
    }

    private void searchPatientFlow() {
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine().trim();
        Patient patient = searchPatient(id);
        if (patient == null) {
            System.out.println("No patient found with ID " + id);
        } else {
            patient.displayDetails();
        }
    }

    private void updatePatientFlow() {
        System.out.print("Enter Patient ID to update: ");
        String id = scanner.nextLine().trim();
        Patient patient = searchPatient(id);
        if (patient == null) {
            System.out.println("No patient found with ID " + id);
            return;
        }

        System.out.print("First Name [" + patient.getFirstName() + "]: ");
        String firstName = scanner.nextLine().trim();
        if (firstName.isEmpty()) firstName = patient.getFirstName();

        System.out.print("Last Name [" + patient.getLastName() + "]: ");
        String lastName = scanner.nextLine().trim();
        if (lastName.isEmpty()) lastName = patient.getLastName();

        System.out.print("Date of Birth [" + patient.getDateOfBirth() + "]: ");
        String dob = scanner.nextLine().trim();
        if (dob.isEmpty()) dob = patient.getDateOfBirth();

        System.out.print("Contact Number [" + patient.getContactNumber() + "]: ");
        String contact = scanner.nextLine().trim();
        if (contact.isEmpty()) contact = patient.getContactNumber();

        System.out.print("Email [" + patient.getEmail() + "]: ");
        String email = scanner.nextLine().trim();
        if (email.isEmpty()) email = patient.getEmail();

        System.out.print("Medical History [" + patient.getMedicalHistory() + "]: ");
        String medicalHistory = scanner.nextLine().trim();
        if (medicalHistory.isEmpty()) medicalHistory = patient.getMedicalHistory();

        if (updatePatient(id, firstName, lastName, dob, contact, email, medicalHistory)) {
            System.out.println("Patient updated successfully.");
        } else {
            System.out.println("Update failed.");
        }
    }

    private void deletePatientFlow() {
        System.out.print("Enter Patient ID to delete: ");
        String id = scanner.nextLine().trim();
        if (deletePatient(id)) {
            System.out.println("Patient deleted successfully.");
        } else {
            System.out.println("Delete failed: patient not found or still has an appointment booked.");
        }
    }

    private void scheduleAppointmentFlow() {
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter time slot (e.g. Monday 9:00 AM): ");
        String timeSlot = scanner.nextLine().trim();

        if (scheduleAppointment(timeSlot, id)) {
            System.out.println("Appointment booked successfully.");
        } else {
            System.out.println("Booking failed. Check that the patient exists, is a GENERAL patient, "
                    + "the slot is available, and the patient doesn't already have an appointment.");
        }
    }

    private void cancelAppointmentFlow() {
        System.out.print("Enter time slot to cancel (e.g. Monday 9:00 AM): ");
        String timeSlot = scanner.nextLine().trim();
        if (cancelAppointment(timeSlot)) {
            System.out.println("Appointment cancelled successfully.");
        } else {
            System.out.println("Cancellation failed: no booked appointment at that slot.");
        }
    }

    // ----- Package-private accessors used by tests -----

    List<Patient> getPatients() {
        return patients;
    }

    List<Appointment> getAppointments() {
        return appointments;
    }
}
