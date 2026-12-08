package storage;

import model.Timetable;

import java.io.File;
import java.util.ArrayList;

//Reads the timetable CSV file, with one row for each lecture or lab of each module
public class TimetableReader {

    private static final String[] HEADINGS = {"module code", "short name", "session type", "start time", "end time"};
    private CsvReader csvReader = new CsvReader();

    //Function used to read the file into a timetable, using the headings to find the columns
    public Timetable readFile(File file) throws Exception {
        ArrayList<String[]> rows = csvReader.readRows(file);
        Timetable timetable = new Timetable();
        if (rows.isEmpty()) {
            return timetable;
        }

        //Finds the column of each heading from the header row
        int[] columns = {-1, -1, -1, -1, -1};
        String[] header = rows.get(0);
        for (int i = 0; i < header.length; i++) {
            for (int j = 0; j < HEADINGS.length; j++) {
                if (header[i].trim().toLowerCase().equals(HEADINGS[j])) {
                    columns[j] = i;
                }
            }
        }
        for (int j = 0; j < columns.length; j++) {
            if (columns[j] == -1) {
                throw new Exception("The timetable needs the columns Module Code, Short Name, Session Type, Start Time and End Time");
            }
        }

        //Adds each session, skipping rows with no module code or session type
        for (int i = 1; i < rows.size(); i++) {
            String[] row = rows.get(i);
            String moduleCode = getCell(row, columns[0]).toUpperCase();
            String sessionType = getCell(row, columns[2]);
            if (!moduleCode.isEmpty() && !sessionType.isEmpty()) {
                timetable.addSession(moduleCode, getCell(row, columns[1]), sessionType, getCell(row, columns[3]), getCell(row, columns[4]));
            }
        }
        return timetable;
    }

    //Returns the trimmed text in a cell, or an empty string if the row is too short
    private String getCell(String[] row, int column) {
        if (column < row.length) {
            return row[column].trim();
        }
        return "";
    }
}
