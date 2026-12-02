# Project 3 Reflection — Zhaojin Gao

*Reviewed by Zhaojin Gao before upload.*

Our final build adds the separate Student and Instructor menus that were still unfinished in D4. It also adds estimated wait time, our stretch goal. The instructor menu stays open until Back, because entering the PIN after every action would make calling and requeuing students awkward. We also stopped showing the full line after a student joined, so other students' names do not appear in that flow. These changes make the program easier to use while keeping our original queue design.

At first, I mainly thought separation of concerns meant putting code in different files. Now I understand that each part should have a clear responsibility. ConsoleView reads and prints text. OfficeHoursSession manages the line and its rules. OfficeHoursController connects the user's choices to those rules. This helped when adding requeue and wait time: the model could change without rewriting ConsoleView, and we could test the model without typing into a console.

The D4 requeue feature showed that our queue already supported the main operation we needed. The session changes the current student's status, adds the same request to the back, and clears the current slot. Keeping the same ticket was important. If we started over, I would draw the request's status changes and the Back paths more clearly in our design diagram. I would also define exactly what a wait estimate includes before writing the display.

MVC sometimes felt like extra work because a small feature required a model method, a controller call and tests. The menu split also meant updating many scripted test inputs. We handled this with short methods and separate model and controller tests. The controller tests check both printed messages and the resulting queue, so a message alone does not prove that an action worked.

My use of AI changed across the projects. In Project 1, I asked questions about methods. In Project 2, I mainly used AI to learn linked-chain structure, syntax and how to use it. In Project 3, I asked it to help with code and tests using simple Java. I reviewed the earlier additions myself. For D5, it helped prepare the integration and tests, and I have finished reviewing all the new changes and my reflection. I will explain my work in our presentation. AI can save time, but passing tests does not replace understanding the code.
