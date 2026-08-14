/**
 * Appointment.java
 *
 * Represents a single appointment slot in the clinic's schedule
 * (e.g. "Monday 9:00 AM"). The clinic has exactly 15 of these,
 * arranged in a 3 (days) x 5 (times) grid.
 */
public class Appointment {

    private String timeSlot;      // e.g. "Monday 9:00 AM"
    private String patientId;     // null while the slot is AVAILABLE
    private AppointmentStatus status;
    private String doctorName;

    public Appointment(String timeSlot, String patientId, AppointmentStatus status, String doctorName) {
        this.timeSlot = timeSlot;
        this.patientId = patientId;
        this.status = status;
        this.doctorName = doctorName;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public void displayDetails() {
        System.out.println("Slot: " + timeSlot
                + " | Status: " + status
                + " | Doctor: " + doctorName
                + " | Patient ID: " + (patientId == null ? "-" : patientId));
    }
}
