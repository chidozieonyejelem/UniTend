package storage;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

//Reads a CSV file into rows of cells, used for the tap files and the class list
public class CsvReader {

    //Function used to read every line of the file and split it into cells
    public ArrayList<String[]> readRows(File file) throws Exception {
        ArrayList<String[]> rows = new ArrayList<>();
        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            rows.add(splitLine(lines.get(i)));
        }
        return rows;
    }

    //Splits one CSV line into cells, allowing commas inside quotes
    private String[] splitLine(String line) {
        ArrayList<String> cells = new ArrayList<>();
        String current = "";
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current = current + '"';
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                cells.add(current);
                current = "";
            } else {
                current = current + c;
            }
        }
        cells.add(current);

        //Removes the hidden marker Excel puts at the start of a saved CSV file
        if (cells.get(0).startsWith("﻿")) {
            cells.set(0, cells.get(0).substring(1));
        }
        return cells.toArray(new String[0]);
    }
}
