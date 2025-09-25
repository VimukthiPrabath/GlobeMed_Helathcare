package Backend;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class SignInBackend {
    private String username;
    private String password;
    
    public SignInBackend(String username, String password) {
        this.username = username;
        this.password = password;
    }
    
    public boolean authenticate() {
        Connection conn = DBConnection.getConnection();
        String query = "SELECT ms.staffID, ms.firstName, ms.lastName, mst.staffTypeName " +
                      "FROM medicalStaff ms " +
                      "JOIN medicalStaffType mst ON ms.staffTypeID = mst.staffTypeID " +
                      "WHERE username = ? AND password = ?";
        
        try {
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password); 
            
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
               
                UserSession.setStaffID(rs.getInt("staffID"));
                UserSession.setFirstName(rs.getString("firstName"));
                UserSession.setLastName(rs.getString("lastName"));
                UserSession.setStaffType(rs.getString("staffTypeName"));
                
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Invalid username or password", "Login Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}