package Backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DBConnection;

public class AppointmentScheduleBackend {
    
    
    public interface AppointmentMediator {
        boolean scheduleAppointment(int patientID, int staffID, String date, String time);
        boolean cancelAppointment(int appointmentID);
        List<Appointment> getAllAppointments();
        List<Appointment> getAppointmentsByPatient(int patientID);
        List<Appointment> getAppointmentsByStaff(int staffID);
        boolean isSlotAvailable(int staffID, String date, String time);
    }
    
    
    public class AppointmentMediatorImpl implements AppointmentMediator {
        @Override
        public boolean scheduleAppointment(int patientID, int staffID, String date, String time) {
            String sql = "INSERT INTO appointment (patientID, staffID, appointmentDate, appointmentTime, status) VALUES (?, ?, ?, ?, 'Scheduled')";
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, patientID);
                pstmt.setInt(2, staffID);
                pstmt.setDate(3, Date.valueOf(date));
                pstmt.setTime(4, Time.valueOf(time));
                pstmt.executeUpdate();
                return true;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }
        
        @Override
        public boolean cancelAppointment(int appointmentID) {
            String sql = "UPDATE appointment SET status = 'Cancelled' WHERE appointmentID = ?";
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, appointmentID);
                pstmt.executeUpdate();
                return true;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }
        
        @Override
        public List<Appointment> getAllAppointments() {
            List<Appointment> appointments = new ArrayList<>();
            String sql = "SELECT a.*, p.firstName as patientFirstName, p.lastName as patientLastName, " +
                         "s.firstName as staffFirstName, s.lastName as staffLastName " +
                         "FROM appointment a " +
                         "JOIN patient p ON a.patientID = p.patientID " +
                         "JOIN medicalStaff s ON a.staffID = s.staffID " +
                         "ORDER BY a.appointmentDate, a.appointmentTime";
            
            try (Connection connection = DBConnection.getConnection();
                 Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    Appointment appointment = new Appointment();
                    appointment.setAppointmentID(rs.getInt("appointmentID"));
                    appointment.setPatientID(rs.getInt("patientID"));
                    appointment.setStaffID(rs.getInt("staffID"));
                    appointment.setAppointmentDate(rs.getDate("appointmentDate"));
                    appointment.setAppointmentTime(rs.getTime("appointmentTime"));
                    appointment.setStatus(rs.getString("status"));
                    appointment.setPatientName(rs.getString("patientFirstName") + " " + rs.getString("patientLastName"));
                    appointment.setStaffName(rs.getString("staffFirstName") + " " + rs.getString("staffLastName"));
                    appointments.add(appointment);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return appointments;
        }
        
        @Override
        public List<Appointment> getAppointmentsByPatient(int patientID) {
            List<Appointment> appointments = new ArrayList<>();
            String sql = "SELECT a.*, p.firstName as patientFirstName, p.lastName as patientLastName, " +
                         "s.firstName as staffFirstName, s.lastName as staffLastName " +
                         "FROM appointment a " +
                         "JOIN patient p ON a.patientID = p.patientID " +
                         "JOIN medicalStaff s ON a.staffID = s.staffID " +
                         "WHERE a.patientID = ? " +
                         "ORDER BY a.appointmentDate, a.appointmentTime";
            
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, patientID);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    Appointment appointment = new Appointment();
                    appointment.setAppointmentID(rs.getInt("appointmentID"));
                    appointment.setPatientID(rs.getInt("patientID"));
                    appointment.setStaffID(rs.getInt("staffID"));
                    appointment.setAppointmentDate(rs.getDate("appointmentDate"));
                    appointment.setAppointmentTime(rs.getTime("appointmentTime"));
                    appointment.setStatus(rs.getString("status"));
                    appointment.setPatientName(rs.getString("patientFirstName") + " " + rs.getString("patientLastName"));
                    appointment.setStaffName(rs.getString("staffFirstName") + " " + rs.getString("staffLastName"));
                    appointments.add(appointment);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return appointments;
        }
        
        @Override
        public List<Appointment> getAppointmentsByStaff(int staffID) {
            List<Appointment> appointments = new ArrayList<>();
            String sql = "SELECT a.*, p.firstName as patientFirstName, p.lastName as patientLastName, " +
                         "s.firstName as staffFirstName, s.lastName as staffLastName " +
                         "FROM appointment a " +
                         "JOIN patient p ON a.patientID = p.patientID " +
                         "JOIN medicalStaff s ON a.staffID = s.staffID " +
                         "WHERE a.staffID = ? " +
                         "ORDER BY a.appointmentDate, a.appointmentTime";
            
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, staffID);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    Appointment appointment = new Appointment();
                    appointment.setAppointmentID(rs.getInt("appointmentID"));
                    appointment.setPatientID(rs.getInt("patientID"));
                    appointment.setStaffID(rs.getInt("staffID"));
                    appointment.setAppointmentDate(rs.getDate("appointmentDate"));
                    appointment.setAppointmentTime(rs.getTime("appointmentTime"));
                    appointment.setStatus(rs.getString("status"));
                    appointment.setPatientName(rs.getString("patientFirstName") + " " + rs.getString("patientLastName"));
                    appointment.setStaffName(rs.getString("staffFirstName") + " " + rs.getString("staffLastName"));
                    appointments.add(appointment);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return appointments;
        }
        
        @Override
        public boolean isSlotAvailable(int staffID, String date, String time) {
            String sql = "SELECT COUNT(*) FROM appointment WHERE staffID = ? AND appointmentDate = ? AND appointmentTime = ? AND status != 'Cancelled'";
            
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, staffID);
                pstmt.setDate(2, Date.valueOf(date));
                pstmt.setTime(3, Time.valueOf(time));
                
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return false;
        }
    }
    
    
    public class Appointment {
        private int appointmentID;
        private int patientID;
        private int staffID;
        private Date appointmentDate;
        private Time appointmentTime;
        private String status;
        private String patientName;
        private String staffName;
        
        
        public int getAppointmentID() { return appointmentID; }
        public void setAppointmentID(int appointmentID) { this.appointmentID = appointmentID; }
        
        public int getPatientID() { return patientID; }
        public void setPatientID(int patientID) { this.patientID = patientID; }
        
        public int getStaffID() { return staffID; }
        public void setStaffID(int staffID) { this.staffID = staffID; }
        
        public Date getAppointmentDate() { return appointmentDate; }
        public void setAppointmentDate(Date appointmentDate) { this.appointmentDate = appointmentDate; }
        
        public Time getAppointmentTime() { return appointmentTime; }
        public void setAppointmentTime(Time appointmentTime) { this.appointmentTime = appointmentTime; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getPatientName() { return patientName; }
        public void setPatientName(String patientName) { this.patientName = patientName; }
        
        public String getStaffName() { return staffName; }
        public void setStaffName(String staffName) { this.staffName = staffName; }
    }
    
    // Methods to get all patients and medical staff for comboboxes
    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patient ORDER BY firstName, lastName";
        
        try (Connection connection = DBConnection.getConnection();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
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
        }
        return patients;
    }
    
    public List<MedicalStaff> getAllMedicalStaff() {
    List<MedicalStaff> staffList = new ArrayList<>();
    
    
    String sql = "SELECT ms.*, mst.staffTypeName FROM medicalStaff ms " +
                 "JOIN medicalStaffType mst ON ms.staffTypeID = mst.staffTypeID " +
                 "WHERE mst.staffTypeName = 'Doctor' " +  
                 "ORDER BY ms.firstName, ms.lastName";
    
    try (Connection connection = DBConnection.getConnection();
         Statement stmt = connection.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {
        
        while (rs.next()) {
            MedicalStaff staff = new MedicalStaff();
            staff.setStaffID(rs.getInt("staffID"));
            staff.setFirstName(rs.getString("firstName"));
            staff.setLastName(rs.getString("lastName"));
            staff.setEmail(rs.getString("email"));
            staff.setPhone(rs.getString("phone"));
            staff.setStaffTypeID(rs.getInt("staffTypeID"));
            staff.setHireDate(rs.getString("hireDate"));
            staff.setUsername(rs.getString("username"));
            staff.setPassword(rs.getString("password"));
            staff.setStaffTypeName(rs.getString("staffTypeName"));
            staffList.add(staff);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return staffList;
}
    
    // MedicalStaff class
    public class MedicalStaff {
        private int staffID;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private int staffTypeID;
        private String hireDate;
        private String username;
        private String password;
        private String staffTypeName;
        
        // Getters and setters
        public int getStaffID() { return staffID; }
        public void setStaffID(int staffID) { this.staffID = staffID; }
        
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        
        public int getStaffTypeID() { return staffTypeID; }
        public void setStaffTypeID(int staffTypeID) { this.staffTypeID = staffTypeID; }
        
        public String getHireDate() { return hireDate; }
        public void setHireDate(String hireDate) { this.hireDate = hireDate; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        
        public String getStaffTypeName() { return staffTypeName; }
        public void setStaffTypeName(String staffTypeName) { this.staffTypeName = staffTypeName; }
        
        @Override
        public String toString() {
            return firstName + " " + lastName + " (" + staffTypeName + ")";
        }
    }
}