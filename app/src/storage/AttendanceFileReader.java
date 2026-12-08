package storage;

import model.TapRecord;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

//Reads an uploaded CSV file and turns each row into a card tap
public class AttendanceFileReader {

    private static final String[] TIME_FORMATS = {"dd/MM/yyyy HH:mm:ss", "dd/MM/yyyy HH:mm", "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm", "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd'T'HH:mm", "HH:mm:ss", "HH:mm"};
    private CsvReader csvReader = new CsvReader();

    //Function used to read the file and return the taps in it
    public ArrayList<TapRecord> readFile(File file, Date sessionDate, Date uploadTime) throws Exception {
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            throw new Exception("Only .csv files can be uploaded");
        }

        return rowsToTaps(csvReader.readRows(file), sessionDate, uploadTime);
    }

    //Finds the student number and time columns, then creates a tap for each row
    private ArrayList<TapRecord> rowsToTaps(ArrayList<String[]> rows, Date sessionDate, Date uploadTime) {
        ArrayList<TapRecord> taps = new ArrayList<>();
        if (rows.isEmpty()) {
            return taps;
        }

        //Uses the header row to find the columns, otherwise the student number is first and the time second
        int studentColumn = 0;
        int timeColumn = 1;
        int firstDataRow = 0;
        boolean studentFound = false;
        boolean timeFound = false;
        String[] header = rows.get(0);
        for (int i = 0; i < header.length; i++) {
            String heading = header[i].trim().toLowerCase();
            if (!studentFound && (heading.contains("student") || heading.contains("card") || heading.equals("id") || heading.contains("number"))) {
                studentColumn = i;
                studentFound = true;
            } else if (!timeFound && (heading.contains("time") || heading.contains("date"))) {
                timeColumn = i;
                timeFound = true;
            }
        }
        if (studentFound || timeFound) {
            firstDataRow = 1;
        }

        //Skips rows with no student number or a time that cannot be read
        for (int i = firstDataRow; i < rows.size(); i++) {
            String studentNumber = getCell(rows.get(i), studentColumn);
            String timeText = getCell(rows.get(i), timeColumn).trim();
            Date tapTime = uploadTime;
            if (!timeText.isEmpty()) {
                tapTime = parseTime(timeText, sessionDate);
            }
            if (studentNumber.trim().isEmpty() || tapTime == null) {
                continue;
            }
            taps.add(new TapRecord(taps.size() + 1, studentNumber, tapTime));
        }
        return taps;
    }

    //Turns the text in the time column into a date, time only values use the session date
    private Date parseTime(String text, Date sessionDate) {
        for (int i = 0; i < TIME_FORMATS.length; i++) {
            Date date = tryFormat(text, TIME_FORMATS[i]);
            if (date != null && TIME_FORMATS[i].startsWith("HH")) {
                return combine(sessionDate, date);
            } else if (date != null) {
                return date;
            }
        }
        return null;
    }

    //Tries one date format and returns null if the text does not match it
    private Date tryFormat(String text, String pattern) {
        try {
            SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.getDefault());
            format.setLenient(false);
            return format.parse(text);
        } catch (Exception e) {
            return null;
        }
    }

    //Puts the date of one value together with the time of another
    private Date combine(Date datePart, Date timePart) {
        Calendar date = Calendar.getInstance();
        date.setTime(datePart);
        Calendar time = Calendar.getInstance();
        time.setTime(timePart);

        date.set(Calendar.HOUR_OF_DAY, time.get(Calendar.HOUR_OF_DAY));
        date.set(Calendar.MINUTE, time.get(Calendar.MINUTE));
        date.set(Calendar.SECOND, time.get(Calendar.SECOND));
        date.set(Calendar.MILLISECOND, 0);
        return date.getTime();
    }

    //Returns the text in a cell, or an empty string if the row is too short
    private String getCell(String[] row, int column) {
        if (column < row.length) {
            return row[column];
        }
        return "";
    }
}
