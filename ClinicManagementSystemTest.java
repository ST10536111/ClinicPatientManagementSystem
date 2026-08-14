import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ClinicManagementSystemTest.java
 *
 * JUnit 5 tests covering patient management, appointment
 * management, and the input-validation rules of the Clinic
 * Management System.
 */
class ClinicManagementSystemTest {

    private ClinicManagementSystem system;

    @BeforeEach
    void setUp() {
        system = new ClinicManagementSystem();
    }

    private GeneralPatient sampleGeneralPatient(String id) {
        return new GeneralPatient(id, "Thabo", "Nkosi", "14/03/1990",
                "0821234567", "thabo@example.com", "None",
                "Dr. Dlamini", "Discovery Health");
    }

    // ===================== Patient Management =====================

    @Test
    void testRegisterPatient() {
        GeneralPatient patient = sampleGeneralPatient("P001");
        assertTrue(system.addPatient(patient));
        assertNotNull(system.searchPatient("P001"));
    }

    @Test
    void testSearchPatient() {
        GeneralPatient patient = sampleGeneralPatient("P010");
        system.addPatient(patient);

        Patient found = system.searchPatient("P010");
        assertNotNull(found);
        assertEquals("Nkosi", found.getLastName());
    }

    @Test
    void testUpdatePatient() {
        system.addPatient(sampleGeneralPatient("P020"));

        boolean updated = system.updatePatient("P020", "Thabo", "Mokoena",
                "14/03/1990", "0821110000", "thabo.new@example.com", "Updated history");

        assertTrue(updated);
        Patient patient = system.searchPatient("P020");
        assertEquals("Mokoena", patient.getLastName());
        assertEquals("0821110000", patient.getContactNumber());
        assertEquals("Updated history", patient.getMedicalHistory());
    }

    @Test
    void testDeletePatient() {
        system.addPatient(sampleGeneralPatient("P030"));
        assertTrue(system.deletePatient("P030"));
        assertNull(system.searchPatient("P030"));
    }

    @Test
    void testDeletePatientWithAppointmentFails() {
        system.addPatient(sampleGeneralPatient("P031"));
        system.scheduleAppointment("Monday 9:00 AM", "P031");

        assertFalse(system.deletePatient("P031"));
        assertNotNull(system.searchPatient("P031"));
    }

    // ===================== Appointment Management =====================

    @Test
    void testScheduleAppointment() {
        system.addPatient(sampleGeneralPatient("P040"));
        assertTrue(system.scheduleAppointment("Monday 9:00 AM", "P040"));
    }

    @Test
    void testCancelAppointment() {
        system.addPatient(sampleGeneralPatient("P050"));
        system.scheduleAppointment("Tuesday 10:00 AM", "P050");

        assertTrue(system.cancelAppointment("Tuesday 10:00 AM"));
        assertTrue(system.scheduleAppointment("Tuesday 10:00 AM", "P050"));
    }

    // ===================== Validation =====================

    @Test
    void testDuplicatePatientIdFails() {
        system.addPatient(sampleGeneralPatient("P060"));
        assertFalse(system.addPatient(sampleGeneralPatient("P060")));
    }

    @Test
    void testDoubleBookingFails() {
        system.addPatient(sampleGeneralPatient("P070"));
        system.addPatient(new GeneralPatient("P071", "Sipho", "Zulu", "01/01/1980",
                "0820000000", "sipho@example.com", "None", "Dr. Dlamini", "Momentum"));

        assertTrue(system.scheduleAppointment("Wednesday 11:00 AM", "P070"));
        assertFalse(system.scheduleAppointment("Wednesday 11:00 AM", "P071"));
    }

    @Test
    void testAllSlotsBookedFails() {
        // Book all 15 slots, each with a distinct general patient.
        String[] days = {"Monday", "Tuesday", "Wednesday"};
        String[] times = {"9:00 AM", "10:00 AM", "11:00 AM", "2:00 PM", "3:00 PM"};
        int counter = 100;
        for (String day : days) {
            for (String time : times) {
                String id = "P" + (counter++);
                system.addPatient(new GeneralPatient(id, "First" + id, "Last" + id, "01/01/1990",
                        "0820000000", id + "@example.com", "None", "Dr. Dlamini", "Insurer"));
                assertTrue(system.scheduleAppointment(day + " " + time, id));
            }
        }

        // One more general patient, all 15 slots are now taken.
        system.addPatient(new GeneralPatient("P999", "Extra", "Patient", "01/01/1990",
                "0820000000", "extra@example.com", "None", "Dr. Dlamini", "Insurer"));
        assertFalse(system.scheduleAppointment("Monday 9:00 AM", "P999"));
    }

    @Test
    void testSortPatientsByLastName() {
        system.addPatient(new GeneralPatient("P080", "A", "Zulu", "01/01/1990",
                "0820000000", "a@example.com", "None", "Dr. X", "Ins"));
        system.addPatient(new GeneralPatient("P081", "B", "Adams", "01/01/1990",
                "0820000000", "b@example.com", "None", "Dr. X", "Ins"));
        system.addPatient(new GeneralPatient("P082", "C", "Mokoena", "01/01/1990",
                "0820000000", "c@example.com", "None", "Dr. X", "Ins"));

        List<Patient> sorted = system.sortPatientsByLastName();

        assertEquals("Adams", sorted.get(0).getLastName());
        assertEquals("Mokoena", sorted.get(1).getLastName());
        assertEquals("Zulu", sorted.get(2).getLastName());
    }

    @Test
    void testSortPatientsById() {
        system.addPatient(new GeneralPatient("P200", "A", "Last", "01/01/1990",
                "0820000000", "a@example.com", "None", "Dr. X", "Ins"));
        system.addPatient(new GeneralPatient("P050", "B", "Last", "01/01/1990",
                "0820000000", "b@example.com", "None", "Dr. X", "Ins"));
        system.addPatient(new GeneralPatient("P100", "C", "Last", "01/01/1990",
                "0820000000", "c@example.com", "None", "Dr. X", "Ins"));

        List<Patient> sorted = system.sortPatientsById();

        assertEquals("P050", sorted.get(0).getPatientId());
        assertEquals("P100", sorted.get(1).getPatientId());
        assertEquals("P200", sorted.get(2).getPatientId());
    }

    @Test
    void testInputValidationHelpers() {
        assertTrue(system.isValidPatientId("P001"));
        assertFalse(system.isValidPatientId("X001"));
        assertFalse(system.isValidPatientId("P000"));

        assertTrue(system.isValidEmail("someone@example.com"));
        assertFalse(system.isValidEmail("not-an-email"));

        assertTrue(system.isValidContactNumber("0821234567"));
        assertFalse(system.isValidContactNumber("12345"));

        assertTrue(system.isValidDateOfBirth("14/03/1990"));
        assertFalse(system.isValidDateOfBirth("1990-03-14"));
    }
}
