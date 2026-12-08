package gui;

import model.ClassList;
import model.Session;
import model.TapRecord;
import model.Timetable;
import storage.AttendanceFileReader;
import storage.BatchWriter;
import storage.ClassListReader;
import storage.TimetableReader;
import storage.Settings;
import validation.TapValidator;

import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

//Main window where the lecturer runs a session and records the taps
public class UniTendApp extends JFrame {

    //Main GUI components
    SessionPanel sessionPanel = new SessionPanel();
    TapTablePanel tapTablePanel = new TapTablePanel();
    JButton uploadButton = new JButton("Upload Attendance File");
    JTextField manualField = new JTextField(10);
    JButton recordButton = new JButton("Record");
    JLabel summaryLabel = new JLabel(" ");

    //App state and the classes that do the work
    private Session session = null;
    private TapValidator validator;
    private AttendanceFileReader fileReader = new AttendanceFileReader();
    private BatchWriter batchWriter = new BatchWriter();
    private ClassListReader classListReader = new ClassListReader();
    private TimetableReader timetableReader = new TimetableReader();
    private ClassList classList = new ClassList();
    private Timetable timetable = new Timetable();
    private Settings settings = new Settings();
    private Timer autoEndTimer = new Timer(15000, e -> checkAutoEnd());

    //Constructor used to create the app window
    public UniTendApp() {
        this.setTitle("UniTend");
        this.setSize(1100, 650);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLayout(new BorderLayout(10, 10));

        this.add(sessionPanel, BorderLayout.NORTH);
        this.add(tapTablePanel, BorderLayout.CENTER);
        setupBottomPanel();
        setSessionRunning(false);

        //Action listeners for the session buttons
        sessionPanel.getStartButton().addActionListener(e -> handleStartSession());
        sessionPanel.getEndButton().addActionListener(e -> handleEndSession(false));
    }

    //Function used to create the upload and manual entry controls at the bottom
    private void setupBottomPanel() {
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonsPanel.add(uploadButton);
        buttonsPanel.add(new JLabel("   Student number:"));
        buttonsPanel.add(manualField);
        buttonsPanel.add(recordButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        bottomPanel.add(buttonsPanel, BorderLayout.WEST);
        bottomPanel.add(summaryLabel, BorderLayout.SOUTH);
        this.add(bottomPanel, BorderLayout.SOUTH);

        //Action listeners for the upload and manual entry controls
        uploadButton.addActionListener(e -> handleUpload());
        recordButton.addActionListener(e -> handleManualEntry());
        manualField.addActionListener(e -> handleManualEntry());
    }

    //Function used to start a session after checking the details, the save folder and the class list
    private void handleStartSession() {
        if (!readSetupFiles()) {
            return;
        }
        Session newSession = sessionPanel.createSession();
        if (newSession == null) {
            return;
        } else if (!classList.hasModule(newSession.getModuleCode())) {
            JOptionPane.showMessageDialog(this, "There is no class list for " + newSession.getModuleCode() + ".", "Cannot start session", JOptionPane.WARNING_MESSAGE);
            return;
        }

        session = newSession;
        validator = new TapValidator(classList);
        tapTablePanel.clear();
        setSessionRunning(true);
        updateSummary();

        //Only ends automatically if the end time is still to come
        if (session.getEndTime().after(new Date())) {
            autoEndTimer.start();
        }
    }

    //Function used to upload a CSV file and treat each row as a card tap
    private void handleUpload() {
        if (session == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose an attendance file");
        chooser.setFileFilter(new FileNameExtensionFilter("Attendance files (.csv)", "csv"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        ArrayList<TapRecord> taps;
        try {
            taps = fileReader.readFile(file, session.getStartTime(), new Date());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "The file could not be read:\n" + e.getMessage(), "Upload failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (taps.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No taps were found in " + file.getName(), "Upload", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        //Validates each tap and adds it to the session
        for (int i = 0; i < taps.size(); i++) {
            validator.validate(taps.get(i), session);
            session.addTap(taps.get(i));
        }
        tapTablePanel.showTaps(session);
        updateSummary();
    }

    //Function used to record a student number typed in by the lecturer, e.g. if a student forgot their card
    private void handleManualEntry() {
        String number = manualField.getText().trim();
        if (session == null || number.isEmpty()) {
            return;
        }

        //Goes through the same checks as a card tap
        TapRecord tap = new TapRecord(0, number, new Date());
        validator.validate(tap, session);
        if (tap.isValid()) {
            tap.setReason("Entered manually");
        } else if (tap.getReason().startsWith(TapValidator.NOT_ON_LIST)) {
            tap.setStatus(TapRecord.VALID);
        }
        session.addTap(tap);
        tapTablePanel.showTaps(session);
        updateSummary();
        manualField.setText("");
    }

    //Function used to end the session and save it for Microsoft 365
    private void handleEndSession(boolean automatic) {
        if (session == null) {
            return;
        }

        //Asks the lecturer to confirm unless the session ended by itself
        if (!automatic) {
            int saved = session.getKeptTaps().size();
            String question = "End the session and send " + saved + (saved == 1 ? " tap" : " taps") + " to Microsoft 365?";
            if (session.getTaps().isEmpty()) {
                question = "No taps have been uploaded. End the session without saving?";
            }
            if (JOptionPane.showConfirmDialog(this, question, "End session", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
        }

        autoEndTimer.stop();
        if (automatic) {
            session.setEndedBy("Automatic");
        } else {
            session.setEndedBy("Lecturer");
        }

        //Saves the session if any taps were recorded
        if (!session.getTaps().isEmpty()) {
            try {
                String fileName = batchWriter.writeBatch(session, new File(settings.getOutputFolder()), settings.getBackupFolder());
                String message = "Session saved as " + fileName + "\n\n"
                        + "OneDrive will upload it to Microsoft 365. If you are offline,\n"
                        + "it will upload as soon as you are back online.";
                if (automatic) {
                    message = "The session reached its end time and was ended automatically.\n\n" + message;
                }
                JOptionPane.showMessageDialog(this, message, "Session ended", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "The session could not be saved to OneDrive:\n" + e.getMessage(), "Save failed", JOptionPane.ERROR_MESSAGE);
            }
        }

        session = null;
        setSessionRunning(false);
        loadSetupFiles();
        sessionPanel.setDefaultTimes();
    }

    //Reads the class list and timetable and fills the dropdowns, used when the app opens and after each session
    public void loadSetupFiles() {
        if (readSetupFiles()) {
            sessionPanel.setModules(classList, timetable);
        }
    }

    //Reads the class list and timetable files from OneDrive so any changes are used, returns false if either could not be read
    private boolean readSetupFiles() {
        if (!checkOutputFolder()) {
            return false;
        }
        File classListFile = settings.getClassListFile();
        File timetableFile = settings.getTimetableFile();
        try {
            classList = classListReader.readFile(classListFile);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "The class list could not be read from:\n" + classListFile.getPath() + "\n\n" + e.getMessage(), "Class list", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            timetable = timetableReader.readFile(timetableFile);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "The timetable could not be read from:\n" + timetableFile.getPath() + "\n\n" + e.getMessage(), "Timetable", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    //Ends the session automatically once its end time has passed
    private void checkAutoEnd() {
        if (session != null && new Date().after(session.getEndTime())) {
            handleEndSession(true);
        }
    }

    //Finds the OneDrive folder to save to, or asks the lecturer to choose one, returns false if none is set
    private boolean checkOutputFolder() {
        String folder = settings.getOutputFolder();
        if (!folder.isEmpty() && new File(folder).exists()) {
            return true;
        }

        //Uses the UniTend "New Sessions" folder in OneDrive if OneDrive is set up on this computer
        File found = settings.findNewSessionsFolder();
        if (found != null) {
            settings.setOutputFolder(found.getPath());
            JOptionPane.showMessageDialog(this, "Finished sessions will be saved to your OneDrive folder:\n" + found.getParentFile().getParentFile().getName() + " > UniTend > New Sessions", "OneDrive folder found", JOptionPane.INFORMATION_MESSAGE);
            return true;
        }

        //Otherwise asks the lecturer to choose a folder
        JOptionPane.showMessageDialog(this, "Choose the OneDrive folder that finished sessions should be saved to\n(for example OneDrive - Technological University Dublin/UniTend/New Sessions).", "Choose OneDrive folder", JOptionPane.INFORMATION_MESSAGE);
        JFileChooser chooser = new JFileChooser(settings.findOneDriveFolder());
        chooser.setDialogTitle("Choose a folder");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        settings.setOutputFolder(chooser.getSelectedFile().getPath());
        return true;
    }

    //Locks or unlocks the controls depending on if a session is running
    private void setSessionRunning(boolean running) {
        if (running) {
            sessionPanel.setSessionRunning(session);
        } else {
            sessionPanel.setSessionRunning(null);
        }
        uploadButton.setEnabled(running);
        manualField.setEnabled(running);
        recordButton.setEnabled(running);
    }

    //Shows how many taps there are of each type
    private void updateSummary() {
        summaryLabel.setText("Taps: " + session.getKeptTaps().size()
                + "    Valid: " + session.countStatus(TapRecord.VALID)
                + "    Not valid: " + session.countStatus(TapRecord.NOT_VALID));
    }

    //Main method to run the program and make the window visible
    public static void main(String[] args) {
        UniTendApp frame = new UniTendApp();
        frame.setVisible(true);
        frame.loadSetupFiles();
    }
}
