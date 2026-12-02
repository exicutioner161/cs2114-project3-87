package maintest;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import main.ConsoleView;
import main.OfficeHoursController;
import main.OfficeHoursSession;
import student.HelpType;
import student.StudentRequest;
import student.StudentStatus;

/**
 * Tests console choices and their effects on the session.
 * Additional D4 tests drafted with Codex.
 * Gao reviewed the D4 additions. D5 changes are Codex-assisted drafts for review.
 */
public class OfficeHoursControllerTest {

    /**
     * Session variant that exposes controller exception handlers to tests.
     */
    private static class ThrowingSession extends OfficeHoursSession {
        /** Creates a session with the normal valid PIN. */
        ThrowingSession() {
            super("42");
        }

        @Override
        public boolean checkPin(String attempt) {
            throw new IllegalArgumentException("PIN check failed.");
        }

        @Override
        public int joinLine(String name, HelpType type) {
            throw new IllegalArgumentException("Join failed.");
        }
    }

    /** Exercises the main-choice handler for an illegal session operation. */
    @Test
    public void mainChoiceReportsIllegalArgumentException() {
        String output = runInput(new ThrowingSession(), "2\n42\n3\n");

        assertTrue(output.contains("PIN check failed."));
    }

    /** Exercises the join handler for an illegal session operation. */
    @Test
    public void joinReportsIllegalArgumentException() {
        String output = runInput(new ThrowingSession(), "1\n1\nAna\n1\n4\n3\n");

        assertTrue(output.contains("Join failed."));
    }

    /** Rejects a controller with no session model. */
    @Test
    public void nullSessionIsRejected() {
        ConsoleView view = new ConsoleView(new Scanner(""), System.out);

        assertThrows(IllegalArgumentException.class,
            () -> new OfficeHoursController(null, view));
    }

    /** Rejects a controller with no view. */
    @Test
    public void nullViewIsRejected() {
        OfficeHoursSession session = new OfficeHoursSession("42");

        assertThrows(IllegalArgumentException.class,
            () -> new OfficeHoursController(session, null));
    }

    /** Reports an unknown positive ticket and returns to the main menu. */
    @Test
    public void positionReportsUnknownPositiveTicket() {
        String output = runInput(new OfficeHoursSession("42"), "1\n2\n999\n4\n3\n");

        assertTrue(output.contains("Ticket is not waiting. "
            + "Enter a waiting ticket."));
    }

    /**
     * Runs the controller with test input instead of keyboard input.
     * Each newline in input acts like pressing Enter.
     *
     * @param session the model used by the controller
     * @param input the choices and answers typed by the test
     * @return the messages printed by the controller
     */
    private String runInput(OfficeHoursSession session, String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        // Scanner reads our test answers. PrintStream saves screen messages.
        ConsoleView view = new ConsoleView(new Scanner(input),
            new PrintStream(output));
        OfficeHoursController controller = new OfficeHoursController(session, view);
        controller.run();
        return output.toString();
    }


    @Test
    public void runStopsAtQuit() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleView view = new ConsoleView(new Scanner("3\n"),
            new PrintStream(output));

        new OfficeHoursController(new OfficeHoursSession("42"), view).run();

        assertTrue(output.toString().contains("3. Quit"));
    }

    @Test
    public void invalidMainChoiceIsReportedAndReprompts() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleView view = new ConsoleView(new Scanner("not-a-choice\n3\n"),
            new PrintStream(output));

        new OfficeHoursController(new OfficeHoursSession("42"), view).run();

        assertTrue(output.toString().contains("Invalid input! Try again."));
    }

    @Test
    public void endOfInputAtPinPromptReturnsCleanly() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleView view = new ConsoleView(new Scanner("2\n"),
            new PrintStream(output));

        new OfficeHoursController(new OfficeHoursSession("42"), view).run();

        assertTrue(output.toString().contains("PIN: "));
    }

    @Test
    public void quitDoesNotReadLaterChoices() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        runInput(session, " 3 \n1\nAna\n1\n");
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void textMainChoiceAllowsNextValidChoice() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "hello\n1\n1\nAna\n1\n4\n3\n");
        assertTrue(output.contains("Invalid input! Try again."));
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals("Ana", session.getWaitingStudents()[0].getName());
    }

    @Test
    public void outOfRangeMainChoiceAllowsNextValidChoice() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "9\n1\n1\nAna\n1\n4\n3\n");
        assertTrue(output.contains("Invalid input! Try again."));
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals("Ana", session.getWaitingStudents()[0].getName());
    }

    @Test
    public void blankMainChoiceAllowsNextValidChoice() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "\n1\n1\nAna\n1\n4\n3\n");
        assertTrue(output.contains("Invalid input! Try again."));
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals("Ana", session.getWaitingStudents()[0].getName());
    }

    @Test
    public void joinAddsStudentAndDisplaysTicket() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "1\n1\n Ana \n2\n4\n3\n");
        StudentRequest request = session.getWaitingStudents()[0];
        assertEquals("Ana", request.getName());
        assertEquals(HelpType.CONCEPT, request.getHelpType());
        assertEquals(StudentStatus.WAITING, request.getStatus());
        assertTrue(output.contains("Your ticket is " + request.getTicket() + "."));
        assertFalse(output.contains("1. " + request.getTicket() + " Ana"));
    }

    @Test
    public void blankNameIsRejectedAndNextJoinWorks() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "1\n1\n   \nBen\n1\n4\n3\n");
        assertTrue(output.contains("Name can't be blank."));
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals("Ben", session.getWaitingStudents()[0].getName());
    }

    @Test
    public void invalidHelpTypesRepromptWithoutAddingExtraStudents() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "1\n1\nAna\nabc\n0\n99\n\n3\n4\n3\n");
        assertTrue(output.contains("Invalid help type."));
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals(HelpType.SETUP, session.getWaitingStudents()[0].getHelpType());
    }

    @Test
    public void positionDisplaysModelPosition() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        session.joinLine("Ana", HelpType.CONCEPT);
        int ticket = session.joinLine("Ben", HelpType.OTHER);
        String output = runInput(session, "1\n2\n" + ticket + "\n4\n3\n");
        assertTrue(output.contains("Your position is 2."));
        assertEquals(2, session.getWaitingStudents().length);
    }

    @Test
    public void cancelRemovesOnlyChosenWaitingStudent() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        int next = session.joinLine("Ben", HelpType.OTHER);
        String output = runInput(session, "1\n3\n" + ticket + "\n4\n3\n");
        assertTrue(output.contains("Request cancelled."));
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals(next, session.getWaitingStudents()[0].getTicket());
        assertEquals(1, session.getPosition(next));
    }

    @Test
    public void positionTextTicketDoesNotChangeLine() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        String output = runInput(session, "1\n2\nabc\n" + ticket + "\n4\n3\n");
        assertTrue(output.contains("Invalid ticket."));
        assertTrue(output.contains("Your position is 1."));
        assertEquals(1, session.getWaitingStudents().length);
    }

    @Test
    public void positionOverflowTicketDoesNotChangeLine() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        String output = runInput(session, "1\n2\n2147483648\n" + ticket + "\n4\n3\n");
        assertTrue(output.contains("Invalid ticket."));
        assertTrue(output.contains("Your position is 1."));
        assertEquals(1, session.getWaitingStudents().length);
    }

    @Test
    public void positionUnknownTicketDoesNotChangeLine() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        String output = runInput(session, "1\n2\n0\n" + ticket + "\n4\n3\n");
        assertTrue(output.contains("Invalid ticket."));
        assertTrue(output.contains("Your position is 1."));
        assertEquals(1, session.getWaitingStudents().length);
    }

    @Test
    public void positionNegativeTicketDoesNotChangeLine() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        String output = runInput(session, "1\n2\n-1\n" + ticket + "\n4\n3\n");
        assertTrue(output.contains("Invalid ticket."));
        assertTrue(output.contains("Your position is 1."));
        assertEquals(1, session.getWaitingStudents().length);
    }

    @Test
    public void cancelTextTicketDoesNotChangeLine() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        String output = runInput(session, "1\n3\nabc\n" + ticket + "\n4\n3\n");
        assertTrue(output.contains("Invalid ticket."));
        assertTrue(output.contains("Request cancelled."));
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void cancelOverflowTicketDoesNotChangeLine() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        String output = runInput(session, "1\n3\n2147483648\n" + ticket + "\n4\n3\n");
        assertTrue(output.contains("Invalid ticket."));
        assertTrue(output.contains("Request cancelled."));
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void cancelUnknownTicketDoesNotChangeLine() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        String output = runInput(session, "1\n3\n0\n" + ticket + "\n4\n3\n");
        assertTrue(output.contains("Invalid ticket."));
        assertTrue(output.contains("Request cancelled."));
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void cancelNegativeTicketDoesNotChangeLine() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        String output = runInput(session, "1\n3\n-1\n" + ticket + "\n4\n3\n");
        assertTrue(output.contains("Invalid ticket."));
        assertTrue(output.contains("Request cancelled."));
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void cancelledTicketCannotBeCancelledOrLocatedAgain() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        session.cancel(ticket);
        String output = runInput(session, "1\n3\n" + ticket + "\n");
        assertTrue(output.contains("Ticket is not waiting."));
        assertFalse(output.contains("Request cancelled."));
        assertFalse(output.contains("Your position is"));
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void wrongPinDoesNotOpenInstructorMenu() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        session.joinLine("Ana", HelpType.CONCEPT);
        String output = runInput(session, "2\n1234\n3\n");
        assertTrue(output.contains("Access denied."));
        assertFalse(output.contains("1. Call next"));
        assertNull(session.getCurrentStudent());
        assertEquals(1, session.getWaitingStudents().length);
    }

    @Test
    public void invalidInstructorTextReturnsToMainMenu() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "2\n42\nabc\n5\n1\n1\nAna\n1\n4\n3\n");
        assertTrue(output.contains("Invalid input! Try again."));
        assertEquals(1, session.getWaitingStudents().length);
        assertNull(session.getCurrentStudent());
    }

    @Test
    public void invalidInstructorOutOfRangeReturnsToMainMenu() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "2\n42\n9\n5\n1\n1\nAna\n1\n4\n3\n");
        assertTrue(output.contains("Invalid input! Try again."));
        assertEquals(1, session.getWaitingStudents().length);
        assertNull(session.getCurrentStudent());
    }

    @Test
    public void invalidInstructorBlankReturnsToMainMenu() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "2\n42\n\n5\n1\n1\nAna\n1\n4\n3\n");
        assertTrue(output.contains("Invalid input! Try again."));
        assertEquals(1, session.getWaitingStudents().length);
        assertNull(session.getCurrentStudent());
    }

    @Test
    public void instructorCanCallCompleteAndCallNext() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int first = session.joinLine("Ana", HelpType.CONCEPT);
        int second = session.joinLine("Ben", HelpType.OTHER);
        // Keep Ana so we can check her status after she leaves the line.
        StudentRequest ana = session.getWaitingStudents()[0];
        String output = runInput(session, "2\n42\n1\n2\n1\n5\n");
        assertTrue(output.contains("Ticket " + first + ": Ana"));
        assertTrue(output.contains("Ticket " + second + ": Ben"));
        assertEquals(StudentStatus.SERVED, ana.getStatus());
        assertEquals(second, session.getCurrentStudent().getTicket());
        assertEquals(StudentStatus.BEING_HELPED, session.getCurrentStudent().getStatus());
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void callNextWhileBusyKeepsCurrentAndWaitingStudents() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int first = session.joinLine("Ana", HelpType.CONCEPT);
        int second = session.joinLine("Ben", HelpType.OTHER);
        session.callNext();
        String output = runInput(session, "2\n42\n1\n5\n");
        assertTrue(output.contains("Complete the current student first."));
        assertEquals(first, session.getCurrentStudent().getTicket());
        assertEquals(second, session.getWaitingStudents()[0].getTicket());
    }

    @Test
    public void emptyInstructorActionsReportErrorsAndAllowRecovery() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "2\n42\n1\n2\n5\n1\n1\nAna\n1\n4\n3\n");
        assertTrue(output.contains("The line is empty."));
        assertTrue(output.contains("No student is being helped."));
        assertNull(session.getCurrentStudent());
        assertEquals(1, session.getWaitingStudents().length);
    }

    @Test
    public void showLineUsesWaitingOrderAndSkipsCancelledStudents() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int first = session.joinLine("Ana", HelpType.CONCEPT);
        int cancelled = session.joinLine("Ben", HelpType.OTHER);
        int last = session.joinLine("Cam", HelpType.SETUP);
        session.cancel(cancelled);
        String output = runInput(session, "2\n42\n3\n5\n");
        String firstRow = "1. " + first + " Ana";
        String lastRow = "2. " + last + " Cam";
        assertTrue(output.contains(firstRow));
        assertTrue(output.contains(lastRow));
        // A smaller index means the first student was printed earlier.
        assertTrue(output.indexOf(firstRow) < output.indexOf(lastRow));
        assertFalse(output.contains("Ben"));
        assertEquals(2, session.getWaitingStudents().length);
    }

    @Test
    public void instructorCanRequeueCurrentStudentToBack() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int first = session.joinLine("Ana", HelpType.CONCEPT);
        int second = session.joinLine("Ben", HelpType.OTHER);
        session.callNext();

        String output = runInput(session, "2\n42\n4\n5\n");

        assertTrue(output.contains("Ticket " + first + ": Ana"));
        assertTrue(output.contains("4. Requeue current"));
        assertNull(session.getCurrentStudent());
        assertEquals(second, session.getWaitingStudents()[0].getTicket());
        assertEquals(first, session.getWaitingStudents()[1].getTicket());
        assertEquals(StudentStatus.WAITING,
            session.getWaitingStudents()[1].getStatus());
    }

    @Test
    public void instructorRequeueReportsNoCurrentStudent() {
        OfficeHoursSession session = new OfficeHoursSession("42");

        String output = runInput(session, "2\n42\n4\n5\n");

        assertTrue(output.contains("No student is being helped."));
        assertNull(session.getCurrentStudent());
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void showEmptyLineAndBackDoNotChangeSession() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "2\n42\n3\n5\n3\n");
        assertTrue(output.contains("The line is empty."));
        assertFalse(output.contains("Invalid input!"));
        assertTrue(session.isLineEmpty());
        assertNull(session.getCurrentStudent());
    }

    @Test
    public void endOfInputAtMainKeepsSessionUnchanged() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ben", HelpType.OTHER);
        runInput(session, "");
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals(ticket, session.getWaitingStudents()[0].getTicket());
        assertNull(session.getCurrentStudent());
    }

    @Test
    public void endOfInputAtNameKeepsSessionUnchanged() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ben", HelpType.OTHER);
        runInput(session, "1\n1\n");
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals(ticket, session.getWaitingStudents()[0].getTicket());
        assertNull(session.getCurrentStudent());
    }

    @Test
    public void endOfInputAtHelpTypeKeepsSessionUnchanged() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ben", HelpType.OTHER);
        runInput(session, "1\n1\nAna\n");
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals(ticket, session.getWaitingStudents()[0].getTicket());
        assertNull(session.getCurrentStudent());
    }

    @Test
    public void endOfInputAtPositionTicketKeepsSessionUnchanged() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ben", HelpType.OTHER);
        runInput(session, "1\n2\n");
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals(ticket, session.getWaitingStudents()[0].getTicket());
        assertNull(session.getCurrentStudent());
    }

    @Test
    public void endOfInputAtCancelTicketKeepsSessionUnchanged() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ben", HelpType.OTHER);
        runInput(session, "1\n3\n");
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals(ticket, session.getWaitingStudents()[0].getTicket());
        assertNull(session.getCurrentStudent());
    }

    @Test
    public void endOfInputAtInstructorChoiceKeepsSessionUnchanged() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ben", HelpType.OTHER);
        String output = runInput(session, "2\n42\n");
        assertFalse(output.contains("Invalid input!"));
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals(ticket, session.getWaitingStudents()[0].getTicket());
        assertNull(session.getCurrentStudent());
    }

    /** Main menu errors tell the user which choices are valid. */
    @Test
    public void invalidMainChoiceShowsValidRange() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "abc\n3\n");
        assertTrue(output.contains("Enter a number from 1 to 3."));
    }

    /** Help type errors tell the user which choices are valid. */
    @Test
    public void invalidHelpTypeShowsValidRange() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "1\n1\nAna\n9\n1\n4\n3\n");
        assertTrue(output.contains("Enter a number from 1 to 4."));
        assertEquals(1, session.getWaitingStudents().length);
    }

    /** Instructor menu errors tell the user which choices are valid. */
    @Test
    public void invalidInstructorChoiceShowsValidRange() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "2\n42\n7\n5\n3\n");
        assertTrue(output.contains("Enter a number from 1 to 5."));
    }
    /** Calls Ana, requeues her, and checks the updated line on screen. */
    @Test
    public void requeueShowsUpdatedOrderAndKeepsRequestDetails() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int anaTicket = session.joinLine("Ana", HelpType.CONCEPT);
        int benTicket = session.joinLine("Ben", HelpType.OTHER);
        int camTicket = session.joinLine("Cam", HelpType.SETUP);
        StudentRequest ana = session.getWaitingStudents()[0];

        // Instructor menu, PIN, call next, requeue, show line, back, quit.
        String output = runInput(session, "2\n42\n1\n4\n3\n5\n3\n");

        StudentRequest[] waiting = session.getWaitingStudents();
        assertEquals(3, waiting.length);
        assertEquals(benTicket, waiting[0].getTicket());
        assertEquals(camTicket, waiting[1].getTicket());
        assertEquals(anaTicket, waiting[2].getTicket());
        assertEquals(ana, waiting[2]);
        assertEquals("Ana", waiting[2].getName());
        assertEquals(HelpType.CONCEPT, waiting[2].getHelpType());
        assertEquals(StudentStatus.WAITING, ana.getStatus());
        assertNull(session.getCurrentStudent());
        String benRow = "1. " + benTicket + " Ben";
        String camRow = "2. " + camTicket + " Cam";
        String anaRow = "3. " + anaTicket + " Ana";
        assertTrue(output.contains(benRow));
        assertTrue(output.contains(camRow));
        assertTrue(output.contains(anaRow));
        assertTrue(output.indexOf(benRow) < output.indexOf(camRow));
        assertTrue(output.indexOf(camRow) < output.indexOf(anaRow));
    }

    /** Checks service order after requeue while a cancelled entry is present. */
    @Test
    public void requeueThenServeSkipsCancelledStudent() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int anaTicket = session.joinLine("Ana", HelpType.CONCEPT);
        int benTicket = session.joinLine("Ben", HelpType.OTHER);
        session.joinLine("Cam", HelpType.SETUP);
        StudentRequest ana = session.getWaitingStudents()[0];
        StudentRequest ben = session.getWaitingStudents()[1];
        StudentRequest cam = session.getWaitingStudents()[2];
        session.cancel(benTicket);

        // Call Ana, requeue Ana, call Cam, complete Cam, then call Ana again.
        runInput(session, "2\n42\n1\n4\n1\n2\n1\n5\n3\n");

        assertEquals(StudentStatus.CANCELLED, ben.getStatus());
        assertEquals(StudentStatus.SERVED, cam.getStatus());
        assertEquals(anaTicket, session.getCurrentStudent().getTicket());
        assertEquals(StudentStatus.BEING_HELPED, ana.getStatus());
        assertTrue(session.isLineEmpty());
    }

    /** A student can check the same ticket after being sent to the back. */
    @Test
    public void requeuedStudentCanCheckNewPositionAndCancel() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int anaTicket = session.joinLine("Ana", HelpType.CONCEPT);
        int benTicket = session.joinLine("Ben", HelpType.OTHER);
        StudentRequest ana = session.getWaitingStudents()[0];

        String output = runInput(session, "2\n42\n1\n4\n5\n1\n2\n"
            + anaTicket + "\n3\n" + anaTicket + "\n4\n3\n");

        assertTrue(output.contains("Your position is 2."));
        assertTrue(output.contains("Request cancelled."));
        assertEquals(StudentStatus.CANCELLED, ana.getStatus());
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals(benTicket, session.getWaitingStudents()[0].getTicket());
        assertNull(session.getCurrentStudent());
    }

    /** Requeue also works when there is only one student. */
    @Test
    public void onlyStudentCanBeRequeuedCalledAndCompleted() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        session.joinLine("Ana", HelpType.CONCEPT);
        StudentRequest ana = session.getWaitingStudents()[0];

        runInput(session, "2\n42\n1\n4\n1\n2\n5\n3\n");

        assertEquals(StudentStatus.SERVED, ana.getStatus());
        assertNull(session.getCurrentStudent());
        assertTrue(session.isLineEmpty());
    }

    /** A second requeue must not create another copy of the student. */
    @Test
    public void repeatedRequeueReportsErrorWithoutDuplicatingStudents() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int anaTicket = session.joinLine("Ana", HelpType.CONCEPT);
        int benTicket = session.joinLine("Ben", HelpType.OTHER);

        String output = runInput(session, "2\n42\n1\n4\n4\n5\n3\n");

        assertTrue(output.contains("No student is being helped."));
        assertEquals(2, session.getWaitingStudents().length);
        assertEquals(benTicket, session.getWaitingStudents()[0].getTicket());
        assertEquals(anaTicket, session.getWaitingStudents()[1].getTicket());
        assertEquals(StudentStatus.WAITING,
            session.getWaitingStudents()[1].getStatus());
        assertNull(session.getCurrentStudent());
    }

    /** An invalid requeue leaves the instructor menu usable. */
    @Test
    public void requeueWithoutCurrentStudentAllowsNextCall() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);

        String output = runInput(session, "2\n42\n4\n1\n5\n3\n");

        assertTrue(output.contains("No student is being helped."));
        assertEquals(ticket, session.getCurrentStudent().getTicket());
        assertEquals(StudentStatus.BEING_HELPED,
            session.getCurrentStudent().getStatus());
        assertTrue(session.isLineEmpty());
    }

    /** Bad menu choices do not prevent the next valid requeue. */
    @Test
    public void invalidInstructorChoicesAllowRequeue() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        session.callNext();

        String output = runInput(session, "2\n42\nabc\n0\n\n4\n5\n3\n");

        assertTrue(output.contains("Invalid input! Try again."));
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals(ticket, session.getWaitingStudents()[0].getTicket());
        assertEquals(StudentStatus.WAITING,
            session.getWaitingStudents()[0].getStatus());
        assertNull(session.getCurrentStudent());
    }

    /** A wrong PIN cannot change the student who is currently being helped. */
    @Test
    public void wrongPinKeepsCurrentStudentOutOfWaitingLine() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        session.joinLine("Ana", HelpType.CONCEPT);
        StudentRequest ana = session.callNext();

        String output = runInput(session, "2\nwrong\n3\n");

        assertTrue(output.contains("Access denied."));
        assertFalse(output.contains("4. Requeue current"));
        assertEquals(ana, session.getCurrentStudent());
        assertEquals(StudentStatus.BEING_HELPED, ana.getStatus());
        assertTrue(session.isLineEmpty());
    }

    /** Ending input after requeue keeps the completed change in the model. */
    @Test
    public void endOfInputAfterRequeueKeepsUpdatedLine() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);

        runInput(session, "2\n42\n1\n4\n");

        assertNull(session.getCurrentStudent());
        assertEquals(1, session.getWaitingStudents().length);
        assertEquals(ticket, session.getWaitingStudents()[0].getTicket());
        assertEquals(StudentStatus.WAITING,
            session.getWaitingStudents()[0].getStatus());
    }

    /** Ending input before choosing requeue must not move the current student. */
    @Test
    public void endOfInputBeforeRequeueKeepsCurrentStudent() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        session.joinLine("Ana", HelpType.CONCEPT);
        StudentRequest ana = session.callNext();

        runInput(session, "2\n42\n");

        assertEquals(ana, session.getCurrentStudent());
        assertEquals(StudentStatus.BEING_HELPED, ana.getStatus());
        assertTrue(session.isLineEmpty());
    }

    /** Student Back returns to the role menu without asking for a PIN. */
    @Test
    public void studentBackReturnsToRoleMenu() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "1\n4\n3\n");
        assertTrue(output.contains("4. Back"));
        assertTrue(output.indexOf("1. Student") < output.lastIndexOf("1. Student"));
        assertFalse(output.contains("PIN: "));
        assertFalse(output.contains("1. Call next"));
        assertFalse(output.contains("Invalid input!"));
        assertTrue(session.isLineEmpty());
    }

    /** Each role menu presents the requested actions and back choices. */
    @Test
    public void roleMenusShowAllRequestedChoices() {
        String output = runInput(new OfficeHoursSession("42"),
            "1\n4\n2\n42\n5\n3\n");

        assertTrue(output.contains("1. Student\n2. Instructor\n3. Quit"));
        assertTrue(output.contains("1. Join the line\n"
            + "2. Check position\n3. Cancel request\n4. Back"));
        assertTrue(output.contains("1. Call next\n2. Complete current\n"
            + "3. Show line\n4. Requeue current\n5. Back"));
        assertTrue(output.contains("Choice: "));
    }

    /** A bad student choice stays in the student menu and can recover. */
    @Test
    public void invalidStudentChoicesAllowJoin() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "1\nabc\n0\n5\n\n1\nAna\n2\n4\n3\n");
        assertTrue(output.contains("Enter a number from 1 to 4."));
        assertEquals(1, session.getWaitingStudents().length);
        assertFalse(output.contains("PIN: "));
    }

    /** Both roles can leave their menus, and every instructor entry needs a PIN. */
    @Test
    public void rolesCanSwitchAndInstructorMustAuthenticateAgain() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session,
            "1\n1\nAna\n2\n4\n2\n42\n1\n5\n2\nwrong\n1\n4\n3\n");
        assertTrue(output.contains("Ticket 1: Ana"));
        assertTrue(output.contains("Access denied."));
        assertFalse(output.contains("Invalid input!"));
        assertEquals("Ana", session.getCurrentStudent().getName());
    }

    /** Joining reports the sum ahead, rather than the new student's own time. */
    @Test
    public void joinDisplaysEstimatedWaitTime() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        session.joinLine("Ana", HelpType.DEBUGGING);
        session.joinLine("Ben", HelpType.CONCEPT);
        String output = runInput(session, "1\n1\nCam\n3\n4\n3\n");
        assertTrue(output.contains("Your ticket is 3."));
        assertTrue(output.contains("Estimated wait: 15 minutes (waiting line only)."));
        assertEquals(3, session.getWaitingStudents().length);
    }

    /** Position reports the model estimate after cancellation and requeue. */
    @Test
    public void positionDisplaysUpdatedWaitAfterRequeueAndCancellation() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ana = session.joinLine("Ana", HelpType.DEBUGGING);
        int ben = session.joinLine("Ben", HelpType.CONCEPT);
        session.joinLine("Cam", HelpType.SETUP);
        session.cancel(ben);
        session.callNext();
        session.requeueCurrent();
        String output = runInput(session, "1\n2\n" + ana + "\n4\n3\n");
        assertTrue(output.contains("Your position is 2."));
        assertTrue(output.contains("Estimated wait: 8 minutes (waiting line only)."));
        assertEquals(ana, session.getWaitingStudents()[1].getTicket());
    }

    @Test
    public void firstJoinDisplaysZeroMinutes() {
        String output = runInput(new OfficeHoursSession("42"),
            "1\n1\nAna\n1\n4\n3\n");
        assertTrue(output.contains("Estimated wait: 0 minutes (waiting line only)."));
    }

    @Test
    public void unknownTicketDoesNotDisplayAnEstimate() {
        String output = runInput(new OfficeHoursSession("42"), "1\n2\n999\n");
        assertTrue(output.contains("Ticket is not waiting."));
        assertFalse(output.contains("Estimated wait:"));
    }

    @Test
    public void endOfInputAtStudentMenuDoesNotChangeSession() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        String output = runInput(session, "1\n");
        assertTrue(output.contains("1. Join the line"));
        assertFalse(output.contains("Invalid input!"));
        assertTrue(session.isLineEmpty());
    }
    /** Negative input is an invalid action, not an end-of-input signal. */
    @Test
    public void negativeAndOverflowInstructorActionsAllowRecovery() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        String output = runInput(session, "2\n42\n-1\n2147483648\n1\n5\n3\n");
        assertTrue(output.contains("Enter a number from 1 to 5."));
        assertEquals(ticket, session.getCurrentStudent().getTicket());
    }
}
