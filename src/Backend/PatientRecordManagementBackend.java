package Backend;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;



//// Interface for patient data operations
// interface PatientData {
//
//    List<Patient> getAllPatients();
//
//    Patient getPatientById(int patientID);
//
//    boolean updatePatientMedicalHistory(int patientID, String medicalHistory);
//
//    boolean addPatient(Patient patient);
//}

// Concrete implementation
class BasicPatientData implements PatientData {

    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        String query = "SELECT * FROM patient";

        try {
            PreparedStatement pst = conn.prepareStatement(query);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Patient patient = new Patient();
                patient.setPatientID(rs.getInt("patientID"));
                patient.setFirstName(rs.getString("firstName"));
                patient.setLastName(rs.getString("lastName"));
                patient.setDateOfBirth(rs.getString("dateOfBirth"));
                patient.setGender(rs.getString("gender"));
                patient.setContactNumber(rs.getString("contactNumber"));
                patient.setEmail(rs.getString("email"));
                patient.setAddress(rs.getString("address"));
                patient.setEmergencyContact(rs.getString("emergencyContact"));
                patient.setMedicalHistory(rs.getString("medicalHistory"));

                patients.add(patient);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading patients: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        return patients;
    }

    @Override
    public Patient getPatientById(int patientID) {
        Patient patient = null;
        Connection conn = DBConnection.getConnection();
        String query = "SELECT * FROM patient WHERE patientID = ?";

        try {
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, patientID);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                patient = new Patient();
                patient.setPatientID(rs.getInt("patientID"));
                patient.setFirstName(rs.getString("firstName"));
                patient.setLastName(rs.getString("lastName"));
                patient.setDateOfBirth(rs.getString("dateOfBirth"));
                patient.setGender(rs.getString("gender"));
                patient.setContactNumber(rs.getString("contactNumber"));
                patient.setEmail(rs.getString("email"));
                patient.setAddress(rs.getString("address"));
                patient.setEmergencyContact(rs.getString("emergencyContact"));
                patient.setMedicalHistory(rs.getString("medicalHistory"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading patient: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        return patient;
    }

    @Override
    public boolean updatePatientMedicalHistory(int patientID, String medicalHistory) {
        Connection conn = DBConnection.getConnection();
        String query = "UPDATE patient SET medicalHistory = ? WHERE patientID = ?";

        try {
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, medicalHistory);
            pst.setInt(2, patientID);

            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error updating medical history: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean addPatient(Patient patient) {
        Connection conn = DBConnection.getConnection();
        String query = "INSERT INTO patient (firstName, lastName, dateOfBirth, gender, "
                + "contactNumber, email, address, emergencyContact, medicalHistory) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, patient.getFirstName());
            pst.setString(2, patient.getLastName());
            pst.setString(3, patient.getDateOfBirth());
            pst.setString(4, patient.getGender());
            pst.setString(5, patient.getContactNumber());
            pst.setString(6, patient.getEmail());
            pst.setString(7, patient.getAddress());
            pst.setString(8, patient.getEmergencyContact());
            pst.setString(9, patient.getMedicalHistory());

            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error adding patient: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}

// Decorator for security
class SecurePatientData implements PatientData {

    private PatientData patientData;
    private String staffType;

    public SecurePatientData(PatientData patientData, String staffType) {
        this.patientData = patientData;
        this.staffType = staffType;
    }

    @Override
    public List<Patient> getAllPatients() {
        // All staff types can see the patient list
        return patientData.getAllPatients();
    }

    @Override
    public Patient getPatientById(int patientID) {
        Patient patient = patientData.getPatientById(patientID);

        // Apply security based on staff type
        if (staffType.equalsIgnoreCase("admin")) {
            // Admin can only see basic info
            patient.setDateOfBirth("Access Denied");
            patient.setGender("Access Denied");
            patient.setAddress("Access Denied");
            patient.setEmergencyContact("Access Denied");
            patient.setMedicalHistory("Access Denied");
        } else if (staffType.equalsIgnoreCase("pharmacist")) {
            // Pharmacist can only view, not see details
            patient = null; // Or you could create a limited view patient
        }
        // Doctor and Nurse get full access

        return patient;
    }

    public boolean updatePatientMedicalHistory(int patientID, String medicalHistory) {
        // Only doctors and nurses can update medical history
        if (staffType.equalsIgnoreCase("doctor") || staffType.equalsIgnoreCase("nurse")) {
            return patientData.updatePatientMedicalHistory(patientID, medicalHistory);
        } else {
            JOptionPane.showMessageDialog(null, "Access Denied: Only doctors and nurses can update medical history",
                    "Permission Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean addPatient(Patient patient) {
        // Only doctors and nurses can add patients
        if (staffType.equalsIgnoreCase("doctor") || staffType.equalsIgnoreCase("nurse")) {
            return patientData.addPatient(patient);
        } else {
            JOptionPane.showMessageDialog(null, "Access Denied: Only doctors and nurses can add patients",
                    "Permission Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

}

// Patient model class
class Patient {

    private int patientID;
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private String gender;
    private String contactNumber;
    private String email;
    private String address;
    private String emergencyContact;
    private String medicalHistory;

    // Getters and setters for all properties
    public int getPatientID() {
        return patientID;
    }

    public void setPatientID(int patientID) {
        this.patientID = patientID;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }
}

// Main backend class for patient record management
public class PatientRecordManagementBackend {

    private PatientData patientData;

    public PatientRecordManagementBackend() {
        // Create the secure patient data access with decorator pattern
        PatientData basicPatientData = new BasicPatientData();
        this.patientData = new SecurePatientData(basicPatientData, UserSession.getStaffType());
    }

    public DefaultTableModel getPatientTableModel() {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table cells non-editable
            }
        };

        model.addColumn("ID");
        model.addColumn("First Name");
        model.addColumn("Last Name");

        List<Patient> patients = patientData.getAllPatients();
        for (Patient patient : patients) {
            model.addRow(new Object[]{
                patient.getPatientID(),
                patient.getFirstName(),
                patient.getLastName()
            });
        }

        return model;
    }

    public Patient getPatientDetails(int patientID) {
        return patientData.getPatientById(patientID);
    }

    public boolean updateMedicalHistory(int patientID, String medicalHistory) {
        return patientData.updatePatientMedicalHistory(patientID, medicalHistory);
    }

    public boolean addPatient(Patient patient) {
        return patientData.addPatient(patient);
    }
}
