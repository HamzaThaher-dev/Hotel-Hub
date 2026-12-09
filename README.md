# HotelHub | worked Java 17 baseline

Start with HotelHub-Design.pdf. Pages 2–4 explain what to build and walk through a booking. The application is a single-process, in-memory console demo. Restarting begins with a fresh hotel.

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

## Git and submission

HotelHub-v1.0.bundle contains local Git history and tag v1.0. To restore it in a separate directory use the commands below, with git installed.

    git clone HotelHub-v1.0.bundle HotelHub-repo
    cd HotelHub-repo
    git tag --list

The ZIP is also usable directly. The reference commits are attributed to the assistant. The assignment separately requires genuine team branches, peer-reviewed pull requests, a hosted repository link and a day-2 design check. Add your actual contribution and AI-use statements. Confirm with the instructor what AI-assisted material you may submit. After receiving and implementing the official day-5 change, run the regression suite, complete the impact page, and tag v1.1. No change request was included in the supplied materials.

