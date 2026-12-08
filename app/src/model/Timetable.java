package model;

import java.util.ArrayList;

//Stores each module's short name and the start and end time of its sessions, read from the timetable file
public class Timetable {

    private ArrayList<String> moduleCodes = new ArrayList<>();
    private ArrayList<String> shortNames = new ArrayList<>();
    private ArrayList<String> sessionTypes = new ArrayList<>();
    private ArrayList<String> startTimes = new ArrayList<>();
    private ArrayList<String> endTimes = new ArrayList<>();

    //Adds a session to the timetable
    public void addSession(String moduleCode, String shortName, String sessionType, String startTime, String endTime) {
        moduleCodes.add(moduleCode);
        shortNames.add(shortName);
        sessionTypes.add(sessionType);
        startTimes.add(startTime);
        endTimes.add(endTime);
    }

    //Returns each session type once, in the order they appear in the file
    public ArrayList<String> getSessionTypes() {
        ArrayList<String> types = new ArrayList<>();
        for (int i = 0; i < sessionTypes.size(); i++) {
            if (!types.contains(sessionTypes.get(i))) {
                types.add(sessionTypes.get(i));
            }
        }
        return types;
    }

    //Returns the short name of a module, or the module code if it is not on the timetable
    public String getShortName(String moduleCode) {
        for (int i = 0; i < moduleCodes.size(); i++) {
            if (moduleCodes.get(i).equals(moduleCode) && !shortNames.get(i).isEmpty()) {
                return shortNames.get(i);
            }
        }
        return moduleCode;
    }

    //Returns the start time of a module's session, or an empty time if it is not on the timetable
    public String getStartTime(String moduleCode, String sessionType) {
        int index = findSession(moduleCode, sessionType);
        if (index == -1) {
            return "";
        }
        return startTimes.get(index);
    }

    //Returns the end time of a module's session, or an empty time if it is not on the timetable
    public String getEndTime(String moduleCode, String sessionType) {
        int index = findSession(moduleCode, sessionType);
        if (index == -1) {
            return "";
        }
        return endTimes.get(index);
    }

    //Finds the position of a module's session in the timetable, returns -1 if it is not found
    private int findSession(String moduleCode, String sessionType) {
        for (int i = 0; i < moduleCodes.size(); i++) {
            if (moduleCodes.get(i).equals(moduleCode) && sessionTypes.get(i).equals(sessionType)) {
                return i;
            }
        }
        return -1;
    }
}
