package gui;

import model.ClassList;
import model.Session;
import model.Timetable;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import javax.swing.*;

//Panel at the top of the window where the lecturer enters the session details and starts or ends it
public class SessionPanel extends JPanel {

    //Session GUI components
    JComboBox<String> moduleBox = new JComboBox<>();
    JComboBox<String> typeBox = new JComboBox<>();
    JTextField dateField = new JTextField(8);
    JTextField startField = new JTextField(4);
    JTextField endField = new JTextField(4);
    JButton startButton = new JButton("Start Session");
    JButton endButton = new JButton("End Session");
    JLabel sessionLabel = new JLabel("No session running");

    private Timetable timetable = new Timetable();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    //Constructor used to create the session details and buttons
    public SessionPanel() {
        JPanel detailsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        moduleBox.putClientProperty("JComboBox.isPopDown", Boolean.TRUE);
        typeBox.putClientProperty("JComboBox.isPopDown", Boolean.TRUE);
        detailsPanel.add(new JLabel("Module:"));
        detailsPanel.add(moduleBox);
        detailsPanel.add(new JLabel("Type:"));
        detailsPanel.add(typeBox);
        detailsPanel.add(new JLabel("Date:"));
        detailsPanel.add(dateField);
        detailsPanel.add(new JLabel("Start:"));
        detailsPanel.add(startField);
        detailsPanel.add(new JLabel("End:"));
        detailsPanel.add(endField);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttonsPanel.add(startButton);
        buttonsPanel.add(endButton);
        buttonsPanel.add(sessionLabel);
        sessionLabel.setFont(sessionLabel.getFont().deriveFont(Font.BOLD));

        this.setLayout(new GridLayout(2, 1));
        this.setBorder(BorderFactory.createTitledBorder("Session"));
        this.add(detailsPanel);
        this.add(buttonsPanel);

        //Fills in the timetable times when a different module or session type is chosen
        moduleBox.addActionListener(e -> fillTimetableTimes());
        typeBox.addActionListener(e -> fillTimetableTimes());
        setDefaultTimes();
        setSessionRunning(null);
    }

    //Fills the dropdowns from the class list and timetable, keeping the selected items if they are still there
    public void setModules(ClassList classList, Timetable timetable) {
        this.timetable = timetable;
        Object selectedModule = moduleBox.getSelectedItem();
        Object selectedType = typeBox.getSelectedItem();
        moduleBox.removeAllItems();
        typeBox.removeAllItems();

        ArrayList<String> codes = classList.getModuleCodes();
        for (int i = 0; i < codes.size(); i++) {
            moduleBox.addItem(classList.getYear(codes.get(i)) + " - " + codes.get(i) + " - " + classList.getModuleName(codes.get(i)));
        }
        ArrayList<String> types = timetable.getSessionTypes();
        for (int i = 0; i < types.size(); i++) {
            typeBox.addItem(types.get(i));
        }

        if (selectedModule != null) {
            moduleBox.setSelectedItem(selectedModule);
        }
        if (selectedType != null) {
            typeBox.setSelectedItem(selectedType);
        }
        fillTimetableTimes();
    }

    //Fills in today's date and the timetable times of the selected module
    public void setDefaultTimes() {
        dateField.setText(dateFormat.format(new Date()));
        fillTimetableTimes();
    }

    //Fills in the timetable times, or a 2 hour block from now if the session is not on the timetable
    private void fillTimetableTimes() {
        if (moduleBox.getSelectedItem() == null || typeBox.getSelectedItem() == null) {
            return;
        }
        String moduleCode = getSelectedModule()[1];
        String sessionType = (String) typeBox.getSelectedItem();
        String start = timetable.getStartTime(moduleCode, sessionType);
        String end = timetable.getEndTime(moduleCode, sessionType);
        if (!start.isEmpty() && !end.isEmpty()) {
            startField.setText(start);
            endField.setText(end);
            return;
        }

        //Starts now and ends 2 hours later, rounded up to the next full hour
        Calendar now = Calendar.getInstance();
        Calendar finish = (Calendar) now.clone();
        finish.add(Calendar.HOUR_OF_DAY, 2);
        if (finish.get(Calendar.MINUTE) > 0) {
            finish.add(Calendar.HOUR_OF_DAY, 1);
            finish.set(Calendar.MINUTE, 0);
        }
        startField.setText(timeFormat.format(now.getTime()));
        endField.setText(timeFormat.format(finish.getTime()));
    }

    //Function used to create a session from the details entered, returns null if they are not valid
    public Session createSession() {
        if (moduleBox.getSelectedItem() == null || typeBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "There are no modules in the class list or no session types in the timetable.", "Cannot start session", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String[] module = getSelectedModule();
        Date start = parseDateTime(dateField.getText().trim(), startField.getText().trim());
        Date end = parseDateTime(dateField.getText().trim(), endField.getText().trim());

        if (start == null || end == null) {
            JOptionPane.showMessageDialog(this, "Please enter the date as dd/mm/yyyy and the times as HH:mm.", "Cannot start session", JOptionPane.WARNING_MESSAGE);
            return null;
        } else if (!end.after(start)) {
            JOptionPane.showMessageDialog(this, "The end time must be after the start time.", "Cannot start session", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new Session(module[0], module[1], module[2], timetable.getShortName(module[1]), (String) typeBox.getSelectedItem(), start, end);
    }

    //Locks the details while a session is running and shows which session it is, pass null when no session is running
    public void setSessionRunning(Session session) {
        boolean running = session != null;
        moduleBox.setEnabled(!running);
        typeBox.setEnabled(!running);
        dateField.setEnabled(!running);
        startField.setEnabled(!running);
        endField.setEnabled(!running);
        startButton.setEnabled(!running);
        endButton.setEnabled(running);

        if (running) {
            sessionLabel.setText("Session running: " + session.getModuleCode() + " " + session.getModuleName() + " " + session.getSessionType() + ", "
                    + timeFormat.format(session.getStartTime()) + " - " + timeFormat.format(session.getEndTime()));
        } else {
            sessionLabel.setText("No session running");
        }
    }

    //Splits the selected module into the year, code and name, e.g. "Y4", "COMPH4030" and "Data Analytics"
    private String[] getSelectedModule() {
        return ((String) moduleBox.getSelectedItem()).split(" - ", 3);
    }

    //Turns the date and time text into a date, returns null if it is not valid
    private Date parseDateTime(String date, String time) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            format.setLenient(false);
            return format.parse(date + " " + time);
        } catch (Exception e) {
            return null;
        }
    }

    //Getter methods used for the buttons so the main window can handle their clicks
    public JButton getStartButton() {
        return startButton;
    }

    public JButton getEndButton() {
        return endButton;
    }
}
