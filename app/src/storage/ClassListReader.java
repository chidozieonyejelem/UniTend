package storage;

import model.ClassList;

import java.io.File;
import java.util.ArrayList;

//Reads the class list CSV file, with one row for each student on each module
public class ClassListReader {

    private CsvReader csvReader = new CsvReader();

    //Function used to read the file into a class list, using the headings to find the columns
    public ClassList readFile(File file) throws Exception {
        ArrayList<String[]> rows = csvReader.readRows(file);
        ClassList classList = new ClassList();
        if (rows.isEmpty()) {
            return classList;
        }

        //Finds the student number, student name and module code columns from the header row
        int numberColumn = -1;
        int nameColumn = -1;
        int moduleColumn = -1;
        int moduleNameColumn = -1;
        int yearColumn = -1;
        String[] header = rows.get(0);
        for (int i = 0; i < header.length; i++) {
            String heading = header[i].trim().toLowerCase();
            if (heading.equals("student number")) {
                numberColumn = i;
            } else if (heading.equals("student name")) {
                nameColumn = i;
            } else if (heading.equals("module code")) {
                moduleColumn = i;
            } else if (heading.equals("module name")) {
                moduleNameColumn = i;
            } else if (heading.equals("year")) {
                yearColumn = i;
            }
        }
        if (numberColumn == -1 || nameColumn == -1 || moduleColumn == -1 || moduleNameColumn == -1 || yearColumn == -1) {
            throw new Exception("The class list needs the columns Student Number, Student Name, Module Code, Module Name and Year");
        }

        //Adds each student, skipping rows with no student number or module code
        for (int i = 1; i < rows.size(); i++) {
            String[] row = rows.get(i);
            String number = getCell(row, numberColumn).toUpperCase();
            String moduleCode = getCell(row, moduleColumn).toUpperCase();
            if (!number.isEmpty() && !moduleCode.isEmpty()) {
                classList.addStudent(number, getCell(row, nameColumn), moduleCode, getCell(row, moduleNameColumn), getCell(row, yearColumn));
            }
        }
        return classList;
    }

    //Returns the trimmed text in a cell, or an empty string if the row is too short
    private String getCell(String[] row, int column) {
        if (column < row.length) {
            return row[column].trim();
        }
        return "";
    }
}
