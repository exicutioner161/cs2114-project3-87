# Project 3 Reflection — Rahul Rajendran

## 1. What changed from the spec, and why?

The change that mattered most was the separate Student and Instructor menus. Through D4 we had one shared main menu, with the instructor actions behind a single option. It worked, but it wasn't realistic. Students and instructors shouldn't be looking at the same interface, and splitting the roles made the app feel much more user-friendly. Cancelling also moved from a stretch goal into the MVP back in D3, because a line you can't leave isn't really an office hours line. We also made the error messages say what a valid choice is. That one was small, but it was an easy improvement.

## 2. What does "separation of concerns" mean to me now vs. Week 10?

In Week 10, I thought separation of concerns meant writing code that didn't rely on other code. That's part of it, but now I see it as keeping three things apart: the rules of the program, its data, and the user interface. In our project, `OfficeHoursSession` holds the rules, `LinkedQueue` and `StudentRequest` hold the data, and `ConsoleView` only reads and prints. That let us work on one piece at a time without affecting the others.

## 3. Where did keeping the model and view apart pay off?

The biggest payoff was testing. Because the model never reads input or prints anything, we could test the rules of the app without typing a single input. Our `OfficeHoursSession` and `LinkedQueue` tests just call methods like joining, cancelling, requeuing and estimating wait time, then check the results. When the instructor menu broke after a refactor, the model tests still passed, which told us right away the problem was in the controller.

## 4. What did adding the D4 feature reveal, and what would I draw differently?

Requeue itself was small in the model. What it revealed was how tedious the instructor flow was. After every action, the instructor was sent back to the main menu and had to enter the PIN again, even though Requeue only makes sense right after Call next. It showed that the instructor should stay in their own menu until they choose to leave. I think our original diagram still reflects how the classes interact, so I wouldn't change the classes. What I would add is the menu flow, showing where each menu loops and where Back goes. The diagram never showed that part of the design, and it's exactly where Requeue caused trouble.

## 5. Where did MVC feel like overhead, and how did we handle it?

MVC felt like overhead when we added the role menus in D5. The menu numbers changed, so many of our controller and app tests failed. Nothing was actually broken; their scripted input still used the old numbers. Every script had to be renumbered by hand. We handled it by updating each script to the new menus, and the failing tests showed us exactly which ones needed it.

## 6. How did my approach to GenAI shift across all three projects?

In Project 1, I used AI mostly to explain concepts rather than write code. I was still unfamiliar with Java syntax and wanted to understand the program. Over the semester, I became more confident reviewing code, and our scope and spec documents got good enough to give AI clear direction. By Project 3, I let AI work more on its own while I acted as the final reviewer. I ran the tests and the app before committing anything, and I came up with edge cases to challenge it with. The lesson I'd keep is that a clear spec leads to better AI output, but reviewing the result is still my job.