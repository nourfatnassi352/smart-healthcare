package tn.smarthealth.soap;

import jakarta.xml.ws.WebFault;

@WebFault(name = "PatientInconnu")
public class PatientInconnuException extends Exception {
    public PatientInconnuException(String message) { super(message); }
}
