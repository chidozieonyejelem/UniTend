package storage;

import model.Session;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

//Saves a finished session to the backup folder and the OneDrive folder
public class BatchWriter {

    private SessionFormatter formatter = new SessionFormatter();

    //Function used to save the session and return the name of the JSON file
    public String writeBatch(Session session, File outputFolder, File backupFolder) throws Exception {
        String batchId = createBatchId(session);
        String json = formatter.toJson(session, batchId);
        String csv = formatter.toCsv(session);

        //Saves the backup copy first so the data is never lost
        backupFolder.mkdirs();
        writeText(new File(backupFolder, batchId + ".json"), json);
        writeText(new File(backupFolder, batchId + ".csv"), csv);

        //Saves to OneDrive, with the CSV copy in a sub folder so the flow only sees the JSON file
        if (!outputFolder.exists()) {
            throw new Exception("The OneDrive folder could not be found: " + outputFolder.getPath()
                    + "\nA backup was saved in " + backupFolder.getPath());
        }
        File csvFolder = new File(outputFolder, "csv");
        csvFolder.mkdirs();
        saveSafely(new File(csvFolder, batchId + ".csv"), csv);
        saveSafely(new File(outputFolder, batchId + ".json"), json);
        return batchId + ".json";
    }

    //Writes to a ~$ temporary file first, which OneDrive ignores, so a half written file is never uploaded
    private void saveSafely(File target, String content) throws Exception {
        File temp = new File(target.getParentFile(), "~$" + target.getName());
        writeText(temp, content);
        try {
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    //Writes text to a file as UTF-8
    private void writeText(File file, String content) throws Exception {
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
    }

    //Creates a unique name for the batch, e.g. COMPH4025_UbiqComp_Lecture_2026-12-03_0900_143512
    private String createBatchId(Session session) {
        String start = new SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.getDefault()).format(session.getStartTime());
        String created = new SimpleDateFormat("HHmmss", Locale.getDefault()).format(new Date());
        String module = session.getModuleCode().replaceAll("[^A-Za-z0-9]", "");
        return module + "_" + session.getShortName() + "_" + session.getSessionType() + "_" + start + "_" + created;
    }
}
