# Queue the Next Student

CS 2114 Project 3, Group 87. Public repository: https://github.com/exicutioner161/cs2114-project3-87

This console program manages one office-hours line. Students join, check their position and estimated wait, or cancel. An instructor sets a PIN at startup and uses it to call, complete, requeue, or list students.

## Compile, test, and run

Use **JDK 17 or newer**. Run these commands from the repository root on macOS/Linux. JUnit 5 is included in `lib/`.

```sh
mkdir -p bin
find src tests -name '*.java' > /tmp/project3-sources.txt
javac -d bin -cp lib/junit-platform-console-standalone-1.10.2.jar @/tmp/project3-sources.txt
java -jar lib/junit-platform-console-standalone-1.10.2.jar execute -cp bin --scan-classpath
java -cp bin main.OfficeHoursApp
```

For Windows PowerShell, use:

```powershell
New-Item -ItemType Directory -Force bin
Get-ChildItem src,tests -Recurse -Filter *.java | ForEach-Object FullName | Set-Content sources.txt
javac -d bin -cp lib/junit-platform-console-standalone-1.10.2.jar "@sources.txt"
java -jar lib/junit-platform-console-standalone-1.10.2.jar execute -cp bin --scan-classpath
java -cp bin main.OfficeHoursApp
```

In Eclipse, select Java 17, add `src` and `tests` as source folders, and add the included JUnit jar to the build path. Run `main.OfficeHoursApp` as a Java Application. Run the `tests` folder as JUnit Test. Clean the project after pulling menu changes. In VS Code, open the repository with the Java extensions installed.

## Menus

Set a nonblank PIN first. This is a classroom app on one shared console, not a secure multi-user login system.

```text
Role menu:        1 Student   2 Instructor   3 Quit
Student menu:     1 Join      2 Check position   3 Cancel   4 Back
Instructor menu: enter PIN, then
                  1 Call next   2 Complete current   3 Show line
                  4 Requeue current   5 Back
Help types:       1 Debug (10 min)   2 Concept (5 min)
                  3 Setup (8 min)   4 Other (7 min)
```

The instructor menu stays open until Back. Entering it again requires the PIN again. End of input exits cleanly. Invalid choices show their valid range. Blank names, bad help types and invalid tickets re-prompt without adding or removing requests.

## Features and design

- **MVP:** FIFO waiting line, tickets, positions, cancellation, PIN-protected instructor actions, completion, and instructor line display.
- **D4 change:** `requeueCurrent()` sends the current student to the back, keeps the same request and ticket, sets its status to WAITING, and clears the current slot.
- **Stretch:** `getEstimatedWaitTime(ticket)` sums default help minutes for waiting students ahead. The controller displays it after joining and checking position.

The estimate excludes cancelled requests, the student's own help time, and the current student's remaining time. We do not track elapsed service time. Zero means nobody is waiting ahead, not a promise of immediate service. A ticket that is cancelled, current, served or unknown has no waiting estimate.

```mermaid
flowchart LR
    App[OfficeHoursApp: creates objects] --> C[OfficeHoursController: menus and validation]
    C --> V[ConsoleView: reads and prints text]
    C --> S[OfficeHoursSession: line rules and estimates]
    S --> Q[LinkedQueue of StudentRequest]
    S --> R[StudentRequest: ticket, name, help type, status]
    R --> H[HelpType]
    R --> T[StudentStatus]
```

`ConsoleView` imports no model classes. `OfficeHoursSession` reads no keyboard input and prints nothing. `LinkedQueue` stores nodes in FIFO order and is actually used by the session. The controller combines model results with display text. `OfficeHoursApp` creates the session and starts the controller.

## Changes from the earlier plan

The archived D4 README in `docs/D4-notes.md` records the earlier plan and division of work.

| Change | Reason |
| --- | --- |
| Finish separate Student and Instructor menus | Match the team's planned role flows and keep student screens focused. |
| Add wait estimates in the model | Reuse HelpType minutes and keep the arithmetic independent of console output. |
| Return the request from requeueCurrent | Let the controller identify the student without searching the queue again. |
| Keep the instructor submenu open | Avoid entering the PIN between Call next and Requeue. |
| Read the PIN at startup | Remove the earlier hard-coded PIN. |
| Do not print the whole line after a student joins | Avoid displaying other students' names in the student flow. |
| Update controller and app test input scripts | The new role menu changes the numbers and Back paths. |

Cancellation remains lazy: the model marks the request CANCELLED, filters it from positions and estimates, and removes it when it reaches the front. We keep the code as simple loops and if/else decisions. No database, GUI or background timing system is in scope.

## Test results

The D5 local build passes **155 JUnit tests**. Tests use real session and view objects with scripted input, and check both output and state. They do not translate old menu choices at runtime.

| Test file | Tests | Main checks |
| --- | ---: | --- |
| LinkedQueueTest | 24 | FIFO, empty operations, clear, reuse, invalid enqueue |
| OfficeHoursSessionTest | 26 | State transitions, requeue, wait sums, cancellation, invalid tickets |
| StudentRequestTest | 10 | Constructor, getters, status changes, invalid arguments |
| HelpTypeTest | 4 | Labels and default minutes |
| StudentStatusTest | 3 | Status values |
| OfficeHoursControllerTest | 65 | Both roles, Back, bad input, EOF, requeue, wait display |
| OfficeHoursAppTest | 11 | Startup PIN, role menu, authentication |
| ConsoleViewTest | 9 | Input and output independently of model |
| ConsoleViewDemoTest | 3 | View-only demonstration |

The D5 tests include the ten previously reviewed requeue controller tests from local commit `8b91932`. Additional tests cover wait estimates and the one-student requeue case. A regression test checks that instructor input `-1` reports an error instead of acting like end of input.

## Final attribution

Historical contributions below come from the prior README and repository history. D5 changes in this branch were drafted by Codex at Zhaojin Gao's request and have been reviewed by him before upload. Brian's planned menu task and Zayd's planned wait-time task were not yet on main when this integration began. Coordinate with their latest work before merging, and update credit to reflect what the team actually keeps.

| Class or test file | Who worked on it and how |
| --- | --- |
| src/projectutils/LinkedQueue.java | Rahul Rajendran implemented the queue with Claude assistance and removed unused peek in D4. |
| src/projectutils/EmptyQueueException.java | Rahul Rajendran implemented the queue exception. |
| src/student/StudentRequest.java | Zayd Pathan implemented request data with ChatGPT assistance. |
| src/student/HelpType.java | Zayd Pathan implemented help categories and minutes with ChatGPT assistance. |
| src/student/StudentStatus.java | Zayd Pathan implemented request statuses with ChatGPT assistance. |
| src/main/OfficeHoursSession.java | Brian Tran implemented and reviewed the model and D4 requeue with AI assistance. Rahul removed the hard-coded PIN. D5: Gao requested a Codex draft of wait estimation for integration. |
| src/main/OfficeHoursController.java | Brian Tran implemented menus and D4 requeue/validation with AI assistance. Rahul clarified valid-choice messages. D5: Gao requested Codex role-menu integration, wait display and the negative-choice fix. |
| src/main/OfficeHoursApp.java | Brian Tran implemented startup. Rahul added the startup PIN prompt with Claude assistance. |
| src/main/ConsoleView.java | Gao requested a Codex draft and previously reviewed and understood it. |
| src/main/ConsoleViewDemo.java | Gao requested and reviewed the view-only Codex demo. |
| tests/projectutilstest/LinkedQueueTest.java | Rahul wrote queue tests and expanded them with Claude assistance. Brian converted tests to JUnit 5. |
| tests/maintest/OfficeHoursSessionTest.java | Rahul fixed enum names. Brian expanded model tests including requeue with Copilot assistance. D5: Gao requested six Codex tests for estimates and single-student requeue. |
| tests/maintest/OfficeHoursControllerTest.java | Brian wrote original tests with AI assistance. Gao requested and reviewed D4 additions. D5: Gao requested restoration of ten local D4 tests, migration to new role inputs, and nine new controller tests with Codex. |
| tests/maintest/OfficeHoursAppTest.java | Rahul wrote startup tests with Claude assistance. Brian added tests with Copilot assistance. D5: Gao requested Codex updates to role-menu input and assertions. |
| tests/maintest/ConsoleViewTest.java | Gao requested the Codex tests and ran them after the earlier merge. |
| tests/maintest/ConsoleViewDemoTest.java | Gao requested the Codex tests and ran them after the earlier merge. |
| tests/studenttest/StudentRequestTest.java | Zayd drafted tests with AI assistance and checked them by running them. |
| tests/studenttest/HelpTypeTest.java | Zayd contributed enum tests. Rahul fixed them to match the implemented enum in D4. |
| tests/studenttest/StudentStatusTest.java | Zayd contributed enum tests. Rahul fixed them to match the implemented enum in D4. |

## GenAI since D4

At Gao's request, Codex inspected main and the team's D5 task list, restored the ten local D4 controller tests, drafted the role-menu and wait-time integration, updated existing test scripts, added tests, and prepared documentation, a reflection draft and presentation materials. It used simple Java loops and if/else statements for the new logic. It also found and corrected the `-1` instructor-input issue. The automated suite ran locally. Gao confirmed that he completed his review of all D5 changes, the reflection and presentation materials. A team rehearsal is still required. The slide evidence uses only relevant prompt excerpts, not unrelated private chat content.

Gao reports that in Project 1 he used AI to ask about methods, and in Project 2 to learn linked-chain structure, syntax and use. In Project 3, he used it for implementation and test assistance, with his own review of both the earlier additions and the D5 changes. Each teammate should add their own account of AI use since D4 if they made further changes.

## Submission and rehearsal

- `presentation/`: final deck, demo inputs and speaking plan. Title slide contains the public repository link.
- `writeups/zhaojin-gao.md`: Gao's completed and reviewed reflection.
- Each other member must supply their own reflection. The existing Rahul file was empty when this branch was prepared.
- Gao has completed his review. Compare and integrate teammates' latest work before merging this branch into main.
- Upload the deck to Canvas. Keep source, tests, README and individual writeups in the repository.
- All four members must speak. The Canvas text says 10 minutes, while the rubric also mentions a 3-minute slot. The speaking plan includes a 10-minute version and a 3-minute fallback. Confirm the slot with the instructor.
