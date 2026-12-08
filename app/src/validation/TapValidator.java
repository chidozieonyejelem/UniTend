package validation;

import model.ClassList;
import model.Session;
import model.TapRecord;

//Checks each card tap is during the session and from a student on the module's class list
public class TapValidator {

    public static final String NOT_ON_LIST = "Not on the class list for ";
    private static final String OUTSIDE_SESSION = "Tapped outside the session";
    private ClassList classList;

    //Constructor used to set the class list to check against
    public TapValidator(ClassList classList) {
        this.classList = classList;
    }

    //Function used to validate a tap
    public void validate(TapRecord tap, Session session) {
        //Cleans the student number, e.g. " b00167401" becomes "B00167401"
        String number = cleanValue(tap.getStudentNumber()).toUpperCase();
        tap.setStudentNumber(number);
        tap.setStudentName(classList.getStudentName(number));

        //Checks the time of the tap, then the class list
        if (tap.getTapTime().before(session.getStartTime()) || tap.getTapTime().after(session.getEndTime())) {
            setResult(tap, TapRecord.NOT_VALID, OUTSIDE_SESSION);
        } else if (!classList.isOnList(number, session.getModuleCode())) {
            setResult(tap, TapRecord.NOT_VALID, NOT_ON_LIST + session.getModuleCode());
        } else {
            setResult(tap, TapRecord.VALID, "");
        }

        //Each student is only saved once, so any repeat tap is marked as a repeat
        if (isRepeatTap(tap, session)) {
            setResult(tap, TapRecord.DUPLICATE, "You are already signed in");
        }

        //If the student tapped before the session started, that earlier tap is replaced by this one
        if (tap.isValid()) {
            replaceEarlierTaps(tap, session);
        }
    }

    //Removes spaces and hidden characters that card readers often add
    private String cleanValue(String value) {
        if (value == null) {
            return "";
        }
        String cleaned = "";
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!Character.isWhitespace(c) && !Character.isISOControl(c) && c != '﻿') {
                cleaned = cleaned + c;
            }
        }
        return cleaned;
    }

    //Marks any earlier taps from the same student outside the session as replaced, so the student only appears once
    private void replaceEarlierTaps(TapRecord tap, Session session) {
        for (int i = 0; i < session.getTaps().size(); i++) {
            TapRecord previous = session.getTaps().get(i);
            if (previous.getReason().equals(OUTSIDE_SESSION) && previous.getStudentNumber().equals(tap.getStudentNumber())) {
                setResult(previous, TapRecord.DUPLICATE, "Replaced by a later tap, not saved");
            }
        }
    }

    //Checks if the student was already recorded, or already not valid for the same reason, in this session
    private boolean isRepeatTap(TapRecord tap, Session session) {
        if (tap.getStudentNumber().isEmpty()) {
            return false;
        }
        for (int i = 0; i < session.getTaps().size(); i++) {
            TapRecord previous = session.getTaps().get(i);
            if (previous.getStatus().equals(TapRecord.DUPLICATE) || !previous.getStudentNumber().equals(tap.getStudentNumber())) {
                continue;
            }
            if (previous.isValid() || previous.getReason().equals(tap.getReason())) {
                return true;
            }
        }
        return false;
    }

    //Sets the status and reason of a tap
    private void setResult(TapRecord tap, String status, String reason) {
        tap.setStatus(status);
        tap.setReason(reason);
    }
}
