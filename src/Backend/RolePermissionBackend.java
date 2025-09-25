package backend;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JComboBox;

public class RolePermissionBackend {
    private Connection conn;
    
    public RolePermissionBackend() {
        conn = DBConnection.getConnection();
    }
    
       public void loadStaffMembers(JComboBox<String> comboBox) {
        String sql = "SELECT staffID, firstName, lastName, staffTypeName " +
                     "FROM medicalStaff ms " +
                     "JOIN medicalStaffType mst ON ms.staffTypeID = mst.staffTypeID";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            comboBox.removeAllItems();
            while (rs.next()) {
                String staffInfo = rs.getString("firstName") + " " + 
                                 rs.getString("lastName") + " (" + 
                                 rs.getString("staffTypeName") + ")";
                comboBox.addItem(staffInfo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    
    public void loadPermissions(JComboBox<String> comboBox) {
        String sql = "SELECT permission_name, description FROM permission ORDER BY permission_name";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            comboBox.removeAllItems();
            while (rs.next()) {
                String permissionInfo = rs.getString("permission_name") + " - " + 
                                       rs.getString("description");
                comboBox.addItem(permissionInfo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    
    public String checkPermission(String staffInfo, String permissionInfo) {
        
        String permission = permissionInfo.substring(0, permissionInfo.indexOf(" - "));
        
       
        int staffId = extractStaffId(staffInfo);
        if (staffId == -1) {
            return "Error: Could not identify staff member.";
        }
        
      
        String role = getStaffRole(staffId);
        if (role == null) {
            return "Error: Could not determine staff role.";
        }
        
       
        String description = getPermissionDescription(permission);
        
        
        PermissionChain chain = new PermissionChain();
        boolean hasPermission = chain.checkPermission(permission, role);
        
        
        StringBuilder result = new StringBuilder();
        result.append("Staff: ").append(staffInfo).append("\n");
        result.append("Permission: ").append(permission).append("\n");
        result.append("Description: ").append(description).append("\n");
        result.append("Access: ").append(hasPermission ? "GRANTED" : "DENIED");
        
        return result.toString();
    }
    
    
    private int extractStaffId(String staffInfo) {
        String sql = "SELECT staffID FROM medicalStaff WHERE CONCAT(firstName, ' ', lastName) LIKE ?";
        String name = staffInfo.substring(0, staffInfo.indexOf(" ("));
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name + "%");
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("staffID");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return -1;
    }
    
    
    private String getStaffRole(int staffId) {
        String sql = "SELECT staffTypeName FROM medicalStaff ms " +
                     "JOIN medicalStaffType mst ON ms.staffTypeID = mst.staffTypeID " +
                     "WHERE ms.staffID = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, staffId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("staffTypeName");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    
    private String getPermissionDescription(String permission) {
        String sql = "SELECT description FROM permission WHERE permission_name = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, permission);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("description");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return "No description available";
    }
}


class PermissionChain {
    private PermissionHandler chain;
    
    public PermissionChain() {
        
        PermissionHandler doctorHandler = new DoctorHandler();
        PermissionHandler nurseHandler = new NurseHandler();
        PermissionHandler adminHandler = new AdminHandler();
        PermissionHandler pharmacistHandler = new PharmacistHandler();
        
        
        doctorHandler.setNextHandler(nurseHandler);
        nurseHandler.setNextHandler(adminHandler);
        adminHandler.setNextHandler(pharmacistHandler);
        
        this.chain = doctorHandler;
    }
    
    public boolean checkPermission(String permission, String role) {
        return chain.handleRequest(permission, role);
    }
}


interface PermissionHandler {
    boolean handleRequest(String permission, String role);
    void setNextHandler(PermissionHandler nextHandler);
}


class DoctorHandler implements PermissionHandler {
    private PermissionHandler nextHandler;
    private String[] allowedPermissions = {"view_patient_records", "prescribe_medication", "schedule_appointment"};
    
    @Override
    public boolean handleRequest(String permission, String role) {
        if (role.equals("Doctor")) {
            for (String allowed : allowedPermissions) {
                if (allowed.equals(permission)) {
                    return true;
                }
            }
            return false;
        } else if (nextHandler != null) {
            return nextHandler.handleRequest(permission, role);
        }
        return false;
    }
    
    @Override
    public void setNextHandler(PermissionHandler nextHandler) {
        this.nextHandler = nextHandler;
    }
}

class NurseHandler implements PermissionHandler {
    private PermissionHandler nextHandler;
    private String[] allowedPermissions = {"view_patient_records", "schedule_appointment", "update_vitals"};
    
    @Override
    public boolean handleRequest(String permission, String role) {
        if (role.equals("Nurse")) {
            for (String allowed : allowedPermissions) {
                if (allowed.equals(permission)) {
                    return true;
                }
            }
            return false;
        } else if (nextHandler != null) {
            return nextHandler.handleRequest(permission, role);
        }
        return false;
    }
    
    @Override
    public void setNextHandler(PermissionHandler nextHandler) {
        this.nextHandler = nextHandler;
    }
}

class AdminHandler implements PermissionHandler {
    private PermissionHandler nextHandler;
    private String[] allowedPermissions = {"manage_staff", "generate_reports", "view_billing"};
    
    @Override
    public boolean handleRequest(String permission, String role) {
        if (role.equals("Admin")) {
            for (String allowed : allowedPermissions) {
                if (allowed.equals(permission)) {
                    return true;
                }
            }
            return false;
        } else if (nextHandler != null) {
            return nextHandler.handleRequest(permission, role);
        }
        return false;
    }
    
    @Override
    public void setNextHandler(PermissionHandler nextHandler) {
        this.nextHandler = nextHandler;
    }
}

class PharmacistHandler implements PermissionHandler {
    private PermissionHandler nextHandler;
    private String[] allowedPermissions = {"view_patient_records", "dispense_medication"};
    
    @Override
    public boolean handleRequest(String permission, String role) {
        if (role.equals("Pharmacist")) {
            for (String allowed : allowedPermissions) {
                if (allowed.equals(permission)) {
                    return true;
                }
            }
            return false;
        } else if (nextHandler != null) {
            return nextHandler.handleRequest(permission, role);
        }
        return false;
    }
    
    @Override
    public void setNextHandler(PermissionHandler nextHandler) {
        this.nextHandler = nextHandler;
    }
}