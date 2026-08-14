/**
 * Patient.java
 *
 * Base class representing a patient registered at the clinic.
 * Specialist and Chronic patients are represented directly as
 * Patient objects. General patients use the GeneralPatient
 * subclass, which adds a preferred doctor and insurance provider.
 */
public class Patient {

    private String patientId;
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private String contactNumber;
    private String email;
    private String medicalHistory;
    private PatientType patientType;

    public Patient(String patientId, String firstName, String lastName, String dateOfBirth,
                   String contactNumber, String email, String medicalHistory, PatientType patientType) {
        this.patientId = patientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.contactNumber = contactNumber;
        this.email = email;
        this.medicalHistory = medicalHistory;
        this.patientType = patientType;
    }

    // ----- Getters -----

    public String getPatientId() {
        return patientId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public PatientType getPatientType() {
        return patientType;
    }

    // ----- Setters -----

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }

    public void setPatientType(PatientType patientType) {
        this.patientType = patientType;
    }

    /**
     * Prints all patient information in a formatted way.
     * Subclasses override this to add their own extra details.
     */
    public void displayDetails() {
        System.out.println("-------------------------------------------");
        System.out.println("Patient ID      : " + patientId);
        System.out.println("Name            : " + firstName + " " + lastName);
        System.out.println("Date of Birth   : " + dateOfBirth);
        System.out.println("Contact Number  : " + contactNumber);
        System.out.println("Email           : " + email);
        System.out.println("Medical History : " + medicalHistory);
        System.out.println("Patient Type    : " + patientType);
    }
}
