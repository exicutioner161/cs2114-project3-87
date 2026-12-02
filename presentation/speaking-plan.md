# D5 presentation and live demo

Suggested speakers: Rahul, Brian, Zayd, Gao. Confirm this allocation with the team.
Canvas says 10 minutes in the instructions and 3 minutes in parts of the rubric. The full plan below is 9 minutes 55 seconds, including a 3-minute live demo. A 3-minute total fallback follows it.

## Full presentation

| Slide | Speaker | Time |
| --- | --- | --- |
| 1 Title | Rahul | 0:20 |
| 2 MVP menus | Rahul | 0:45 |
| 3 System diagram | Brian | 0:55 |
| 4 Changes from plan | Brian | 0:45 |
| 5 Requeue | Brian | 0:45 |
| 6 Wait estimate | Zayd | 0:45 |
| 7 Live demo and tests | Gao | 3:00 |
| 8 MVC benefits and overhead | Gao | 0:55 |
| 9 AI reflection and evidence | Gao | 0:55 |
| 10 Limits and next design | Rahul | 0:30 |

### Simple speaking notes

**1, Rahul:** Our project is Queue the Next Student. It manages an office-hours line using a linked queue. Students can join and check their place, and instructors can manage requests. Our public repository is on the title slide.

**2, Rahul:** We have separate menus for students and instructors. Students get a ticket when they join. They can check their position or cancel. Instructors enter the PIN set at startup. They can call the next student, complete a request, show the line or requeue the current student. Back returns to the role menu.

**3, Brian:** The app creates our objects. The controller reads choices through ConsoleView and calls the model. OfficeHoursSession owns the queue and the rules. LinkedQueue handles FIFO storage. StudentRequest keeps the ticket, name, help type and status. The view only reads and prints text. It does not decide who comes next.

**4, Brian:** Our earlier build still needed separate role menus and estimated wait time. Both now work. We also kept the instructor menu open so the instructor does not need to enter the PIN between each action. Joining shows a ticket and estimate instead of the full list of names. The estimate is our completed stretch goal.

**5, Brian:** Requeue was our D4 change. If Ana is being helped and Ben and Cam are waiting, requeue puts Ana after Cam. It keeps Ana's original ticket and request object. The status changes back to WAITING, and the current slot becomes empty. If there is no current student, we show an error and keep the line unchanged.

**6, Zayd:** The estimate adds the help minutes of waiting students ahead. Debug is ten minutes and Concept is five, so the next student sees fifteen minutes. Cancelled students do not count. We do not track remaining time for the student currently being helped. The method only reads the line, so checking the estimate does not move anyone.

**7, Gao:** I will run the program and show the main paths. Watch the ticket and estimate after joining. Then I will cancel a request and requeue the current student. The ticket stays the same, but the position changes. I will also enter bad input to show that the program recovers. Finally, I will run our tests.

**8, Gao:** Separation of concerns now means clear responsibilities to me. The session decides the queue state, the controller handles the choices, and the view prints the result. Adding requeue and wait time did not require changes to ConsoleView. The extra work was updating scripted inputs when the menus changed. We use separate model and controller tests. The controller tests check both the messages and the queue state. Next time, I would draw the status changes and Back paths earlier.

**9, Gao:** In Project 1, I asked AI questions about methods. In Project 2, I mainly used it to learn linked-chain structure, syntax and use. In Project 3, I asked for code and test help with simple Java. The slide shows a translated part of my actual request and a short code excerpt. AI helped expand the edge cases, including bad input and cancelled tickets. It still needed the correct menu flow and project context. I reviewed the earlier additions and have now finished reviewing all the D5 changes and presentation materials.

**10, Rahul:** The app works for one console session. It does not save requests after exit, and the estimate uses fixed help times. For a future version, we would first define elapsed-time rules and document the menu paths. We can now explain and test each layer separately.

## Three-minute live demo

Compile before presenting. Keep a second terminal ready to run the JUnit command from README. Start a fresh app, not ConsoleViewDemo.

| Time | Action | Expected result |
| --- | --- | --- |
| 0:00–0:20 | Blank PIN, then 4321. Enter role 9, then 1 Student. | Blank PIN and role error recover. |
| 0:20–0:55 | Student 1 Join Ana / help 1. Join Ben / help 2. Join Cara / help 3. | Tickets 1, 2, 3. Estimates 0, 10, 15. |
| 0:55–1:15 | Student 2 Check ticket 3. Student 3 Cancel ticket 3. Student 4 Back. | Position 3 and estimate 15, then cancellation. |
| 1:15–1:35 | Role 2, wrong PIN. Role 2 again, PIN 4321. Instructor 4 Requeue. | Access denied, then no-current-student error. |
| 1:35–2:10 | Instructor 1 Call, 4 Requeue, 3 Show line. | Ana keeps ticket 1. Line shows Ben then Ana. |
| 2:10–2:30 | Instructor 1 Call Ben, 2 Complete, 5 Back. Role 1 Student, 2 Check ticket 1. | Ana is position 1, estimate 0. |
| 2:30–3:00 | Student 4 Back, role 3 Quit. Run JUnit. | 155 tests successful, 0 failed in this build. |

`demo-input.txt` contains these exact inputs. For rehearsal only:

```sh
java -cp bin main.OfficeHoursApp < presentation/demo-input.txt
```

For the live demo, type the choices so you can explain each result. The transcript in `demo-output.txt` is a backup, not a replacement for running the app live.

## If the whole slot is only three minutes

- 0:00–0:20 Rahul: title and MVP, slide 1/2.
- 0:20–0:45 Brian: diagram and D4 requeue, slide 3/5.
- 0:45–1:00 Zayd: wait estimate stretch goal, slide 6.
- 1:00–2:25 Gao: live join two students, wrong PIN, call/requeue/show line, run tests, slide 7.
- 2:25–2:45 Gao: MVC benefit/overhead and AI change, slides 8/9.
- 2:45–3:00 Rahul: spec changes, limits and close, slide 4/10.

This version is tight. Ask the instructor which timing applies and rehearse with a timer.

## Before submission

1. Review the new branch and compare Brian's and Zayd's latest work before merging.
2. Each person must be able to explain their own code or tests. Read the attribution table and correct it if needed.
3. Gao has completed and reviewed his reflection. The other members must write their own reflections.
4. Ask each member to add their own P1/P2/P3 AI experience to the discussion. Slide 9 explicitly describes Gao's experience because that is the history supplied.
5. Upload the PDF to Canvas (the rubric explicitly says PDF). PPTX is included for editing and is also an allowed upload type in the assignment page.
