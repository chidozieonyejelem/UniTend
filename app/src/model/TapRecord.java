package model;

import java.util.Date;

//Stores one card tap read from the uploaded file or typed in by the lecturer
public class TapRecord {

    //Tap statuses, a repeat tap is shown in the table but not saved
    public static final String VALID = "Valid";
    public static final String NOT_VALID = "Not valid";
    public static final String DUPLICATE = "Repeat";

    private int tapNumber;
    private String studentNumber;
    private String studentName;
    private Date tapTime;
    private String status;
    private String reason;

    //Constructor used to create a tap before it has been validated
    public TapRecord(int tapNumber, String studentNumber, Date tapTime) {
        this.tapNumber = tapNumber;
        this.studentNumber = studentNumber;
        this.studentName = "";
        this.tapTime = tapTime;
        this.status = "";
        this.reason = "";
    }

    //Returns true if the tap counts towards attendance
    public boolean isValid() {
        return status.equals(VALID);
    }

    //Getter methods used for the tap's details
    public int getTapNumber() {
        return tapNumber;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public Date getTapTime() {
        return tapTime;
    }

    public String getStatus() {
        return status;
    }

    public String getReason() {
        return reason;
    }

    //Setter methods used when the tap is validated
    public void setTapNumber(int tapNumber) {
        this.tapNumber = tapNumber;
    }

    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
