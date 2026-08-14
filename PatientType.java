/**
 * PatientType.java
 *
 * Enum representing the category of a patient at the clinic.
 * Used to categorise patients and to control which patients are
 * allowed to schedule appointments online (only GENERAL patients).
 */
public enum PatientType {
    GENERAL,
    SPECIALIST,
    CHRONIC
}
