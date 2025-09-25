package backend;

import database.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class BillingInsuranceSystemBackend {
    private Connection connection;
    
    public BillingInsuranceSystemBackend() {
        this.connection = DBConnection.getConnection();
    }
    
    
    public void loadPatients(JComboBox<String> patientComboBox) {
        try {
            patientComboBox.removeAllItems();
            String query = "SELECT patientID, firstName, lastName FROM patient ORDER BY firstName";
            PreparedStatement pst = connection.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                String patientInfo = rs.getInt("patientID") + " (" + rs.getString("firstName") + " " + rs.getString("lastName") + ")";
                patientComboBox.addItem(patientInfo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading patients: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    public void loadServiceTypes(JComboBox<String> serviceComboBox) {
        try {
            serviceComboBox.removeAllItems();
            String query = "SELECT serviceTypeID, serviceName FROM service_type ORDER BY serviceName";
            PreparedStatement pst = connection.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                String serviceInfo = rs.getInt("serviceTypeID") + " - " + rs.getString("serviceName");
                serviceComboBox.addItem(serviceInfo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading service types: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
   
    public void loadInsuranceProviders(JComboBox<String> insuranceComboBox) {
        insuranceComboBox.removeAllItems();
        insuranceComboBox.addItem("None");
        insuranceComboBox.addItem("Provider A");
        insuranceComboBox.addItem("Provider B");
        insuranceComboBox.addItem("Provider C");
    }
    
    
    public boolean createBill(String patientInfo, String serviceInfo, String amount, String insuranceProvider) {
        try {
            
            int patientID = Integer.parseInt(patientInfo.split(" ")[0]);
            
            
            int serviceTypeID = Integer.parseInt(serviceInfo.split(" - ")[0]);
            
           
            int staffID = 1;
            
            double billAmount = Double.parseDouble(amount);
            
            
            String status = "None".equals(insuranceProvider) ? "Pending" : "Insurance Claim";
            
            String query = "INSERT INTO billing (patientID, staffID, serviceTypeID, amount, billingDate, status) " +
                          "VALUES (?, ?, ?, ?, CURDATE(), ?)";
            
            PreparedStatement pst = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            pst.setInt(1, patientID);
            pst.setInt(2, staffID);
            pst.setInt(3, serviceTypeID);
            pst.setDouble(4, billAmount);
            pst.setString(5, status);
            
            int rowsAffected = pst.executeUpdate();
            
            if (rowsAffected > 0) {
                
                if ("Insurance Claim".equals(status)) {
                    ResultSet generatedKeys = pst.getGeneratedKeys();
                    if (generatedKeys.next()) {
                        int billID = generatedKeys.getInt(1);
                        createInsuranceClaim(billID, insuranceProvider, billAmount);
                    }
                }
                return true;
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error creating bill: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }
    
    
    private void createInsuranceClaim(int billID, String insuranceProvider, double claimAmount) {
        try {
            String query = "INSERT INTO insurance_claims (billID, insuranceProvider, claimAmount, submissionDate, status) " +
                          "VALUES (?, ?, ?, CURDATE(), 'Submitted')";
            
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setInt(1, billID);
            pst.setString(2, insuranceProvider);
            pst.setDouble(3, claimAmount);
            
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error creating insurance claim: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    public void loadBills(JTable table) {
        try {
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0); 
            
            String query = "SELECT b.billID, p.patientID, p.firstName, p.lastName, st.serviceName, " +
                          "b.amount, ic.insuranceProvider, b.status " +
                          "FROM billing b " +
                          "JOIN patient p ON b.patientID = p.patientID " +
                          "JOIN service_type st ON b.serviceTypeID = st.serviceTypeID " +
                          "LEFT JOIN insurance_claims ic ON b.billID = ic.billID " +
                          "ORDER BY b.billID DESC";
            
            PreparedStatement pst = connection.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                String patientInfo = rs.getInt("patientID") + " (" + rs.getString("firstName") + " " + rs.getString("lastName") + ")";
                String insuranceProvider = rs.getString("insuranceProvider");
                if (insuranceProvider == null) insuranceProvider = "None";
                
                model.addRow(new Object[]{
                    rs.getInt("billID"),
                    patientInfo,
                    rs.getString("serviceName"),
                    "$" + rs.getDouble("amount"),
                    insuranceProvider,
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading bills: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    public boolean processInsuranceClaim(int billID) {
        try {
            
            String query = "SELECT claimID FROM insurance_claims WHERE billID = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setInt(1, billID);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                int claimID = rs.getInt("claimID");
                
                
                InsuranceClaimProcessor processor = new InsuranceClaimProcessor();
                boolean processed = processor.processClaim(claimID);
                
                if (processed) {
                    
                    updateClaimStatus(claimID, "Approved");
                    
                    
                    updateBillStatus(billID, "Paid");
                    
                    return true;
                } else {
                    
                    updateClaimStatus(claimID, "Rejected");
                    
                    return false;
                }
            } else {
                JOptionPane.showMessageDialog(null, "No insurance claim found for this bill.", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error processing insurance claim: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    
    private void updateClaimStatus(int claimID, String status) {
        try {
            String query = "UPDATE insurance_claims SET status = ?, approvalDate = CURDATE() WHERE claimID = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, status);
            pst.setInt(2, claimID);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    
    private void updateBillStatus(int billID, String status) {
        try {
            String query = "UPDATE billing SET status = ? WHERE billID = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, status);
            pst.setInt(2, billID);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
  
    public String getBillDetails(int billID) {
        try {
            String query = "SELECT b.billID, p.patientID, p.firstName, p.lastName, p.contactNumber, " +
                          "st.serviceName, st.description, b.amount, b.billingDate, b.status, " +
                          "ic.insuranceProvider, ic.claimAmount, ic.submissionDate, ic.status as claimStatus " +
                          "FROM billing b " +
                          "JOIN patient p ON b.patientID = p.patientID " +
                          "JOIN service_type st ON b.serviceTypeID = st.serviceTypeID " +
                          "LEFT JOIN insurance_claims ic ON b.billID = ic.billID " +
                          "WHERE b.billID = ?";
            
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setInt(1, billID);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                StringBuilder details = new StringBuilder();
                details.append("Bill ID: ").append(rs.getInt("billID")).append("\n");
                details.append("Patient: ").append(rs.getString("firstName")).append(" ").append(rs.getString("lastName")).append("\n");
                details.append("Patient ID: ").append(rs.getInt("patientID")).append("\n");
                details.append("Contact: ").append(rs.getString("contactNumber")).append("\n");
                details.append("Service: ").append(rs.getString("serviceName")).append("\n");
                details.append("Description: ").append(rs.getString("description")).append("\n");
                details.append("Amount: $").append(rs.getDouble("amount")).append("\n");
                details.append("Billing Date: ").append(rs.getDate("billingDate")).append("\n");
                details.append("Status: ").append(rs.getString("status")).append("\n");
                
                if (rs.getString("insuranceProvider") != null) {
                    details.append("Insurance Provider: ").append(rs.getString("insuranceProvider")).append("\n");
                    details.append("Claim Amount: $").append(rs.getDouble("claimAmount")).append("\n");
                    details.append("Submission Date: ").append(rs.getDate("submissionDate")).append("\n");
                    details.append("Claim Status: ").append(rs.getString("claimStatus")).append("\n");
                }
                
                return details.toString();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error retrieving bill details: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return "No details found for bill ID: " + billID;
    }
}




abstract class ClaimHandler {
    protected ClaimHandler nextHandler;
    
    public void setNextHandler(ClaimHandler nextHandler) {
        this.nextHandler = nextHandler;
    }
    
    public abstract boolean processClaim(int claimID);
}


class ValidationHandler extends ClaimHandler {
    @Override
    public boolean processClaim(int claimID) {
        System.out.println("Validating claim: " + claimID);
       
        boolean isValid = Math.random() > 0.2; 
        
        if (isValid) {
            System.out.println("Validation passed for claim: " + claimID);
            
            recordApprovalHistory(claimID, "Validation", "Pass", "Claim validated successfully");
            
            if (nextHandler != null) {
                return nextHandler.processClaim(claimID);
            }
            return true;
        } else {
            System.out.println("Validation failed for claim: " + claimID);
            recordApprovalHistory(claimID, "Validation", "Fail", "Claim validation failed");
            return false;
        }
    }
    
    private void recordApprovalHistory(int claimID, String handlerType, String result, String notes) {
        try {
            Connection connection = DBConnection.getConnection();
            String query = "INSERT INTO claim_approval_history (claimID, handlerType, handlerResult, notes) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setInt(1, claimID);
            pst.setString(2, handlerType);
            pst.setString(3, result);
            pst.setString(4, notes);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

class InsuranceVerificationHandler extends ClaimHandler {
    @Override
    public boolean processClaim(int claimID) {
        System.out.println("Verifying insurance for claim: " + claimID);
        
        boolean isVerified = Math.random() > 0.3; 
        
        if (isVerified) {
            System.out.println("Insurance verification passed for claim: " + claimID);
            recordApprovalHistory(claimID, "Verification", "Pass", "Insurance verified successfully");
            
            if (nextHandler != null) {
                return nextHandler.processClaim(claimID);
            }
            return true;
        } else {
            System.out.println("Insurance verification failed for claim: " + claimID);
            recordApprovalHistory(claimID, "Verification", "Fail", "Insurance verification failed");
            return false;
        }
    }
    
    private void recordApprovalHistory(int claimID, String handlerType, String result, String notes) {
        try {
            Connection connection = DBConnection.getConnection();
            String query = "INSERT INTO claim_approval_history (claimID, handlerType, handlerResult, notes) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setInt(1, claimID);
            pst.setString(2, handlerType);
            pst.setString(3, result);
            pst.setString(4, notes);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

class ApprovalHandler extends ClaimHandler {
    @Override
    public boolean processClaim(int claimID) {
        System.out.println("Approving claim: " + claimID);
       
        boolean isApproved = Math.random() > 0.1; 
        
        if (isApproved) {
            System.out.println("Claim approved: " + claimID);
            recordApprovalHistory(claimID, "Approval", "Pass", "Claim approved");
            return true;
        } else {
            System.out.println("Claim rejected: " + claimID);
            recordApprovalHistory(claimID, "Approval", "Fail", "Claim rejected");
            return false;
        }
    }
    
    private void recordApprovalHistory(int claimID, String handlerType, String result, String notes) {
        try {
            Connection connection = DBConnection.getConnection();
            String query = "INSERT INTO claim_approval_history (claimID, handlerType, handlerResult, notes) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setInt(1, claimID);
            pst.setString(2, handlerType);
            pst.setString(3, result);
            pst.setString(4, notes);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}


class InsuranceClaimProcessor {
    public boolean processClaim(int claimID) {
      
        ClaimHandler validation = new ValidationHandler();
        ClaimHandler verification = new InsuranceVerificationHandler();
        ClaimHandler approval = new ApprovalHandler();
        
        validation.setNextHandler(verification);
        verification.setNextHandler(approval);
        
        
        return validation.processClaim(claimID);
    }
}