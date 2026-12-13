# HotelHub | Advanced Software Engineering

**Hamza Thaher and Ameed Fattouh** · An-Najah National University

[Design document (PDF)](HotelHub-Design.pdf) · [Java source](src/main/java/hotel) · [UML diagrams](design/) · [Acceptance results](verification/acceptance.txt)

HotelHub is a Java 17 console application for hotel reservations, payments, housekeeping and monthly reporting. The application stores data in memory for each session.

## Run from the project root

Install JDK 17 or newer. No external Java libraries are needed. Run these commands from the directory containing rooms.txt and sources.txt, on Windows, macOS or Linux.

    javac --release 17 -encoding UTF-8 -d build/classes @sources.txt
    java -cp build/classes hotel.ui.Main

In PowerShell, quote the argument file as shown below.

    javac --release 17 -encoding UTF-8 -d build/classes "@sources.txt"

Run every Appendix A scenario, or run additional boundary checks.

    java -cp build/classes hotel.ui.Main --acceptance
    javac --release 17 -cp build/classes -d build/classes src/test/java/hotel/ui/EdgeChecks.java
    java -cp build/classes hotel.ui.EdgeChecks

Choose an initial provider or room file using a JVM property. Quote property arguments when using PowerShell.

    java "-Dhotel.provider=GLOBALPAY" "-Dhotel.rooms=rooms.txt" -cp build/classes hotel.ui.Main

## Try P2 yourself

1. Start as Receptionist (1), then Create (2). Enter a name and valid email, leave the phone blank, select SILVER, choose room 201 and enter 2026-11-05 through 2026-11-07. Select extra bed only. The quote is 231.42 USD. Copy the printed booking ID.
2. Under Manager (3), change pricing to RAMADAN. List the booking under Receptionist. Its stored total is still 231.42.
3. Pay using the booking ID. Under Manager set the hotel date to 2026-11-05, then check in under Receptionist. Set the date to 2026-11-07 and check out.
4. Open Housekeeping and see room 201 queued. Press Enter to leave it open. Undo under Receptionist and verify that the task disappears. Redo, then clean the room. Manager can display the audit or export the November report.
5. Select option 4 at the main menu to run all acceptance scenarios. These create fresh hotels, so your interactive bookings are preserved.

## Where to read

- src/main/java/hotel/model defines the values, rooms, booking builder and states.
- inventory loads the supplied rooms using registered creators. pricing builds up subtotals and applies policies. payment isolates the two unchanged SDKs.
- service/Desk.java coordinates operations. events implements housekeeping, notifications and audit. command records reversible receptionist operations.
- service/Reports.java implements the monthly calculation. ui/Main.java wires dependencies, ConsoleMenu.java handles input, and Scenarios.java exercises the public workflows.
- design contains editable PlantUML and rendered diagrams. EdgeChecks is a test driver outside the production model. verification contains output from actual runs.
