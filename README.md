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

In Eclipse, select Java 17, add `src` and `tests` as source folders, and add the included JUnit jar to the build path. Run `main.OfficeHoursApp` as a Java Application. Run the `tests` folder as JUnit Test. Run **Project > Clean** after pulling. In VS Code, open the repository with the Java extensions installed.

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
- **Stretch goals:**
  - **Estimated wait time (implemented and working):** `getEstimatedWaitTime(ticket)` sums the default help minutes for waiting students ahead. The controller displays it after joining and after checking position.
  - **Leaving the line:** moved from stretch goal into the MVP in D3.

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

`ConsoleView` imports no model classes. `OfficeHoursSession` reads no keyboard input and prints nothing. `LinkedQueue` stores nodes in FIFO order and is used by the session. The controller combines model results with display text. `OfficeHoursApp` creates the session and starts the controller.

## Changes from the earlier plan

The archived D4 README in `docs/D4-notes.md` records the earlier plan and division of work.

| Change | Reason |
| --- | --- |
| Cancel moved from stretch goal to MVP | A line you can't leave isn't realistic. |
| Return the request from `requeueCurrent()` | Let the controller show who moved without searching the queue again. |
| Keep the instructor submenu open until Back | Avoid entering the PIN between Call next and Requeue. |
| Read the PIN at startup | Remove the earlier hard-coded PIN. |
| Do not print the whole line after a student joins | Avoid displaying other students' names in the student flow. |
| Wait time uses fixed default minutes per help type | Predictable and easy to test; learning from past sessions was out of scope. |
| Error messages name the valid range | "Invalid input" alone didn't tell the user how to recover. |
| Update controller and app test input scripts | The new role menu changed the menu numbers and Back paths. |

Cancellation remains lazy: the model marks the request CANCELLED, filters it from positions and estimates, and removes it when it reaches the front. No database, GUI or background timing system is in scope.

## Test results

The final build passes **163 JUnit tests**. Model tests create the classes directly, with no view. Controller and app tests use real session and view objects with scripted input, and check both output and state.

| Test file | Tests | Main checks |
| --- | ---: | --- |
| LinkedQueueTest | 24 | FIFO, empty operations, clear, reuse, invalid enqueue |
| OfficeHoursSessionTest | 33 | State transitions, requeue, wait estimates, cancellation, invalid tickets |
| StudentRequestTest | 10 | Constructor, getters, status changes, invalid arguments |
| HelpTypeTest | 4 | Labels and default minutes |
| StudentStatusTest | 3 | Status values |
| OfficeHoursControllerTest | 66 | Both roles, Back, bad input and valid ranges, EOF, requeue, wait display |
| OfficeHoursAppTest | 11 | Startup PIN, role menu, authentication |
| ConsoleViewTest | 9 | Input and output independently of the model |
| ConsoleViewDemoTest | 3 | View-only demonstration |

The change feature's model method, `requeueCurrent()`, has its own tests, including the one-student case and the case where no one is being helped. A regression test checks that instructor input `-1` reports an error instead of acting like end of input.

## Final attribution

One row per class and test file, covering the whole project. **D5** marks work done for this deliverable.

| Class or test file | Who worked on it and how |
| --- | --- |
| src/projectutils/LinkedQueue.java | Rahul Rajendran implemented the queue (Claude-assisted) and removed the unused `peek()` in D4. |
| src/projectutils/EmptyQueueException.java | Rahul Rajendran implemented the queue exception. |
| src/student/StudentRequest.java | Zayd Pathan implemented request data (ChatGPT-assisted). |
| src/student/HelpType.java | Zayd Pathan implemented help categories and default minutes (ChatGPT-assisted). |
| src/student/StudentStatus.java | Zayd Pathan implemented request statuses (ChatGPT-assisted). |
| src/main/OfficeHoursSession.java | Brian Tran implemented the model and D4 `requeueCurrent()` (Copilot-assisted, reviewed). Rahul Rajendran removed the hard-coded PIN. **D5:** Zhaojin Gao requested a Codex draft of `getEstimatedWaitTime()` and reviewed it. | 
| src/main/OfficeHoursController.java | Brian Tran implemented the menus and D4 requeue and validation (Copilot-assisted, reviewed). **D5:** Zhaojin Gao requested Codex drafts of the role-menu integration, wait display and the negative-choice fix, and reviewed them. Brian Tran added the role choice menu, converted if-else chains to switches, added comments and an input-validation change, and used Copilot to review it. Rahul Rajendran restored the instructor-menu loop and made error messages name the valid range (Claude-assisted, reviewed). |
| src/main/OfficeHoursApp.java | Brian Tran implemented startup. Rahul Rajendran added the startup PIN prompt (Claude-assisted). |
| src/main/ConsoleView.java | Zhaojin Gao requested a Codex draft using the team's model/view design, then reviewed and understood it. |
| src/main/ConsoleViewDemo.java | Zhaojin Gao requested the view-only Codex demo and reviewed it. |
| tests/projectutilstest/LinkedQueueTest.java | Rahul Rajendran wrote the queue tests and expanded them in D4 (Claude-assisted). Brian Tran converted them to JUnit 5. |
| tests/maintest/OfficeHoursSessionTest.java | Rahul Rajendran fixed enum names in D3. Brian Tran expanded the model tests, including requeue (Copilot-assisted). **D5:** Zhaojin Gao requested six Codex tests for wait estimates and single-student requeue. Zayd Pathan added seven wait-time tests *Used aI to create tests and then used ai to review my method to find any erros.*. Rahul Rajendran resolved the merge conflict between the two sets and matched Zayd's tests to `getEstimatedWaitTime()` (Claude-assisted). |
| tests/maintest/OfficeHoursControllerTest.java | Brian Tran wrote the original tests (AI-assisted). Zhaojin Gao requested and reviewed the D4 Codex additions. **D5:** Rahul Rajendran added three valid-range message tests (Claude-assisted). Zhaojin Gao requested Codex to restore ten D4 tests, migrate inputs to the role menu, and add nine controller tests, and reviewed them. Brian Tran added role-menu tests and reviewed with Copilot. |
| tests/maintest/OfficeHoursAppTest.java | Rahul Rajendran wrote the startup PIN tests (Claude-assisted). Brian Tran added two tests (Copilot-assisted). **D5:** Zhaojin Gao requested Codex updates for the role-menu input. Brian Tran updated the tests for the role choice menu and used Copilot to review it. |
| tests/maintest/ConsoleViewTest.java | Zhaojin Gao requested the Codex tests and ran them after the merge. |
| tests/maintest/ConsoleViewDemoTest.java | Zhaojin Gao requested the Codex tests and ran them after the merge. |
| tests/studenttest/StudentRequestTest.java | Zayd Pathan drafted the tests (AI-assisted) and checked them by running them. |
| tests/studenttest/HelpTypeTest.java | Zayd Pathan wrote the enum tests. Rahul Rajendran fixed them to match the implemented enum in D4. |
| tests/studenttest/StudentStatusTest.java | Zayd Pathan wrote the enum tests. Rahul Rajendran fixed them to match the implemented enum in D4. |

## GenAI since D4

**Rahul Rajendran:**
I used Claude to check the repo against the D5 rubric, which found some errors that had been pushed once the team started to work on D5,
such as the instructor menu broken loop, and it's tests. I then had Claude idenitfy the issue which I fixed by hand. Claude also guided me
on how to make the error messages more specific. I then had Claude draft a finalized readme with placeholders for the team to fill out. As 
well as solve merge conflicts.

**Brian Tran:**
I used Copilot write the new menu and tests, and then reviewed it manually.

**Zayd Pathan:**
I used claude to double check my methods, and rerun my tests to maek sure that they worked. Made it find errors and find it, then reviewed it.

**Zhaojin Gao:**
At Gao's request, Codex inspected main and the team's D5 task list, restored ten D4 controller tests, drafted the role-menu and wait-time integration, updated existing test scripts, added tests, and prepared documentation and a reflection draft. It used simple Java loops and if/else statements for the new logic. It also found and corrected the `-1` instructor-input issue. Gao ran the automated suite and reviewed all of these changes and his reflection. In Project 1 he used AI to ask about methods, and in Project 2 to learn linked-chain structure, syntax and use. In Project 3 he used it for implementation and test help, reviewing every addition himself.
