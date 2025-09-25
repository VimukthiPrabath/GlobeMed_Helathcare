package backend;

import java.util.Base64;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class GlobeMedSecurityBackend {
    
    
    public static class Patient {
        private int id;
        private String name;
        private String sensitiveData;
        private String billingData;
        
        public Patient(int id, String name, String sensitiveData, String billingData) {
            this.id = id;
            this.name = name;
            this.sensitiveData = sensitiveData;
            this.billingData = billingData;
        }
        
        public int getId() { return id; }
        public String getName() { return name; }
        public String getSensitiveData() { return sensitiveData; }
        public String getBillingData() { return billingData; }
        
        public void setSensitiveData(String data) { this.sensitiveData = data; }
        public void setBillingData(String data) { this.billingData = data; }
        
        @Override
        public String toString() {
            return name + " (ID: " + id + ")";
        }
    }
    
   
    public static class SecurityLogger {
        private static StringBuilder log = new StringBuilder();
        
        public static void log(String message) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String logEntry = "[" + timestamp + "] " + message + "\n";
            log.append(logEntry);
            System.out.print(logEntry);
        }
        
        public static String getLog() {
            return log.toString();
        }
        
        public static void clearLog() {
            log = new StringBuilder();
        }
    }
    
    private List<Patient> patients;
    private String currentRole;
    
    public GlobeMedSecurityBackend() {
        this.patients = new ArrayList<>();
        this.currentRole = "Admin"; // Default role
        initializeSampleData();
    }
    
    
    private void initializeSampleData() {
        
        patients.add(new Patient(1, "John Doe", 
            encryptData("Diagnosis: Hypertension\nMedications: Lisinopril 10mg\nAllergies: None\nBlood Type: A+"),
            encryptData("Consultation: $150\nLab Tests: $200\nMedication: $50\nTotal: $400\nInsurance: Covered 80%")
        ));
        
        patients.add(new Patient(2, "Jane Smith", 
            encryptData("Diagnosis: Diabetes Type 2\nMedications: Metformin 500mg\nAllergies: Penicillin\nBlood Type: O-"),
            encryptData("Consultation: $150\nMedication: $75\nTotal: $225\nInsurance: Covered 90%")
        ));
        
        patients.add(new Patient(3, "Robert Johnson", 
            encryptData("Diagnosis: Asthma\nMedications: Albuterol Inhaler\nAllergies: Dust\nBlood Type: B+"),
            encryptData("Consultation: $150\nX-Ray: $100\nTotal: $250\nInsurance: Covered 70%")
        ));
        
        patients.add(new Patient(4, "Sarah Williams", 
            encryptData("Diagnosis: Migraine\nMedications: Sumatriptan 50mg\nAllergies: None\nBlood Type: AB+"),
            encryptData("Consultation: $150\nMRI: $500\nMedication: $80\nTotal: $730\nInsurance: Covered 60%")
        ));
    }
    
    
    public String encryptData(String data) {
        return Base64.getEncoder().encodeToString(data.getBytes());
    }
    
    
    public String decryptData(String encryptedData) {
        try {
            return new String(Base64.getDecoder().decode(encryptedData));
        } catch (IllegalArgumentException e) {
            return "DECRYPTION ERROR: Invalid Base64 data";
        }
    }
    
    
    public List<Patient> getPatients() {
        return patients;
    }
    
    
    public String[] getPatientNames() {
        String[] names = new String[patients.size()];
        for (int i = 0; i < patients.size(); i++) {
            names[i] = patients.get(i).toString();
        }
        return names;
    }
    
    
    public Patient getPatientByIndex(int index) {
        if (index >= 0 && index < patients.size()) {
            return patients.get(index);
        }
        return null;
    }
    
    
    public void setCurrentRole(String role) {
        this.currentRole = role;
        SecurityLogger.log("User role changed to: " + role);
    }
    
   
    public String getCurrentRole() {
        return currentRole;
    }
    
    
    public boolean canDecryptPatientData() {
        return "Doctor".equals(currentRole) || "Nurse".equals(currentRole);
    }
    
    
    public boolean canDecryptBillingData() {
        return "Admin".equals(currentRole) || "Nurse".equals(currentRole);
    }
    
   
    public String decryptPatientData(String encryptedData) {
        if (!canDecryptPatientData()) {
            SecurityLogger.log("ACCESS DENIED: Role " + currentRole + " cannot decrypt patient data");
            return "ACCESS DENIED: Your role does not have permission to decrypt patient data";
        }
        
        try {
            String result = decryptData(encryptedData);
            SecurityLogger.log("Patient data decrypted by role: " + currentRole);
            return result;
        } catch (Exception e) {
            SecurityLogger.log("ERROR decrypting patient data: " + e.getMessage());
            return "ERROR: " + e.getMessage();
        }
    }
    
    
    public String decryptBillingData(String encryptedData) {
        if (!canDecryptBillingData()) {
            SecurityLogger.log("ACCESS DENIED: Role " + currentRole + " cannot decrypt billing data");
            return "ACCESS DENIED: Your role does not have permission to decrypt billing data";
        }
        
        try {
            String result = decryptData(encryptedData);
            SecurityLogger.log("Billing data decrypted by role: " + currentRole);
            return result;
        } catch (Exception e) {
            SecurityLogger.log("ERROR decrypting billing data: " + e.getMessage());
            return "ERROR: " + e.getMessage();
        }
    }
    
    
    public String getSecurityLog() {
        return SecurityLogger.getLog();
    }
    
    
    public void clearSecurityLog() {
        SecurityLogger.clearLog();
    }
    
   
    public String[] getRoleOptions() {
        return new String[]{"Admin", "Doctor", "Nurse", "Receptionist"};
    }
    
    
    public String getAccessDescription() {
        switch (currentRole) {
            case "Admin":
                return "Can decrypt billing data only";
            case "Doctor":
                return "Can decrypt patient data only";
            case "Nurse":
                return "Can decrypt both patient and billing data";
            case "Receptionist":
                return "View only access, cannot decrypt any data";
            default:
                return "Unknown role";
        }
    }
}