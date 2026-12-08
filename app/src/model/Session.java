package model;

import java.util.ArrayList;
import java.util.Date;

//Stores the details of one class session and all the taps recorded during it
public class Session {

    private String year;
    private String moduleCode;
    private String moduleName;
    private String shortName;
    private String sessionType;
    private Date startTime;
    private Date endTime;
    private String endedBy;
    private ArrayList<TapRecord> taps = new ArrayList<>();

    //Constructor used to create a session with the details the lecturer entered
    public Session(String year, String moduleCode, String moduleName, String shortName, String sessionType, Date startTime, Date endTime) {
        this.year = year;
        this.moduleCode = moduleCode;
        this.moduleName = moduleName;
        this.shortName = shortName;
        this.sessionType = sessionType;
        this.startTime = startTime;
        this.endTime = endTime;
        this.endedBy = "";
    }

    //Counts how many taps have the given status
    public int countStatus(String status) {
        int count = 0;
        for (int i = 0; i < taps.size(); i++) {
            if (taps.get(i).getStatus().equals(status)) {
                count++;
            }
        }
        return count;
    }

    //Returns the taps that are kept, leaving out repeat taps so each student only appears once
    public ArrayList<TapRecord> getKeptTaps() {
        ArrayList<TapRecord> kept = new ArrayList<>();
        for (int i = 0; i < taps.size(); i++) {
            if (!taps.get(i).getStatus().equals(TapRecord.DUPLICATE)) {
                kept.add(taps.get(i));
            }
        }
        return kept;
    }

    //Adds a tap to the session
    public void addTap(TapRecord tap) {
        taps.add(tap);
    }

    //Getter methods used for the session's details
    public String getYear() {
        return year;
    }

    public String getModuleCode() {
        return moduleCode;
    }

    public String getModuleName() {
        return moduleName;
    }

    public String getShortName() {
        return shortName;
    }

    public String getSessionType() {
        return sessionType;
    }

    public Date getStartTime() {
        return startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public String getEndedBy() {
        return endedBy;
    }

    public ArrayList<TapRecord> getTaps() {
        return taps;
    }

    //Records if the session was ended by the lecturer or automatically
    public void setEndedBy(String endedBy) {
        this.endedBy = endedBy;
    }
}
