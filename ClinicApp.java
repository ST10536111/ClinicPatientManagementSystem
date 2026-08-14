/**
 * ClinicApp.java
 *
 * Entry point for the Clinic Patient Management System. Creates the
 * ClinicManagementSystem, loads some sample data for testing, and
 * starts the console menu.
 */
public class ClinicApp {

    public static void main(String[] args) {
        ClinicManagementSystem system = new ClinicManagementSystem();
        loadSampleData(system);
        system.run();
    }

    /**
     * Adds a few sample patients (one of each type) and books a
     * couple of appointments, so the menu has something to show
     * immediately when testing manually.
     */
    private static void loadSampleData(ClinicManagementSystem system) {
        GeneralPatient general = new GeneralPatient(
                "P001", "Thabo", "Nkosi", "14/03/1990",
                "0821234567", "thabo.nkosi@example.com",
                "No known allergies", "Dr. Dlamini", "Discovery Health");
        system.addPatient(general);

        Patient specialist = new Patient(
                "P002", "Lindiwe", "Mokoena", "22/07/1985",
                "0837654321", "lindiwe.mokoena@example.com",
                "Under specialist care for dermatology", PatientType.SPECIALIST);
        system.addPatient(specialist);

        Patient chronic = new Patient(
                "P003", "Sipho", "Zulu", "05/11/1972",
                "0845558899", "sipho.zulu@example.com",
                "Type 2 diabetes, on regular check-ups", PatientType.CHRONIC);
        system.addPatient(chronic);

        // Book a sample appointment for the general patient so
        // displaySchedule() / reports have something booked to show.
        system.scheduleAppointment("Monday 9:00 AM", "P001");
    }
}
