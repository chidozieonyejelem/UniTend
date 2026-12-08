package storage;

import model.Session;
import model.TapRecord;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

//Turns a finished session into JSON text for Power Automate and CSV text for Excel
public class SessionFormatter {

    private static final String ISO_FORMAT = "yyyy-MM-dd'T'HH:mm:ssXXX";

    //Function used to build the JSON text that the Power Automate flow reads
    public String toJson(Session session, String batchId) {
        ArrayList<TapRecord> taps = session.getKeptTaps();
        String json = "{\n";
        json += "  \"batchId\": " + quote(batchId) + ",\n";
        json += "  \"year\": " + quote(session.getYear()) + ",\n";
        json += "  \"moduleCode\": " + quote(session.getModuleCode()) + ",\n";
        json += "  \"moduleName\": " + quote(session.getModuleName()) + ",\n";
        json += "  \"sessionType\": " + quote(session.getSessionType()) + ",\n";
        json += "  \"sessionStart\": " + quote(formatIso(session.getStartTime())) + ",\n";
        json += "  \"sessionEnd\": " + quote(formatIso(session.getEndTime())) + ",\n";
        json += "  \"endedBy\": " + quote(session.getEndedBy()) + ",\n";
        json += "  \"createdAt\": " + quote(formatIso(new Date())) + ",\n";
        json += "  \"totalTaps\": " + taps.size() + ",\n";
        json += "  \"validTaps\": " + session.countStatus(TapRecord.VALID) + ",\n";
        json += "  \"records\": [\n";

        //Adds one line for each tap, with a comma after every line except the last
        for (int i = 0; i < taps.size(); i++) {
            TapRecord tap = taps.get(i);
            json += "    {\"tapNumber\": " + tap.getTapNumber()
                    + ", \"studentNumber\": " + quote(tap.getStudentNumber())
                    + ", \"studentName\": " + quote(tap.getStudentName())
                    + ", \"tapTime\": " + quote(formatIso(tap.getTapTime()))
                    + ", \"status\": " + quote(tap.getStatus())
                    + ", \"reason\": " + quote(tap.getReason()) + "}";
            if (i < taps.size() - 1) {
                json += ",";
            }
            json += "\n";
        }
        return json + "  ]\n}\n";
    }

    //Function used to build a CSV copy of the session that can be opened in Excel
    public String toCsv(Session session) {
        String csv = "Tap Number,Student Number,Student Name,Tap Time,Status,Reason,Year,Module Code,Module Name,Session Start\n";
        ArrayList<TapRecord> taps = session.getKeptTaps();
        for (int i = 0; i < taps.size(); i++) {
            TapRecord tap = taps.get(i);
            csv += tap.getTapNumber() + ","
                    + csvCell(tap.getStudentNumber()) + ","
                    + csvCell(tap.getStudentName()) + ","
                    + csvCell(formatIso(tap.getTapTime())) + ","
                    + tap.getStatus() + ","
                    + csvCell(tap.getReason()) + ","
                    + csvCell(session.getYear()) + ","
                    + csvCell(session.getModuleCode()) + ","
                    + csvCell(session.getModuleName()) + ","
                    + csvCell(formatIso(session.getStartTime())) + "\n";
        }
        return csv;
    }

    //Turns a date into ISO text with the time zone so SharePoint stores the correct time
    private String formatIso(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat(ISO_FORMAT, Locale.getDefault()).format(date);
    }

    //Puts text in quotes for JSON and escapes any special characters
    private String quote(String text) {
        if (text == null) {
            text = "";
        }
        text = text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
        return "\"" + text + "\"";
    }

    //Puts a CSV cell in quotes if it contains a comma, quote or new line
    private String csvCell(String text) {
        if (text == null) {
            return "";
        }
        if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}
