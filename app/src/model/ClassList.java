package model;

import java.util.ArrayList;

//Stores which students are on the class list for each module, read from the class list file
public class ClassList {

    private ArrayList<String> studentNumbers = new ArrayList<>();
    private ArrayList<String> studentNames = new ArrayList<>();
    private ArrayList<String> moduleCodes = new ArrayList<>();
    private ArrayList<String> moduleNames = new ArrayList<>();
    private ArrayList<String> years = new ArrayList<>();

    //Adds a student to the class list of a module
    public void addStudent(String studentNumber, String studentName, String moduleCode, String moduleName, String year) {
        studentNumbers.add(studentNumber);
        studentNames.add(studentName);
        moduleCodes.add(moduleCode);
        moduleNames.add(moduleName);
        years.add(year);
    }

    //Returns each module code once, in the order they appear in the file
    public ArrayList<String> getModuleCodes() {
        ArrayList<String> codes = new ArrayList<>();
        for (int i = 0; i < moduleCodes.size(); i++) {
            if (!codes.contains(moduleCodes.get(i))) {
                codes.add(moduleCodes.get(i));
            }
        }
        return codes;
    }

    //Returns the name of a module, or an empty name if the module is not in the class list
    public String getModuleName(String moduleCode) {
        for (int i = 0; i < moduleCodes.size(); i++) {
            if (moduleCodes.get(i).equals(moduleCode)) {
                return moduleNames.get(i);
            }
        }
        return "";
    }

    //Returns the year group of a module, e.g. "Y4", or an empty year if the module is not in the class list
    public String getYear(String moduleCode) {
        for (int i = 0; i < moduleCodes.size(); i++) {
            if (moduleCodes.get(i).equals(moduleCode)) {
                return years.get(i);
            }
        }
        return "";
    }

    //Checks if the class list has any students for the module
    public boolean hasModule(String moduleCode) {
        for (int i = 0; i < moduleCodes.size(); i++) {
            if (moduleCodes.get(i).equals(moduleCode)) {
                return true;
            }
        }
        return false;
    }

    //Returns the name of a student from any class list, or an empty name if the student is not known
    public String getStudentName(String studentNumber) {
        for (int i = 0; i < studentNumbers.size(); i++) {
            if (studentNumbers.get(i).equals(studentNumber)) {
                return studentNames.get(i);
            }
        }
        return "";
    }

    //Checks if a student is on the class list of the module
    public boolean isOnList(String studentNumber, String moduleCode) {
        for (int i = 0; i < studentNumbers.size(); i++) {
            if (studentNumbers.get(i).equals(studentNumber) && moduleCodes.get(i).equals(moduleCode)) {
                return true;
            }
        }
        return false;
    }
}
