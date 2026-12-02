package main;

import student.HelpType;
import student.StudentRequest;

// -------------------------------------------------------------------------
/**
 * Converts console input into session operations and displays their results.
 * 
 * @author Brian Tran
 * @version Nov 11, 2026
 */
public class OfficeHoursController {
    private static final String MENU = "1. Student\n2. Instructor\n3. Quit";
    private static final String STUDENT_MENU = "1. Join the line\n"
            + "2. Check position\n3. Cancel request\n4. Back";
    private static final String INSTRUCTOR_MENU = "1. Call next\n"
            + "2. Complete current\n3. Show line\n4. Requeue current\n5. Back";
    private final OfficeHoursSession session;
    private final ConsoleView view;

    /**
     * Connects a session to a console view.
     * 
     * @param session model to operate on
     * @param view    view used for input and output
     */
    public OfficeHoursController(OfficeHoursSession session, ConsoleView view) {
        if (session == null || view == null) {
            throw new IllegalArgumentException("Session and view are required.");
        }
        this.session = session;
        this.view = view;
    }

    /** Runs the main menu until the input stream ends or the user quits. */
    public void run() {
        while (true) {
            view.showMenu(MENU);
            String choice = view.readLine("Choice: ");
            if (choice == null || "3".equals(choice.trim())) {
                return;
            }
            if (!handleMainChoice(choice)) {
                invalidInputMessage(3);
            }
        }
    }

    // Routes a valid role choice and reports session argument errors.
    private boolean handleMainChoice(String rawChoice) {
        int choice;
        try {
            choice = Integer.parseInt(rawChoice.trim());
        } catch (NumberFormatException error) {
            return false;
        }
        try {
            if (choice == 1) {
                studentMenu();
            } else if (choice == 2) {
                instructorMenu();
            } else {
                return false;
            }
            return true;
        } catch (IllegalArgumentException error) {
            view.showMessage(error.getMessage());
            return true;
        }
    }

    // Handles student actions until Back or end of input.
    private void studentMenu() {
        while (true) {
            view.showMenu(STUDENT_MENU);
            String choice = view.readLine("Choice: ");
            if (choice == null || "4".equals(choice.trim())) {
                return;
            }
            if ("1".equals(choice.trim())) {
                join();
            } else if ("2".equals(choice.trim())) {
                showPosition();
            } else if ("3".equals(choice.trim())) {
                cancel();
            } else {
                invalidInputMessage(4);
            }
        }
    }

    // Displays the estimated wait for a waiting ticket.
    private void showWaitTime(int ticket) {
        view.showMessage("Estimated wait: "
                + session.getEstimatedWaitTime(ticket) + " minutes (waiting line only).");
    }

    // Collects student details and adds the request to the line.
    private void join() {
        String name;
        while (true) {
            name = view.readLine("Name: ");
            if (name == null) {
                return;
            }
            if (!name.trim().isEmpty()) {
                break;
            }
            view.showMessage("Name can't be blank. Enter a name.");
        }
        HelpType type = readHelpType();
        if (type == null) {
            return;
        }
        try {
            int ticket = session.joinLine(name, type);
            view.showMessage("Your ticket is " + ticket + ".");
            showWaitTime(ticket);
        } catch (IllegalArgumentException error) {
            view.showMessage(error.getMessage());
        }
    }

    // Reads a valid help type, or returns null when input ends.
    private HelpType readHelpType() {
        HelpType[] types = HelpType.values();
        while (true) {
            view.showMessage("Select help type:");
            for (int i = 0; i < types.length; i++) {
                view.showMessage((i + 1) + ". " + types[i].getLabel());
            }
            String raw = view.readLine("Choice: ");
            if (raw == null) {
                return null;
            }
            try {
                int choice = Integer.parseInt(raw.trim());
                if (choice >= 1 && choice <= types.length) {
                    return types[choice - 1];
                }
            } catch (NumberFormatException error) {
                // The same message applies to non-numeric and out-of-range input.
            }
            view.showMessage("Invalid help type. Enter a number from 1 to "
                    + types.length + ".");
        }
    }

    // Looks up a waiting ticket and displays its position and wait.
    private void showPosition() {
        while (true) {
            Integer ticket = readTicket();
            if (ticket == null) {
                return;
            }
            try {
                view.showPosition("Your position is "
                        + session.getPosition(ticket) + ".");
                showWaitTime(ticket);
                return;
            } catch (IllegalArgumentException error) {
                view.showMessage(error.getMessage() + " Enter a waiting ticket.");
            }
        }
    }

    // Cancels the selected waiting request.
    private void cancel() {
        while (true) {
            Integer ticket = readTicket();
            if (ticket == null) {
                return;
            }
            try {
                session.cancel(ticket);
                view.showMessage("Request cancelled.");
                return;
            } catch (IllegalArgumentException error) {
                view.showMessage(error.getMessage() + " Enter a waiting ticket.");
            }
        }
    }

    // Reads a positive ticket number, or returns null at end of input.
    private Integer readTicket() {
        while (true) {
            String raw = view.readLine("Ticket: ");
            if (raw == null) {
                return null;
            }
            try {
                int ticket = Integer.parseInt(raw.trim());
                if (ticket > 0) {
                    return ticket;
                }
            } catch (NumberFormatException error) {
                // Invalid ticket messages below cover all bad formats.
            }
            view.showMessage("Invalid ticket. Enter a positive ticket number.");
        }
    }

    // Authenticates the instructor and handles actions until Back or EOF.
    private void instructorMenu() {
        String attempt = view.readLine("PIN: ");
        if (attempt == null) {
            return;
        }
        if (!session.checkPin(attempt)) {
            view.showMessage("Access denied.");
            return;
        }
        
        while (true) {
            int action = getInstructorInput();
            if (action == 5 || action == -1) {
                return;
            }
            executeInstructorAction(action);
        
        }
        
    }

    // Prompts for and validates an instructor-menu action.
    private int getInstructorInput() {
        while (true) {
            view.showMenu(INSTRUCTOR_MENU);
            String choice = view.readLine("Choice: ");
            if (choice == null) {
                return -1;
            }
            try {
                int action = Integer.parseInt(choice.trim());
                if (action >= 1 && action <= 5) {
                    return action;
                }
                invalidInputMessage(5);
            } catch (NumberFormatException error) {
                invalidInputMessage(5);
            }
        }
    }

    // Runs the selected instructor action and reports model errors.
    private void executeInstructorAction(int action) {
        try {
            if (action == 1) {
                view.showMessage(format(session.callNext()));
            } else if (action == 2) {
                view.showMessage(format(session.completeCurrent()));
            } else if (action == 3) {
                showLine();
            } else if (action == 4) {
                view.showMessage(format(session.requeueCurrent()));
            } else {
                invalidInputMessage(5);
            }
        } catch (IllegalStateException error) {
            view.showMessage(error.getMessage());
        }
    }

    // Displays the waiting students in line order.
    private void showLine() {
        StudentRequest[] waiting = session.getWaitingStudents();
        if (waiting.length == 0) {
            view.showLine("The line is empty.");
            return;
        }
        for (int i = 0; i < waiting.length; i++) {
            view.showLine((i + 1) + ". " + waiting[i].getTicket() + " "
                    + waiting[i].getName());
        }
    }

    // Formats a student request for display.
    private String format(StudentRequest request) {
        return "Ticket " + request.getTicket() + ": " + request.getName();
    }

    // Shows the valid numeric range for a menu choice.
    private void invalidInputMessage(int max) {
        view.showMessage("Invalid input! Try again. Enter a number from 1 to "
                + max + ".");
    }
}
