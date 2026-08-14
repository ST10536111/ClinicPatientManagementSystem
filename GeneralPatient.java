/**
 * GeneralPatient.java
 *
 * Subclass of Patient for GENERAL patients. Only General patients
 * are allowed to schedule appointments online, and they carry two
 * extra pieces of information: a preferred doctor and an insurance
 * provider.
 */
public class GeneralPatient extends Patient {

    private String preferredDoctor;
    private String insuranceProvider;

    public GeneralPatient(String patientId, String firstName, String lastName, String dateOfBirth,
                           String contactNumber, String email, String medicalHistory,
                           String preferredDoctor, String insuranceProvider) {
        // General patients are always PatientType.GENERAL
        super(patientId, firstName, lastName, dateOfBirth, contactNumber, email, medicalHistory, PatientType.GENERAL);
        this.preferredDoctor = preferredDoctor;
        this.insuranceProvider = insuranceProvider;
    }

    public String getPreferredDoctor() {
        return preferredDoctor;
    }

    public void setPreferredDoctor(String preferredDoctor) {
        this.preferredDoctor = preferredDoctor;
    }

    public String getInsuranceProvider() {
        return insuranceProvider;
    }

    public void setInsuranceProvider(String insuranceProvider) {
        this.insuranceProvider = insuranceProvider;
    }

    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Preferred Doctor: " + preferredDoctor);
        System.out.println("Insurance        : " + insuranceProvider);
    }
}
