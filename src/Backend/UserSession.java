package Backend;

public class UserSession {
    private static int staffID;
    private static String firstName;
    private static String lastName;
    private static String staffType;
    
    public static int getStaffID() {
        return staffID;
    }
    
    public static void setStaffID(int staffID) {
        UserSession.staffID = staffID;
    }
    
    public static String getFirstName() {
        return firstName;
    }
    
    public static void setFirstName(String firstName) {
        UserSession.firstName = firstName;
    }
    
    public static String getLastName() {
        return lastName;
    }
    
    public static void setLastName(String lastName) {
        UserSession.lastName = lastName;
    }
    
    public static String getStaffType() {
        return staffType;
    }
    
    public static void setStaffType(String staffType) {
        UserSession.staffType = staffType;
    }
    
    public static String getDisplayName() {
        return staffType + " | " + firstName + " " + lastName;
    }
}