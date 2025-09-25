/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Backend;

import java.util.List;

/**
 *
 * @author vimuk
 */
public interface PatientData {

    List<Patient> getAllPatients();

    Patient getPatientById(int patientID);

    boolean updatePatientMedicalHistory(int patientID, String medicalHistory);

    boolean addPatient(Patient patient);
}
