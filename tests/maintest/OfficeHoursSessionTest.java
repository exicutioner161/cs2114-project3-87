package maintest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import main.OfficeHoursSession;
import student.HelpType;
import student.StudentRequest;
import student.StudentStatus;

public class OfficeHoursSessionTest {

    @Test
    public void constructorAcceptsPinAndRejectsMissingPins() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        assertTrue(session.checkPin("42"));
        assertThrows(IllegalArgumentException.class,
            () -> new OfficeHoursSession(null));
        assertThrows(IllegalArgumentException.class,
            () -> new OfficeHoursSession("   "));
    }

    @Test
    public void joinLineCreatesWaitingRequestAndAssignsTicketsInOrder() {
        OfficeHoursSession session = new OfficeHoursSession("42");

        assertEquals(1, session.joinLine("Alex", HelpType.CONCEPT));
        assertEquals(2, session.joinLine("Blair", HelpType.DEBUGGING));
        assertEquals(2, session.getWaitingStudents().length);
        assertEquals("Alex", session.getWaitingStudents()[0].getName());
        assertEquals(StudentStatus.WAITING,
            session.getWaitingStudents()[0].getStatus());
    }

    @Test
    public void joinLineRejectsMissingNameOrHelpType() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        assertThrows(IllegalArgumentException.class,
            () -> session.joinLine(null, HelpType.CONCEPT));
        assertThrows(IllegalArgumentException.class,
            () -> session.joinLine("   ", HelpType.SETUP));
        assertThrows(IllegalArgumentException.class,
            () -> session.joinLine("Alex", null));
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void getPositionReturnsWaitingPosition() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int first = session.joinLine("Alex", HelpType.CONCEPT);
        int second = session.joinLine("Blair", HelpType.DEBUGGING);

        assertEquals(1, session.getPosition(first));
        assertEquals(2, session.getPosition(second));
    }

    @Test
    public void getPositionRejectsUnknownCancelledOrNegativeTickets() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Alex", HelpType.CONCEPT);
        session.cancel(ticket);

        assertThrows(IllegalArgumentException.class,
            () -> session.getPosition(ticket));
        assertThrows(IllegalArgumentException.class,
            () -> session.getPosition(0));
        assertThrows(IllegalArgumentException.class,
            () -> session.getPosition(-1));
    }

    /** Counts a waiting request after cancelled entries are skipped. */
    @Test
    public void getPositionSkipsCancelledEntries() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int cancelled = session.joinLine("Alex", HelpType.CONCEPT);
        int waiting = session.joinLine("Blair", HelpType.DEBUGGING);
        session.cancel(cancelled);

        assertEquals(1, session.getPosition(waiting));
    }

    @Test
    public void cancelMarksWaitingRequestCancelled() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Alex", HelpType.CONCEPT);
        StudentRequest request = session.getWaitingStudents()[0];

        session.cancel(ticket);

        assertTrue(session.isLineEmpty());
        assertEquals(StudentStatus.CANCELLED, request.getStatus());
    }

    @Test
    public void cancelRejectsUnknownCancelledAndCurrentRequests() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int cancelled = session.joinLine("Alex", HelpType.CONCEPT);
        int current = session.joinLine("Blair", HelpType.DEBUGGING);
        session.cancel(cancelled);

        assertThrows(IllegalArgumentException.class,
            () -> session.cancel(cancelled));
        assertThrows(IllegalArgumentException.class,
            () -> session.cancel(999));
        session.callNext();
        assertThrows(IllegalArgumentException.class,
            () -> session.cancel(current));
    }

    @Test
    public void checkPinRequiresAnExactMatchingNonNullPin() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        assertTrue(session.checkPin("42"));
        assertFalse(session.checkPin(" 42 "));
        assertFalse(session.checkPin("123"));
        assertFalse(session.checkPin(null));
    }

    @Test
    public void callNextSetsCurrentAndSkippedCancelledStudentsAreRemoved() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int first = session.joinLine("Alex", HelpType.CONCEPT);
        int second = session.joinLine("Blair", HelpType.DEBUGGING);
        session.cancel(first);

        StudentRequest called = session.callNext();

        assertEquals(second, called.getTicket());
        assertSame(called, session.getCurrentStudent());
        assertEquals(StudentStatus.BEING_HELPED, called.getStatus());
    }

    @Test
    public void callNextRejectsBusyAndEmptySessions() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        session.joinLine("Alex", HelpType.CONCEPT);
        session.callNext();
        IllegalStateException busy = assertThrows(
            IllegalStateException.class, session::callNext);
        assertEquals("Complete the current student first.", busy.getMessage());

        session.completeCurrent();
        IllegalStateException empty = assertThrows(
            IllegalStateException.class, session::callNext);
        assertEquals("The line is empty.", empty.getMessage());
    }

    /** Removes every cancelled entry before reporting an empty line. */
    @Test
    public void callNextRejectsWhenAllStudentsAreCancelled() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int first = session.joinLine("Alex", HelpType.CONCEPT);
        int second = session.joinLine("Blair", HelpType.DEBUGGING);
        session.cancel(first);
        session.cancel(second);

        IllegalStateException error = assertThrows(
            IllegalStateException.class, session::callNext);

        assertEquals("The line is empty.", error.getMessage());
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void completeCurrentServesAndClearsCurrentRequest() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        session.joinLine("Alex", HelpType.CONCEPT);
        StudentRequest called = session.callNext();

        StudentRequest completed = session.completeCurrent();

        assertSame(called, completed);
        assertEquals(StudentStatus.SERVED, completed.getStatus());
        assertNull(session.getCurrentStudent());
    }

    @Test
    public void completeCurrentRejectsIdleSession() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        IllegalStateException error = assertThrows(
            IllegalStateException.class, session::completeCurrent);
        assertEquals("No student is being helped.", error.getMessage());
    }

    @Test
    public void getCurrentStudentReturnsNullOrTheHelpedRequest() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        assertNull(session.getCurrentStudent());
        session.joinLine("Alex", HelpType.CONCEPT);
        StudentRequest called = session.callNext();
        assertSame(called, session.getCurrentStudent());
    }

    @Test
    public void getWaitingStudentsReturnsArrivalOrderAndExcludesCancelled() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int first = session.joinLine("Alex", HelpType.CONCEPT);
        int second = session.joinLine("Blair", HelpType.DEBUGGING);
        session.cancel(first);

        StudentRequest[] waiting = session.getWaitingStudents();

        assertEquals(1, waiting.length);
        assertEquals(second, waiting[0].getTicket());
        assertEquals("Blair", waiting[0].getName());
    }

    @Test
    public void isLineEmptyTracksWaitingRequests() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        assertTrue(session.isLineEmpty());
        session.joinLine("Alex", HelpType.CONCEPT);
        assertFalse(session.isLineEmpty());
        session.callNext();
        assertTrue(session.isLineEmpty());
        session.completeCurrent();
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void requeueCurrentMovesSameRequestToBackAsWaiting() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        session.joinLine("Alex", HelpType.CONCEPT);
        session.joinLine("Blair", HelpType.DEBUGGING);
        StudentRequest alex = session.callNext();

        StudentRequest requeued = session.requeueCurrent();

        assertSame(alex, requeued);
        assertNull(session.getCurrentStudent());
        assertEquals(StudentStatus.WAITING, requeued.getStatus());
        StudentRequest[] waiting = session.getWaitingStudents();
        assertEquals(2, waiting.length);
        assertEquals("Blair", waiting[0].getName());
        assertEquals("Alex", waiting[1].getName());
        assertEquals(alex.getTicket(), waiting[1].getTicket());
        assertEquals("Blair", session.callNext().getName());
    }

    @Test
    public void requeueCurrentRejectsIdleSession() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        IllegalStateException error = assertThrows(
            IllegalStateException.class, session::requeueCurrent);
        assertEquals("No student is being helped.", error.getMessage());
    }

    @Test
    public void cancelledStudentsAreSkipped() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int first = session.joinLine("Alex", HelpType.CONCEPT);
        session.joinLine("Blair", HelpType.DEBUGGING);
        session.cancel(first);
        assertEquals("Blair", session.callNext().getName());
    }

    @Test
<<<<<<< Updated upstream
    public void waitTimeSumsOnlyStudentsAheadWithoutChangingOrder() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int a = session.joinLine("Ana", HelpType.DEBUGGING);
        int b = session.joinLine("Ben", HelpType.CONCEPT);
        int c = session.joinLine("Cam", HelpType.SETUP);
        int d = session.joinLine("Dan", HelpType.OTHER);
        int e = session.joinLine("Eve", HelpType.CONCEPT);
        assertEquals(0, session.getEstimatedWaitTime(a));
        assertEquals(10, session.getEstimatedWaitTime(b));
        assertEquals(15, session.getEstimatedWaitTime(c));
        assertEquals(23, session.getEstimatedWaitTime(d));
        assertEquals(30, session.getEstimatedWaitTime(e));
        assertEquals(30, session.getEstimatedWaitTime(e));
        assertEquals(5, session.getWaitingStudents().length);
        assertEquals(a, session.callNext().getTicket());
    }

    @Test
    public void waitTimeSkipsCancelledRequestsAtFrontAndMiddle() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int a = session.joinLine("Ana", HelpType.DEBUGGING);
        session.joinLine("Ben", HelpType.CONCEPT);
        int c = session.joinLine("Cam", HelpType.SETUP);
        int d = session.joinLine("Dan", HelpType.OTHER);
        session.cancel(a);
        session.cancel(c);
        assertEquals(5, session.getEstimatedWaitTime(d));
        assertEquals(2, session.getWaitingStudents().length);
    }

    @Test
    public void waitTimeExcludesCurrentStudentAndUpdatesAfterRequeue() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int a = session.joinLine("Ana", HelpType.DEBUGGING);
        int b = session.joinLine("Ben", HelpType.CONCEPT);
        int c = session.joinLine("Cam", HelpType.SETUP);
        session.callNext();
        assertEquals(0, session.getEstimatedWaitTime(b));
        assertEquals(5, session.getEstimatedWaitTime(c));
        session.requeueCurrent();
        assertEquals(13, session.getEstimatedWaitTime(a));
        session.callNext();
        session.completeCurrent();
        assertEquals(8, session.getEstimatedWaitTime(a));
    }

    @Test
    public void waitTimeRejectsEmptyUnknownAndNonpositiveTickets() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        assertThrows(IllegalArgumentException.class, () -> session.getEstimatedWaitTime(1));
        session.joinLine("Ana", HelpType.CONCEPT);
        assertThrows(IllegalArgumentException.class, () -> session.getEstimatedWaitTime(999));
        assertThrows(IllegalArgumentException.class, () -> session.getEstimatedWaitTime(0));
        assertThrows(IllegalArgumentException.class, () -> session.getEstimatedWaitTime(-1));
        assertEquals(1, session.getWaitingStudents().length);
    }

    @Test
    public void waitTimeRejectsCancelledCurrentAndServedTickets() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int a = session.joinLine("Ana", HelpType.CONCEPT);
        int b = session.joinLine("Ben", HelpType.OTHER);
        session.cancel(a);
        assertThrows(IllegalArgumentException.class, () -> session.getEstimatedWaitTime(a));
        session.callNext();
        assertThrows(IllegalArgumentException.class, () -> session.getEstimatedWaitTime(b));
        session.completeCurrent();
        assertThrows(IllegalArgumentException.class, () -> session.getEstimatedWaitTime(b));
        assertTrue(session.isLineEmpty());
    }

    @Test
    public void singleStudentRequeueKeepsSameRequestAndZeroWait() {
        OfficeHoursSession session = new OfficeHoursSession("42");
        int ticket = session.joinLine("Ana", HelpType.CONCEPT);
        StudentRequest request = session.callNext();
        assertSame(request, session.requeueCurrent());
        assertNull(session.getCurrentStudent());
        assertSame(request, session.getWaitingStudents()[0]);
        assertEquals(StudentStatus.WAITING, request.getStatus());
        assertEquals(0, session.getEstimatedWaitTime(ticket));
        assertThrows(IllegalStateException.class, () -> session.requeueCurrent());
        assertEquals(1, session.getWaitingStudents().length);
        assertSame(request, session.callNext());
        assertSame(request, session.completeCurrent());
        assertEquals(StudentStatus.SERVED, request.getStatus());
    }
=======
public void estimateWaitMinutesIsZeroForFirstInLine() {
    OfficeHoursSession session = new OfficeHoursSession("42");
    int first = session.joinLine("Alex", HelpType.CONCEPT);

    assertEquals(0, session.estimateWaitMinutes(first));
}

@Test
public void estimateWaitMinutesSumsMinutesOfStudentsAhead() {
    OfficeHoursSession session = new OfficeHoursSession("42");
    session.joinLine("Alex", HelpType.CONCEPT);
    session.joinLine("Blair", HelpType.DEBUGGING);
    int third = session.joinLine("Casey", HelpType.SETUP);

    int expected = HelpType.CONCEPT.getMinutes()
        + HelpType.DEBUGGING.getMinutes();
    assertEquals(expected, session.estimateWaitMinutes(third));
}

@Test
public void estimateWaitMinutesDoesNotCountOwnType() {
    OfficeHoursSession session = new OfficeHoursSession("42");
    session.joinLine("Alex", HelpType.CONCEPT);
    int second = session.joinLine("Blair", HelpType.DEBUGGING);

    assertEquals(HelpType.CONCEPT.getMinutes(),
        session.estimateWaitMinutes(second));
}

@Test
public void estimateWaitMinutesSkipsCancelledStudents() {
    OfficeHoursSession session = new OfficeHoursSession("42");
    session.joinLine("Alex", HelpType.CONCEPT);
    int cancelled = session.joinLine("Blair", HelpType.DEBUGGING);
    int third = session.joinLine("Casey", HelpType.SETUP);
    session.cancel(cancelled);

    assertEquals(HelpType.CONCEPT.getMinutes(),
        session.estimateWaitMinutes(third));
}

@Test
public void estimateWaitMinutesDropsAfterCallNext() {
    OfficeHoursSession session = new OfficeHoursSession("42");
    session.joinLine("Alex", HelpType.CONCEPT);
    int second = session.joinLine("Blair", HelpType.DEBUGGING);
    session.callNext();

    assertEquals(0, session.estimateWaitMinutes(second));
}

@Test
public void estimateWaitMinutesCountsRequeuedStudentAtBack() {
    OfficeHoursSession session = new OfficeHoursSession("42");
    int first = session.joinLine("Alex", HelpType.CONCEPT);
    int second = session.joinLine("Blair", HelpType.DEBUGGING);
    session.callNext();
    session.requeueCurrent();

    assertEquals(0, session.estimateWaitMinutes(second));
    assertEquals(HelpType.DEBUGGING.getMinutes(),
        session.estimateWaitMinutes(first));
}

@Test
public void estimateWaitMinutesRejectsUnknownCancelledOrCurrentTickets() {
    OfficeHoursSession session = new OfficeHoursSession("42");
    int cancelled = session.joinLine("Alex", HelpType.CONCEPT);
    int current = session.joinLine("Blair", HelpType.DEBUGGING);
    session.cancel(cancelled);
    session.callNext();

    assertThrows(IllegalArgumentException.class,
        () -> session.estimateWaitMinutes(cancelled));
    assertThrows(IllegalArgumentException.class,
        () -> session.estimateWaitMinutes(current));
    assertThrows(IllegalArgumentException.class,
        () -> session.estimateWaitMinutes(999));
    assertThrows(IllegalArgumentException.class,
        () -> session.estimateWaitMinutes(-1));
}
>>>>>>> Stashed changes
}
