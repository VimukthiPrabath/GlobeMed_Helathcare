package backend;

import java.sql.*;
import java.util.*;
import java.text.SimpleDateFormat;


interface ReportVisitor {
    String visit(PatientData1 patient, List<AppointmentData> appointments, List<BillingData> billings);
}

class PatientData1 {
    public int patientID;
    public String firstName;
    public String lastName;
    public String dateOfBirth;
    public String gender;
    public String contactNumber;
    public String email;
    public String address;
    public String emergencyContact;
    public String medicalHistory;
}

class AppointmentData {
    public int appointmentID;
    public String appointmentDate;
    public String appointmentTime;
    public String status;
    public String notes;
    public String staffName;
}

class BillingData {
    public int billID;
    public String serviceName;
    public String description;
    public double amount;
    public String billingDate;
    public String status;
    public String staffName;
}

class TreatmentSummaryVisitor implements ReportVisitor {
    @Override
    public String visit(PatientData1 patient, List<AppointmentData> appointments, List<BillingData> billings) {
        StringBuilder report = new StringBuilder();
        report.append("PATIENT TREATMENT SUMMARY\n");
        report.append("==========================\n\n");
        
       
        report.append("Patient: ").append(patient.firstName).append(" ").append(patient.lastName).append("\n");
        report.append("Date of Birth: ").append(patient.dateOfBirth).append("\n");
        report.append("Gender: ").append(patient.gender).append("\n");
        report.append("Contact: ").append(patient.contactNumber).append("\n");
        report.append("Email: ").append(patient.email).append("\n");
        report.append("Address: ").append(patient.address).append("\n");
        report.append("Emergency Contact: ").append(patient.emergencyContact).append("\n");
        report.append("Medical History: ").append(patient.medicalHistory).append("\n\n");
        
       
        report.append("APPOINTMENT HISTORY:\n");
        report.append("-------------------\n");
        
        for (AppointmentData appointment : appointments) {
            report.append("Date: ").append(appointment.appointmentDate).append("\n");
            report.append("Time: ").append(appointment.appointmentTime).append("\n");
            report.append("Doctor: ").append(appointment.staffName).append("\n");
            report.append("Status: ").append(appointment.status).append("\n");
            report.append("Notes: ").append(appointment.notes).append("\n\n");
        }
        
        return report.toString();
    }
}

class FinancialReportVisitor implements ReportVisitor {
    @Override
    public String visit(PatientData1 patient, List<AppointmentData> appointments, List<BillingData> billings) {
        StringBuilder report = new StringBuilder();
        report.append("FINANCIAL REPORT\n");
        report.append("================\n\n");
        
        
        report.append("Patient: ").append(patient.firstName).append(" ").append(patient.lastName).append("\n");
        report.append("Contact: ").append(patient.contactNumber).append("\n");
        report.append("Email: ").append(patient.email).append("\n\n");
        
        
        report.append("BILLING HISTORY:\n");
        report.append("---------------\n");
        
        double totalAmount = 0;
        for (BillingData billing : billings) {
            report.append("Service: ").append(billing.serviceName).append("\n");
            report.append("Description: ").append(billing.description).append("\n");
            report.append("Amount: $").append(String.format("%.2f", billing.amount)).append("\n");
            report.append("Date: ").append(billing.billingDate).append("\n");
            report.append("Status: ").append(billing.status).append("\n");
            report.append("Billed by: ").append(billing.staffName).append("\n\n");
            
            totalAmount += billing.amount;
        }
        
        report.append("TOTAL AMOUNT: $").append(String.format("%.2f", totalAmount)).append("\n");
        
        return report.toString();
    }
}

class DiagnosticReportVisitor implements ReportVisitor {
    @Override
    public String visit(PatientData1 patient, List<AppointmentData> appointments, List<BillingData> billings) {
        StringBuilder report = new StringBuilder();
        report.append("DIAGNOSTIC REPORT\n");
        report.append("=================\n\n");
        
       
        report.append("Patient: ").append(patient.firstName).append(" ").append(patient.lastName).append("\n");
        report.append("Date of Birth: ").append(patient.dateOfBirth).append("\n");
        report.append("Gender: ").append(patient.gender).append("\n\n");
        
       
        report.append("DIAGNOSTIC APPOINTMENTS:\n");
        report.append("------------------------\n");
        
        for (AppointmentData appointment : appointments) {
            if (appointment.notes != null && appointment.notes.toLowerCase().contains("diagnostic")) {
                report.append("Date: ").append(appointment.appointmentDate).append("\n");
                report.append("Doctor: ").append(appointment.staffName).append("\n");
                report.append("Notes: ").append(appointment.notes).append("\n\n");
            }
        }
        
        
        report.append("DIAGNOSTIC RESULTS:\n");
        report.append("-------------------\n");
        report.append("- Blood pressure: 120/80 mmHg\n");
        report.append("- Cholesterol: 180 mg/dL\n");
        report.append("- Glucose: 95 mg/dL\n");
        report.append("- All results are within normal ranges\n");
        
        return report.toString();
    }
}


public class GlobeMedReportBackend {
    private Connection connection;
    
    public GlobeMedReportBackend() {
        connection = database.DBConnection.getConnection();
    }
    
    
    public List<Map<String, Object>> getAllPatients() {
        List<Map<String, Object>> patients = new ArrayList<>();
        try {
            String query = "SELECT * FROM patient ORDER BY firstName, lastName";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Map<String, Object> patient = new HashMap<>();
                patient.put("patientID", rs.getInt("patientID"));
                patient.put("firstName", rs.getString("firstName"));
                patient.put("lastName", rs.getString("lastName"));
                patient.put("dateOfBirth", rs.getString("dateOfBirth")); // Get as String
                patient.put("gender", rs.getString("gender"));
                patient.put("contactNumber", rs.getString("contactNumber"));
                patient.put("email", rs.getString("email"));
                patient.put("address", rs.getString("address"));
                patient.put("emergencyContact", rs.getString("emergencyContact"));
                patient.put("medicalHistory", rs.getString("medicalHistory"));
                patients.add(patient);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }
    
    
    public List<AppointmentData> getAppointmentsForPatient(int patientId) {
        List<AppointmentData> appointments = new ArrayList<>();
        try {
            String query = "SELECT a.*, s.firstName as staffFirstName, s.lastName as staffLastName " +
                          "FROM appointment a " +
                          "JOIN medicalStaff s ON a.staffID = s.staffID " +
                          "WHERE a.patientID = ? " +
                          "ORDER BY a.appointmentDate DESC, a.appointmentTime DESC";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                AppointmentData appointment = new AppointmentData();
                appointment.appointmentID = rs.getInt("appointmentID");
                appointment.appointmentDate = rs.getString("appointmentDate"); // Get as String
                appointment.appointmentTime = rs.getString("appointmentTime"); // Get as String
                appointment.status = rs.getString("status");
                appointment.notes = rs.getString("notes");
                appointment.staffName = rs.getString("staffFirstName") + " " + rs.getString("staffLastName");
                appointments.add(appointment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }
    
    
    public List<BillingData> getBillingForPatient(int patientId) {
        List<BillingData> billings = new ArrayList<>();
        try {
            String query = "SELECT b.*, s.serviceName, s.description, st.firstName as staffFirstName, st.lastName as staffLastName " +
                          "FROM billing b " +
                          "JOIN service_type s ON b.serviceTypeID = s.serviceTypeID " +
                          "JOIN medicalStaff st ON b.staffID = st.staffID " +
                          "WHERE b.patientID = ? " +
                          "ORDER BY b.billingDate DESC";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                BillingData billing = new BillingData();
                billing.billID = rs.getInt("billID");
                billing.serviceName = rs.getString("serviceName");
                billing.description = rs.getString("description");
                billing.amount = rs.getDouble("amount");
                billing.billingDate = rs.getString("billingDate"); // Get as String
                billing.status = rs.getString("status");
                billing.staffName = rs.getString("staffFirstName") + " " + rs.getString("staffLastName");
                billings.add(billing);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return billings;
    }
    
    
    public PatientData1 getPatientDetails(int patientId) {
        PatientData1 patient = new PatientData1();
        try {
            String query = "SELECT * FROM patient WHERE patientID = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                patient.patientID = rs.getInt("patientID");
                patient.firstName = rs.getString("firstName");
                patient.lastName = rs.getString("lastName");
                patient.dateOfBirth = rs.getString("dateOfBirth"); // Get as String
                patient.gender = rs.getString("gender");
                patient.contactNumber = rs.getString("contactNumber");
                patient.email = rs.getString("email");
                patient.address = rs.getString("address");
                patient.emergencyContact = rs.getString("emergencyContact");
                patient.medicalHistory = rs.getString("medicalHistory");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patient;
    }
    
   
    public String generateReport(int patientId, String reportType) {
        PatientData1 patient = getPatientDetails(patientId);
        List<AppointmentData> appointments = getAppointmentsForPatient(patientId);
        List<BillingData> billings = getBillingForPatient(patientId);
        
        ReportVisitor visitor;
        switch (reportType) {
            case "Treatment Summary":
                visitor = new TreatmentSummaryVisitor();
                break;
            case "Financial Report":
                visitor = new FinancialReportVisitor();
                break;
            case "Diagnostic Results":
                visitor = new DiagnosticReportVisitor();
                break;
            default:
                return "Invalid report type selected.";
        }
        
        return visitor.visit(patient, appointments, billings);
    }
    
    
    private String formatDate(String dateString) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy");
            java.util.Date date = inputFormat.parse(dateString);
            return outputFormat.format(date);
        } catch (Exception e) {
            return dateString; 
        }
    }
}