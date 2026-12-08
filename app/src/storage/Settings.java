package storage;

import java.io.File;
import java.util.prefs.Preferences;

//Saves and loads the app settings so they are remembered between uses
public class Settings {

    private static final String OUTPUT_FOLDER = "outputFolder";

    private Preferences preferences = Preferences.userNodeForPackage(Settings.class);

    //Getter and setter for the OneDrive folder the sessions are saved to (empty if not set yet)
    public String getOutputFolder() {
        return preferences.get(OUTPUT_FOLDER, "");
    }

    public void setOutputFolder(String folder) {
        preferences.put(OUTPUT_FOLDER, folder);
    }

    //The class list file, kept in the UniTend folder in OneDrive next to the New Sessions folder
    public File getClassListFile() {
        return new File(new File(getOutputFolder()).getParentFile(), "class-lists.csv");
    }

    //The timetable file, kept in the UniTend folder in OneDrive next to the class list
    public File getTimetableFile() {
        return new File(new File(getOutputFolder()).getParentFile(), "timetable.csv");
    }

    //A local folder that keeps a backup copy of every batch, in case OneDrive does not sync
    public File getBackupFolder() {
        return new File(System.getProperty("user.home"), "UniTend" + File.separator + "backups");
    }

    //Finds or creates the UniTend "New Sessions" folder in OneDrive, returns null if OneDrive is not set up
    public File findNewSessionsFolder() {
        File oneDrive = findOneDriveFolder();
        if (oneDrive.getPath().equals(System.getProperty("user.home"))) {
            return null;
        }

        File uniTend = new File(oneDrive, "UniTend");
        File newSessions = new File(uniTend, "New Sessions");
        File savedSessions = new File(uniTend, "Saved Sessions");
        newSessions.mkdirs();
        savedSessions.mkdirs();
        if (!newSessions.isDirectory()) {
            return null;
        }
        return newSessions;
    }

    //Finds the OneDrive folder on a Mac or Windows computer, or returns the home folder if there is none
    public File findOneDriveFolder() {
        String home = System.getProperty("user.home");

        //Mac keeps OneDrive inside Library/CloudStorage
        File cloudStorage = new File(home, "Library" + File.separator + "CloudStorage");
        File[] folders = cloudStorage.listFiles();
        if (folders != null) {
            for (int i = 0; i < folders.length; i++) {
                if (folders[i].getName().startsWith("OneDrive")) {
                    return folders[i];
                }
            }
        }

        //Windows keeps OneDrive inside the user folder
        File[] homeFolders = new File(home).listFiles();
        if (homeFolders != null) {
            for (int i = 0; i < homeFolders.length; i++) {
                if (homeFolders[i].isDirectory() && homeFolders[i].getName().startsWith("OneDrive")) {
                    return homeFolders[i];
                }
            }
        }
        return new File(home);
    }
}
